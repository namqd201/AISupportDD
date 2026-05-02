package com.tmdt.aisupportdd.service;

import com.tmdt.aisupportdd.dto.DiagnoseRequest;
import com.tmdt.aisupportdd.dto.DiagnoseResponse;
import com.tmdt.aisupportdd.dto.PredictionDto;
import com.tmdt.aisupportdd.entity.*;
import com.tmdt.aisupportdd.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiagnosisService {
    private final SymptomRepository symptomRepository;
    private final DiseaseSymptomRepository diseaseSymptomRepository;
    private final MedicalCaseRepository medicalCaseRepository;
    private final CaseSymptomRepository caseSymptomRepository;
    private final CasePredictionRepository casePredictionRepository;
    private final SymptomSynonymRepository symptomSynonymRepository;
    private final UserRepository userRepository;
    private final GeminiSymptomExtractionService geminiSymptomExtractionService;
    private final JaroWinklerSimilarity stringSimilarity = new JaroWinklerSimilarity();
    private static final double FUZZY_THRESHOLD = 0.90;
    private static final double TEXT_MATCH_BONUS = 0.25;

    @Transactional
    public DiagnoseResponse predict(DiagnoseRequest request) {
        List<String> manualSymptoms = Optional.ofNullable(request.getSymptomNames())
                .orElse(List.of())
                .stream()
                .filter(Objects::nonNull)
                .map(this::normalizeText)
                .filter(name -> !name.isBlank())
                .toList();
        String normalizedText = normalizeText(Optional.ofNullable(request.getInputText()).orElse(""));

        if (manualSymptoms.isEmpty() && normalizedText.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide symptomNames or inputText to predict diagnosis"
            );
        }

        Map<String, Symptom> symptomByNormalizedName = symptomRepository.findAll()
                .stream()
                .filter(symptom -> !symptom.isDeleted())
                .filter(symptom -> symptom.getName() != null)
                .collect(Collectors.toMap(
                        symptom -> normalizeText(
                                symptom.getNormalizedName() == null ? symptom.getName() : symptom.getNormalizedName()
                        ),
                        symptom -> symptom,
                        (s1, s2) -> s1
                ));

        Map<String, Symptom> symptomBySynonym = symptomSynonymRepository.findByIsDeletedFalse()
                .stream()
                .filter(syn -> !syn.getSymptom().isDeleted())
                .collect(Collectors.toMap(
                        syn -> normalizeText(syn.getSynonym()),
                        SymptomSynonym::getSymptom,
                        (s1, s2) -> s1
                ));

        Set<Symptom> matchedSymptoms = new LinkedHashSet<>();
        for (String symptomName : manualSymptoms) {
            matchAndAddSymptom(symptomName, symptomByNormalizedName, symptomBySynonym, matchedSymptoms);
        }

        if (!normalizedText.isBlank()) {
            for (Map.Entry<String, Symptom> entry : symptomByNormalizedName.entrySet()) {
                if (normalizedText.contains(entry.getKey())) {
                    matchedSymptoms.add(entry.getValue());
                }
            }
            for (Map.Entry<String, Symptom> entry : symptomBySynonym.entrySet()) {
                if (normalizedText.contains(entry.getKey())) {
                    matchedSymptoms.add(entry.getValue());
                }
            }
        }

        List<String> aiExtractedSymptoms = geminiSymptomExtractionService.extractSymptoms(
                Optional.ofNullable(request.getInputText()).orElse(""),
                buildAllowedSymptoms(symptomByNormalizedName, symptomBySynonym)
        );
        for (String aiSymptom : aiExtractedSymptoms) {
            matchAndAddSymptom(aiSymptom, symptomByNormalizedName, symptomBySynonym, matchedSymptoms);
        }

        if (matchedSymptoms.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "AI could not extract or match symptoms from provided input"
            );
        }

        MedicalCase medicalCase = new MedicalCase();
        medicalCase.setInputText(request.getInputText());
        medicalCase.setUser(resolveUser(request.getUserId()));
        MedicalCase savedCase = medicalCaseRepository.save(medicalCase);

        List<Symptom> symptoms = new ArrayList<>(matchedSymptoms);
        List<CaseSymptom> caseSymptoms = symptoms.stream().map(symptom -> {
            CaseSymptom caseSymptom = new CaseSymptom();
            caseSymptom.setMedicalCase(savedCase);
            caseSymptom.setSymptom(symptom);
            return caseSymptom;
        }).toList();
        caseSymptomRepository.saveAll(caseSymptoms);

        List<Long> symptomIds = symptoms.stream().map(Symptom::getId).toList();
        List<DiseaseSymptom> diseaseSymptoms = diseaseSymptomRepository.findBySymptomIdIn(symptomIds)
                .stream()
                .filter(ds -> !ds.isDeleted())
                .filter(ds -> !ds.getDisease().isDeleted())
                .toList();

        if (diseaseSymptoms.isEmpty()) {
            return DiagnoseResponse.builder()
                    .medicalCaseId(savedCase.getId())
                    .model("hybrid-weighted-v1")
                    .matchedSymptoms(symptoms.stream().map(Symptom::getName).toList())
                    .predictions(List.of())
                    .build();
        }

        Map<Disease, List<DiseaseSymptom>> groupedByDisease = diseaseSymptoms.stream()
                .collect(Collectors.groupingBy(DiseaseSymptom::getDisease));

        log.info("=== DIAGNOSIS DEBUG ===");
        log.info("Matched symptoms: {}", symptoms.stream().map(Symptom::getName).toList());
        log.info("Total disease-symptom links found: {}", diseaseSymptoms.size());
        log.info("Unique diseases with matched symptoms: {}", groupedByDisease.size());
        groupedByDisease.forEach((disease, links) -> 
            log.info("Disease: {} - Links: {}", disease.getName(), links.size())
        );

        Map<Disease, Double> rawScoreByDisease = new HashMap<>();
        for (Map.Entry<Disease, List<DiseaseSymptom>> entry : groupedByDisease.entrySet()) {
            Disease disease = entry.getKey();
            List<DiseaseSymptom> links = entry.getValue();

            double matchedWeight = links.stream().mapToDouble(ds -> safeWeight(ds.getWeight())).sum();
            double totalDiseaseWeight = Optional.ofNullable(disease.getDiseaseSymptoms())
                    .orElse(List.of())
                    .stream()
                    .filter(ds -> !ds.isDeleted())
                    .mapToDouble(ds -> safeWeight(ds.getWeight()))
                    .sum();

            if (totalDiseaseWeight <= 0) {
                totalDiseaseWeight = matchedWeight <= 0 ? 1.0 : matchedWeight;
            }

            double coverageScore = matchedWeight / totalDiseaseWeight;
            double textBonus = normalizedText.isBlank() ? 0.0 : TEXT_MATCH_BONUS;
            rawScoreByDisease.put(disease, coverageScore + textBonus);
        }

        Map<Disease, Double> probabilityByDisease = softmax(rawScoreByDisease, 0.7);

        log.info("Raw scores: {}", rawScoreByDisease.entrySet().stream()
            .collect(Collectors.toMap(e -> e.getKey().getName(), Map.Entry::getValue)));
        log.info("Probabilities after softmax: {}", probabilityByDisease.entrySet().stream()
            .collect(Collectors.toMap(e -> e.getKey().getName(), Map.Entry::getValue)));

        List<Map.Entry<Disease, Double>> topScores = probabilityByDisease.entrySet()
                .stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .toList();

        List<CasePrediction> casePredictions = new ArrayList<>();
        List<PredictionDto> predictionDtos = new ArrayList<>();
        for (Map.Entry<Disease, Double> entry : topScores) {
            Disease disease = entry.getKey();
            double confidence = Math.min(1.0, entry.getValue());

            CasePrediction prediction = new CasePrediction();
            prediction.setMedicalCase(savedCase);
            prediction.setDisease(disease);
            prediction.setConfidence(round4(confidence));
            casePredictions.add(prediction);

            predictionDtos.add(PredictionDto.builder()
                    .diseaseId(disease.getId())
                    .diseaseName(disease.getName())
                    .rawScore(round4(rawScoreByDisease.getOrDefault(disease, 0.0)))
                    .confidence(round4(confidence))
                    .recommendation(disease.getRecommendation())
                    .build());
        }
        casePredictionRepository.saveAll(casePredictions);

        return DiagnoseResponse.builder()
                .medicalCaseId(savedCase.getId())
                .model("hybrid-weighted-v1")
                .matchedSymptoms(symptoms.stream().map(Symptom::getName).toList())
                .predictions(predictionDtos)
                .build();
    }

    private String normalizeText(String input) {
        String lower = input == null ? "" : input.trim().toLowerCase(Locale.ROOT);
        String noAccent = Normalizer.normalize(lower, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd');
        return noAccent.replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    private void matchAndAddSymptom(
            String symptomName,
            Map<String, Symptom> symptomByNormalizedName,
            Map<String, Symptom> symptomBySynonym,
            Set<Symptom> matchedSymptoms
    ) {
        Symptom matched = symptomByNormalizedName.get(symptomName);
        if (matched == null) {
            matched = symptomBySynonym.get(symptomName);
        }
        if (matched == null) {
            matched = findBestFuzzyMatch(symptomName, symptomByNormalizedName, symptomBySynonym);
        }
        if (matched != null) {
            matchedSymptoms.add(matched);
        }
    }

    private List<String> buildAllowedSymptoms(
            Map<String, Symptom> symptomByNormalizedName,
            Map<String, Symptom> symptomBySynonym
    ) {
        Set<String> allowed = new LinkedHashSet<>();
        allowed.addAll(symptomByNormalizedName.keySet());
        allowed.addAll(symptomBySynonym.keySet());
        return new ArrayList<>(allowed);
    }

    private Symptom findBestFuzzyMatch(
            String symptomName,
            Map<String, Symptom> symptomByNormalizedName,
            Map<String, Symptom> symptomBySynonym
    ) {
        Symptom bestMatch = null;
        double bestScore = 0.0;

        for (Map.Entry<String, Symptom> entry : symptomByNormalizedName.entrySet()) {
            double score = stringSimilarity.apply(symptomName, entry.getKey());
            if (score > bestScore && score >= FUZZY_THRESHOLD) {
                bestScore = score;
                bestMatch = entry.getValue();
            }
        }
        for (Map.Entry<String, Symptom> entry : symptomBySynonym.entrySet()) {
            double score = stringSimilarity.apply(symptomName, entry.getKey());
            if (score > bestScore && score >= FUZZY_THRESHOLD) {
                bestScore = score;
                bestMatch = entry.getValue();
            }
        }
        return bestMatch;
    }

    private Map<Disease, Double> softmax(Map<Disease, Double> rawScoreByDisease, double temperature) {
        if (rawScoreByDisease.isEmpty()) {
            return Map.of();
        }
        double adjustedTemperature = temperature <= 0 ? 1.0 : temperature;
        double maxLogit = rawScoreByDisease.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);

        Map<Disease, Double> expScores = new HashMap<>();
        double sumExp = 0.0;
        for (Map.Entry<Disease, Double> entry : rawScoreByDisease.entrySet()) {
            double exp = Math.exp((entry.getValue() - maxLogit) / adjustedTemperature);
            expScores.put(entry.getKey(), exp);
            sumExp += exp;
        }
        if (sumExp <= 0) {
            return rawScoreByDisease.entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, entry -> 0.0));
        }
        Map<Disease, Double> result = new HashMap<>();
        for (Map.Entry<Disease, Double> entry : expScores.entrySet()) {
            result.put(entry.getKey(), entry.getValue() / sumExp);
        }
        return result;
    }

    private double safeWeight(Double weight) {
        if (weight == null || weight <= 0) {
            return 1.0;
        }
        return weight;
    }

    private double round4(double value) {
        return Math.round(value * 10000.0) / 10000.0;
    }

    private User resolveUser(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found with id: " + userId)
        );
    }
}
