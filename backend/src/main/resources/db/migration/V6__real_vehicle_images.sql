-- Replace placeholder images with real vehicle photos (Wikimedia Commons,
-- freely licensed). Applied as a new migration: V3 stays untouched so
-- existing databases keep passing Flyway checksum validation.

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg/800px-Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg'
 WHERE brand = 'Tesla' AND model = 'Model 3';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e7/Tesla_Model_Y_Premium_%28Facelift%29_%E2%80%93_f_05052026.jpg/800px-Tesla_Model_Y_Premium_%28Facelift%29_%E2%80%93_f_05052026.jpg'
 WHERE brand = 'Tesla' AND model = 'Model Y';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/5/55/2025_Volkswagen_ID4_Pro_Redspot_front.jpg/800px-2025_Volkswagen_ID4_Pro_Redspot_front.jpg'
 WHERE brand = 'Volkswagen' AND model = 'ID.4';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/2/22/2020_Volkswagen_ID.3_1st_Front.jpg/800px-2020_Volkswagen_ID.3_1st_Front.jpg'
 WHERE brand = 'Volkswagen' AND model = 'ID.3';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/a/ad/BMW_i4_IMG_6695.jpg/800px-BMW_i4_IMG_6695.jpg'
 WHERE brand = 'BMW' AND model = 'i4 eDrive40';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/0/05/2021_Audi_Q4_e-tron_Sport_35.jpg/800px-2021_Audi_Q4_e-tron_Sport_35.jpg'
 WHERE brand = 'Audi' AND model = 'Q4 e-tron';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/8/85/Hyundai_Ioniq_5_AWD_Techniq-Paket_%E2%80%93_f_31122024.jpg/800px-Hyundai_Ioniq_5_AWD_Techniq-Paket_%E2%80%93_f_31122024.jpg'
 WHERE brand = 'Hyundai' AND model = 'IONIQ 5';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/d/d9/2021_Kia_EV6_GT-Line_S.jpg/800px-2021_Kia_EV6_GT-Line_S.jpg'
 WHERE brand = 'Kia' AND model = 'EV6';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/4/42/Renault_M%C3%A9gane_E-Tech_IMG_4064.jpg/800px-Renault_M%C3%A9gane_E-Tech_IMG_4064.jpg'
 WHERE brand = 'Renault' AND model = 'Mégane E-Tech';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/c/ca/Polestar_2_%E2%80%93_f_02042021.jpg/800px-Polestar_2_%E2%80%93_f_02042021.jpg'
 WHERE brand = 'Polestar' AND model = '2 Long Range';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Bicycle%2C_IAA_2021%2C_Munich_%28IAA10309%29.jpg/960px-Bicycle%2C_IAA_2021%2C_Munich_%28IAA10309%29.jpg'
 WHERE brand = 'Riese & Müller' AND model = 'Load4 75';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/1/18/WorkCycles-Cargobike-delivery.JPG/800px-WorkCycles-Cargobike-delivery.JPG'
 WHERE brand = 'Urban Arrow' AND model = 'Family';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/d/d4/00_0979_Freight_bicycles.jpg/800px-00_0979_Freight_bicycles.jpg'
 WHERE brand = 'Babboe' AND model = 'Curve Mountain';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Larry_vs_Harry_Miss_Bullitt.jpg/800px-Larry_vs_Harry_Miss_Bullitt.jpg'
 WHERE brand = 'Larry vs Harry' AND model = 'Bullitt';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/2/23/Tern_bicycle.jpg/960px-Tern_bicycle.jpg'
 WHERE brand = 'Tern' AND model = 'GSD S10';

UPDATE vehicle SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/6/65/A_Nihola_in_South_Pasadena%27s_Garfield_Park.jpg/800px-A_Nihola_in_South_Pasadena%27s_Garfield_Park.jpg'
 WHERE brand = 'Cube' AND model = 'Trike Cargo Hybrid';
