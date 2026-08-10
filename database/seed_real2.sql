USE gaokao;

-- 1. 补充院校简介
UPDATE school SET introduction = '教育部直属全国重点大学，双一流A类，综合实力居全国前列，华西医学中心为国内顶级医学平台。' WHERE id=1;
UPDATE school SET introduction = '教育部直属、以电子信息科学技术为核心，双一流A类，电子信息领域国内顶尖。' WHERE id=2;
UPDATE school SET introduction = '教育部直属、轨道交通特色鲜明，双一流建设高校，中国土木工程领域翘楚。' WHERE id=3;
UPDATE school SET introduction = '教育部直属、以经济学管理学为主体，双一流建设高校，金融领域影响力显著。' WHERE id=4;
UPDATE school SET introduction = '四川省属、以生物科技和农业为特色，双一流建设高校，雅安成都多校区办学。' WHERE id=5;
UPDATE school SET introduction = '四川省属重点大学，双一流建设高校，地质、核技术领域特色突出。' WHERE id=6;
UPDATE school SET introduction = '四川省属、以石油天然气为特色，双一流建设高校，能源行业认可度高。' WHERE id=7;
UPDATE school SET introduction = '四川省属、中医药特色鲜明，双一流建设高校，中医学、中药学实力雄厚。' WHERE id=8;
UPDATE school SET introduction = '国家民委直属，多民族特色，学科覆盖文理工医法。' WHERE id=9;
UPDATE school SET introduction = '四川省属重点师范院校，师范教育传统深厚，教师培养重要基地。' WHERE id=10;
UPDATE school SET introduction = '四川省属综合性大学，工科为主，多学科协调发展。' WHERE id=11;
UPDATE school SET introduction = '四川省属、以信息科技和大气科学为特色，气象人才培养基地。' WHERE id=12;
UPDATE school SET introduction = '四川省属、以材料科学与核技术为特色，绵阳科技城重要高校。' WHERE id=13;
UPDATE school SET introduction = '四川省属医科大学，临床医学与中西医结合特色，川南医学中心。' WHERE id=14;
UPDATE school SET introduction = '成都市属综合性大学，学科门类齐全，城市型大学代表。' WHERE id=15;
UPDATE school SET introduction = '四川省属、以化工轻工为特色，川南地区重要理工高校。' WHERE id=16;

-- 2. 补充历史分数线（2023-2024 物理类，院校线）
INSERT INTO score_line (school_id, major_id, year, province, subject_type, batch, min_score, control_line) VALUES
(1, NULL, 2024, '四川', '物理', '本科一批', 655, 540),
(1, NULL, 2023, '四川', '物理', '本科一批', 650, 545),
(2, NULL, 2024, '四川', '物理', '本科一批', 648, 540),
(2, NULL, 2023, '四川', '物理', '本科一批', 645, 545),
(3, NULL, 2024, '四川', '物理', '本科一批', 615, 540),
(3, NULL, 2023, '四川', '物理', '本科一批', 610, 545),
(4, NULL, 2024, '四川', '物理', '本科一批', 612, 540),
(4, NULL, 2023, '四川', '物理', '本科一批', 608, 545),
(5, NULL, 2024, '四川', '物理', '本科一批', 550, 540),
(5, NULL, 2023, '四川', '物理', '本科一批', 545, 545),
(6, NULL, 2024, '四川', '物理', '本科一批', 565, 540),
(6, NULL, 2023, '四川', '物理', '本科一批', 560, 545),
(7, NULL, 2024, '四川', '物理', '本科一批', 550, 540),
(7, NULL, 2023, '四川', '物理', '本科一批', 545, 545),
(10, NULL, 2024, '四川', '物理', '本科一批', 552, 540),
(10, NULL, 2023, '四川', '物理', '本科一批', 548, 545),
(12, NULL, 2024, '四川', '物理', '本科一批', 560, 540),
(12, NULL, 2023, '四川', '物理', '本科一批', 555, 545);

-- 3. 补充历史一分一段（2024 物理类）
INSERT INTO score_segment (year, province, subject_type, score, cum_rank) VALUES
(2024, '四川', '物理', 680, 800),
(2024, '四川', '物理', 660, 3800),
(2024, '四川', '物理', 640, 10000),
(2024, '四川', '物理', 620, 20500),
(2024, '四川', '物理', 600, 35000),
(2024, '四川', '物理', 580, 54000),
(2024, '四川', '物理', 560, 77000),
(2024, '四川', '物理', 540, 105000),
(2024, '四川', '物理', 520, 138000),
(2024, '四川', '物理', 500, 178000),
(2024, '四川', '物理', 480, 224000),
(2024, '四川', '物理', 460, 275000);
