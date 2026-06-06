
UPDATE vehicle
   SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg/960px-Tesla_Model_3_%282023%29_Autofr%C3%BChling_Ulm_IMG_9282.jpg'
 WHERE type_id = (SELECT id FROM vehicle_type WHERE type_key = 'electric-car');

UPDATE vehicle
   SET image_url = 'https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Larry_vs_Harry_Miss_Bullitt.jpg/960px-Larry_vs_Harry_Miss_Bullitt.jpg'
 WHERE type_id = (SELECT id FROM vehicle_type WHERE type_key = 'cargo-bike');
