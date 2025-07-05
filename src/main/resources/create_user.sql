CREATE DEFINER=`root`@`localhost` PROCEDURE `create_user`(
    IN p_name VARCHAR(255),
    IN p_dob DATE,
    IN p_age INT,
    IN p_phone VARCHAR(15),
    IN p_address VARCHAR(255),
    OUT p_message VARCHAR(255)
--     OUT p_code INT DEFAULT 0
--     OUT p_status INT DEFAULT 0

)
BEGIN
    -- Declare variables first
    DECLARE v_exists INT DEFAULT 0;

    -- Input validation
    IF p_name IS NULL OR TRIM(p_name) = '' THEN
        SIGNAL SQLSTATE '45000'
--         p_code = 1;
--         p_status = false;
        SET MESSAGE_TEXT = 'Name cannot be empty';
END IF;

    IF p_dob IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Date of birth cannot be empty';
END IF;

    IF p_age IS NULL OR p_age <= 0 AND p_age > 120 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Age cannot be empty or less than 1';
        p_message = 'Age cannot be empty or less than 1';
END IF;

    IF p_phone IS NULL OR TRIM(p_phone) = '' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Phone number cannot be empty';
        p_message = 'Phone number cannot be empty';
END IF;

    IF p_address IS NULL OR TRIM(p_address) = '' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Address cannot be empty';
        p_message = 'Address cannot be empty';
END IF;

    -- Check for existing user with same name or date of birth
SELECT COUNT(*) INTO v_exists FROM users WHERE name = p_name AND dob = p_dob;

IF v_exists THEN
         SET p_message = 'User with this name and date of birth already exists';
        SIGNAL SQLSTATE '23000'
        SET MESSAGE_TEXT = p_message;
ELSE
	    INSERT INTO users (name, dob, age, phone, address)
    VALUES (p_name, p_dob, p_age, p_phone, p_address);


COMMIT;
SET p_message = 'User created successfully';
END IF;

END
