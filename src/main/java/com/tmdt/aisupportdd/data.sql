-- ===============================
-- Seed diseases (including extra rows)
-- ===============================
INSERT INTO diseases (name, description, severity_level, recommendation, is_deleted)
SELECT 'Tiểu đường type 2', 'Rối loạn đường huyết mãn tính', 3, 'Theo dõi đường huyết, ăn uống và tập luyện điều độ', false
    WHERE NOT EXISTS (SELECT 1 FROM diseases WHERE lower(name) = lower('Tiểu đường type 2'));

INSERT INTO diseases (name, description, severity_level, recommendation, is_deleted)
SELECT 'Tăng huyết áp', 'Huyết áp tăng kéo dài', 3, 'Giảm muối, theo dõi huyết áp thường xuyên, dùng thuốc theo đơn bác sĩ', false
    WHERE NOT EXISTS (SELECT 1 FROM diseases WHERE lower(name) = lower('Tăng huyết áp'));

INSERT INTO diseases (name, description, severity_level, recommendation, is_deleted)
SELECT 'Viêm xoang', 'Viêm niêm mạc xoang', 2, 'Rửa mũi bằng nước muối sinh lý, giữ ẩm, khám Tai Mũi Họng nếu kéo dài', false
    WHERE NOT EXISTS (SELECT 1 FROM diseases WHERE lower(name) = lower('Viêm xoang'));

INSERT INTO diseases (name, description, severity_level, recommendation, is_deleted)
SELECT 'Covid-19', 'Nhiễm SARS-CoV-2', 3, 'Cách ly, bổ sung nước, theo dõi SpO2 và dấu hiệu nặng', false
    WHERE NOT EXISTS (SELECT 1 FROM diseases WHERE lower(name) = lower('Covid-19'));

INSERT INTO diseases (name, description, severity_level, recommendation, is_deleted)
SELECT 'Viêm dạ dày ruột cấp', 'Nhiễm trùng đường tiêu hóa cấp tính', 2, 'Bù nước điện giải, ăn nhẹ dễ tiêu, theo dõi mất nước', false
    WHERE NOT EXISTS (SELECT 1 FROM diseases WHERE lower(name) = lower('Viêm dạ dày ruột cấp'));

-- ===============================
-- Seed symptoms
-- ===============================
INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Sốt', 'sot', 'Tăng nhiệt độ cơ thể', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'sot');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Ho', 'ho', 'Ho khan hoặc ho có đờm', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'ho');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Đau họng', 'dau hong', 'Cảm giác rát và khó chịu ở họng', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'dau hong');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Đau đầu', 'dau dau', 'Đau vùng đầu', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'dau dau');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Khó thở', 'kho tho', 'Khó khăn khi hít thở', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'kho tho');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Buồn nôn', 'buon non', 'Cảm giác muốn nôn', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'buon non');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Nôn', 'non', 'Có hành động nôn mửa', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'non');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Tiêu chảy', 'tieu chay', 'Đi ngoài phân lỏng nhiều lần', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'tieu chay');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Đau bụng', 'dau bung', 'Đau vùng bụng', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'dau bung');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Mất mùi', 'mat mui', 'Không nhận biết mùi rõ ràng', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'mat mui');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Tăng đường huyết', 'tang duong huyet', 'Chỉ số đường huyết cao bất thường', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'tang duong huyet');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Tiểu nhiều', 'tieu nhieu', 'Số lần đi tiểu tăng bất thường', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'tieu nhieu');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Khát nước', 'khat nuoc', 'Khát nước nhiều và kéo dài', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'khat nuoc');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Huyết áp cao', 'huyet ap cao', 'Chỉ số huyết áp cao hơn bình thường', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'huyet ap cao');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Chóng mặt', 'chong mat', 'Cảm giác choáng váng, mất thăng bằng', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'chong mat');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Nghẹt mũi', 'nghet mui', 'Khó thở bằng mũi', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'nghet mui');

INSERT INTO symptoms (name, normalized_name, description, is_deleted)
SELECT 'Chảy nước mũi', 'chay nuoc mui', 'Dịch tiết mũi tăng nhiều', false
    WHERE NOT EXISTS (SELECT 1 FROM symptoms WHERE normalized_name = 'chay nuoc mui');

-- ===============================
-- Seed disease_symptom relations
-- ===============================
INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.8, false
FROM diseases d, symptoms s
WHERE d.name = 'Cảm cúm' AND s.normalized_name = 'sot'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.75, false
FROM diseases d, symptoms s
WHERE d.name = 'Cảm cúm' AND s.normalized_name = 'ho'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.85, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm họng' AND s.normalized_name = 'dau hong'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.55, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm họng' AND s.normalized_name = 'sot'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.95, false
FROM diseases d, symptoms s
WHERE d.name = 'Sốt xuất huyết' AND s.normalized_name = 'sot'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.85, false
FROM diseases d, symptoms s
WHERE d.name = 'Sốt xuất huyết' AND s.normalized_name = 'dau dau'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.9, false
FROM diseases d, symptoms s
WHERE d.name = 'Ngộ độc thực phẩm' AND s.normalized_name = 'dau bung'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.8, false
FROM diseases d, symptoms s
WHERE d.name = 'Ngộ độc thực phẩm' AND s.normalized_name = 'tieu chay'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.85, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm phổi' AND s.normalized_name = 'kho tho'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.7, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm phổi' AND s.normalized_name = 'ho'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.95, false
FROM diseases d, symptoms s
WHERE d.name = 'Tiểu đường type 2' AND s.normalized_name = 'tang duong huyet'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.7, false
FROM diseases d, symptoms s
WHERE d.name = 'Tiểu đường type 2' AND s.normalized_name = 'khat nuoc'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.7, false
FROM diseases d, symptoms s
WHERE d.name = 'Tiểu đường type 2' AND s.normalized_name = 'tieu nhieu'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.95, false
FROM diseases d, symptoms s
WHERE d.name = 'Tăng huyết áp' AND s.normalized_name = 'huyet ap cao'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.65, false
FROM diseases d, symptoms s
WHERE d.name = 'Tăng huyết áp' AND s.normalized_name = 'chong mat'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.8, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm xoang' AND s.normalized_name = 'nghet mui'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.75, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm xoang' AND s.normalized_name = 'chay nuoc mui'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.9, false
FROM diseases d, symptoms s
WHERE d.name = 'Covid-19' AND s.normalized_name = 'sot'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.7, false
FROM diseases d, symptoms s
WHERE d.name = 'Covid-19' AND s.normalized_name = 'ho'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.75, false
FROM diseases d, symptoms s
WHERE d.name = 'Covid-19' AND s.normalized_name = 'mat mui'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.8, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm dạ dày ruột cấp' AND s.normalized_name = 'dau bung'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.8, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm dạ dày ruột cấp' AND s.normalized_name = 'tieu chay'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

INSERT INTO disease_symptom (disease_id, symptom_id, weight, is_deleted)
SELECT d.id, s.id, 0.7, false
FROM diseases d, symptoms s
WHERE d.name = 'Viêm dạ dày ruột cấp' AND s.normalized_name = 'non'
  AND NOT EXISTS (SELECT 1 FROM disease_symptom ds WHERE ds.disease_id = d.id AND ds.symptom_id = s.id);

-- ===============================
-- Seed symptom synonyms (English)
-- ===============================
INSERT INTO symptom_synonyms (synonym, symptom_id, is_deleted)
SELECT 'fever', s.id, false FROM symptoms s
WHERE s.normalized_name = 'sot'
  AND NOT EXISTS (SELECT 1 FROM symptom_synonyms ss WHERE ss.symptom_id = s.id AND lower(ss.synonym) = 'fever');

INSERT INTO symptom_synonyms (synonym, symptom_id, is_deleted)
SELECT 'headache', s.id, false FROM symptoms s
WHERE s.normalized_name = 'dau dau'
  AND NOT EXISTS (SELECT 1 FROM symptom_synonyms ss WHERE ss.symptom_id = s.id AND lower(ss.synonym) = 'headache');

INSERT INTO symptom_synonyms (synonym, symptom_id, is_deleted)
SELECT 'sore throat', s.id, false FROM symptoms s
WHERE s.normalized_name = 'dau hong'
  AND NOT EXISTS (SELECT 1 FROM symptom_synonyms ss WHERE ss.symptom_id = s.id AND lower(ss.synonym) = 'sore throat');

INSERT INTO symptom_synonyms (synonym, symptom_id, is_deleted)
SELECT 'runny nose', s.id, false FROM symptoms s
WHERE s.normalized_name = 'chay nuoc mui'
  AND NOT EXISTS (SELECT 1 FROM symptom_synonyms ss WHERE ss.symptom_id = s.id AND lower(ss.synonym) = 'runny nose');

INSERT INTO symptom_synonyms (synonym, symptom_id, is_deleted)
SELECT 'shortness of breath', s.id, false FROM symptoms s
WHERE s.normalized_name = 'kho tho'
  AND NOT EXISTS (SELECT 1 FROM symptom_synonyms ss WHERE ss.symptom_id = s.id AND lower(ss.synonym) = 'shortness of breath');

INSERT INTO symptom_synonyms (synonym, symptom_id, is_deleted)
SELECT 'high blood pressure', s.id, false FROM symptoms s
WHERE s.normalized_name = 'huyet ap cao'
  AND NOT EXISTS (SELECT 1 FROM symptom_synonyms ss WHERE ss.symptom_id = s.id AND lower(ss.synonym) = 'high blood pressure');

-- ===============================
-- Seed medical cases
-- ===============================
INSERT INTO medical_cases (input_text, user_id, is_deleted)
SELECT 'Tôi bị sốt và ho 2 ngày nay', null, false
    WHERE NOT EXISTS (SELECT 1 FROM medical_cases WHERE input_text = 'Tôi bị sốt và ho 2 ngày nay');

INSERT INTO medical_cases (input_text, user_id, is_deleted)
SELECT 'Đau bụng, tiêu chảy và nôn sau khi ăn', null, false
    WHERE NOT EXISTS (SELECT 1 FROM medical_cases WHERE input_text = 'Đau bụng, tiêu chảy và nôn sau khi ăn');

INSERT INTO medical_cases (input_text, user_id, is_deleted)
SELECT 'Nghẹt mũi, chảy nước mũi, đau đầu', null, false
    WHERE NOT EXISTS (SELECT 1 FROM medical_cases WHERE input_text = 'Nghẹt mũi, chảy nước mũi, đau đầu');

INSERT INTO medical_cases (input_text, user_id, is_deleted)
SELECT 'Khát nước nhiều, tiểu nhiều, mệt mỏi', null, false
    WHERE NOT EXISTS (SELECT 1 FROM medical_cases WHERE input_text = 'Khát nước nhiều, tiểu nhiều, mệt mỏi');

-- ===============================
-- Seed case_symptoms
-- ===============================
INSERT INTO case_symptoms (case_id, symptom_id, is_deleted)
SELECT mc.id, s.id, false
FROM medical_cases mc, symptoms s
WHERE mc.input_text = 'Tôi bị sốt và ho 2 ngày nay'
  AND s.normalized_name IN ('sot', 'ho')
  AND NOT EXISTS (SELECT 1 FROM case_symptoms cs WHERE cs.case_id = mc.id AND cs.symptom_id = s.id);

INSERT INTO case_symptoms (case_id, symptom_id, is_deleted)
SELECT mc.id, s.id, false
FROM medical_cases mc, symptoms s
WHERE mc.input_text = 'Đau bụng, tiêu chảy và nôn sau khi ăn'
  AND s.normalized_name IN ('dau bung', 'tieu chay', 'non')
  AND NOT EXISTS (SELECT 1 FROM case_symptoms cs WHERE cs.case_id = mc.id AND cs.symptom_id = s.id);

INSERT INTO case_symptoms (case_id, symptom_id, is_deleted)
SELECT mc.id, s.id, false
FROM medical_cases mc, symptoms s
WHERE mc.input_text = 'Nghẹt mũi, chảy nước mũi, đau đầu'
  AND s.normalized_name IN ('nghet mui', 'chay nuoc mui', 'dau dau')
  AND NOT EXISTS (SELECT 1 FROM case_symptoms cs WHERE cs.case_id = mc.id AND cs.symptom_id = s.id);

INSERT INTO case_symptoms (case_id, symptom_id, is_deleted)
SELECT mc.id, s.id, false
FROM medical_cases mc, symptoms s
WHERE mc.input_text = 'Khát nước nhiều, tiểu nhiều, mệt mỏi'
  AND s.normalized_name IN ('khat nuoc', 'tieu nhieu')
  AND NOT EXISTS (SELECT 1 FROM case_symptoms cs WHERE cs.case_id = mc.id AND cs.symptom_id = s.id);

-- ===============================
-- Seed case_predictions
-- ===============================
INSERT INTO case_predictions (case_id, disease_id, confidence, is_deleted)
SELECT mc.id, d.id, 0.84, false
FROM medical_cases mc, diseases d
WHERE mc.input_text = 'Tôi bị sốt và ho 2 ngày nay' AND d.name = 'Cảm cúm'
  AND NOT EXISTS (SELECT 1 FROM case_predictions cp WHERE cp.case_id = mc.id AND cp.disease_id = d.id);

INSERT INTO case_predictions (case_id, disease_id, confidence, is_deleted)
SELECT mc.id, d.id, 0.9, false
FROM medical_cases mc, diseases d
WHERE mc.input_text = 'Đau bụng, tiêu chảy và nôn sau khi ăn' AND d.name = 'Viêm dạ dày ruột cấp'
  AND NOT EXISTS (SELECT 1 FROM case_predictions cp WHERE cp.case_id = mc.id AND cp.disease_id = d.id);

INSERT INTO case_predictions (case_id, disease_id, confidence, is_deleted)
SELECT mc.id, d.id, 0.87, false
FROM medical_cases mc, diseases d
WHERE mc.input_text = 'Nghẹt mũi, chảy nước mũi, đau đầu' AND d.name = 'Viêm xoang'
  AND NOT EXISTS (SELECT 1 FROM case_predictions cp WHERE cp.case_id = mc.id AND cp.disease_id = d.id);

INSERT INTO case_predictions (case_id, disease_id, confidence, is_deleted)
SELECT mc.id, d.id, 0.86, false
FROM medical_cases mc, diseases d
WHERE mc.input_text = 'Khát nước nhiều, tiểu nhiều, mệt mỏi' AND d.name = 'Tiểu đường type 2'
  AND NOT EXISTS (SELECT 1 FROM case_predictions cp WHERE cp.case_id = mc.id AND cp.disease_id = d.id);

-- ===============================
-- Seed embeddings (example)
-- ===============================
INSERT INTO embeddings (entity_type, entity_id, vector, is_deleted)
SELECT 'SYMPTOM', s.id, '[0.12,0.44,0.31,0.57,0.29]', false
FROM symptoms s
WHERE s.normalized_name = 'sot'
  AND NOT EXISTS (SELECT 1 FROM embeddings e WHERE e.entity_type = 'SYMPTOM' AND e.entity_id = s.id);

INSERT INTO embeddings (entity_type, entity_id, vector, is_deleted)
SELECT 'SYMPTOM', s.id, '[0.52,0.14,0.09,0.61,0.35]', false
FROM symptoms s
WHERE s.normalized_name = 'ho'
  AND NOT EXISTS (SELECT 1 FROM embeddings e WHERE e.entity_type = 'SYMPTOM' AND e.entity_id = s.id);

INSERT INTO embeddings (entity_type, entity_id, vector, is_deleted)
SELECT 'DISEASE', d.id, '[0.77,0.12,0.48,0.24,0.69]', false
FROM diseases d
WHERE d.name = 'Cảm cúm'
  AND NOT EXISTS (SELECT 1 FROM embeddings e WHERE e.entity_type = 'DISEASE' AND e.entity_id = d.id);
