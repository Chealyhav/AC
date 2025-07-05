DELIMITER //

-- User registration procedure
CREATE PROCEDURE register_user(
    IN in_email VARCHAR(255),
    IN in_password VARCHAR(255),
    IN in_phone VARCHAR(20),
    IN in_date_of_birth DATE,
    OUT out_user_id VARCHAR(36),
    OUT out_message VARCHAR(255),
    OUT out_status VARCHAR(20)
)
BEGIN
    DECLARE user_exists INT;
    
    -- Check if email already exists
    SELECT COUNT(*) INTO user_exists FROM users WHERE email = in_email;
    
    IF user_exists > 0 THEN
        SET out_status = 'ERROR';
        SET out_message = 'Email already registered';
    ELSE
        -- Generate UUID for user_id
        SET out_user_id = UUID();
        
        -- Insert new user
        INSERT INTO users (
            user_id,
            email,
            password,
            phone,
            date_of_birth,
            status,
            created_at,
            updated_at
        ) VALUES (
            out_user_id,
            in_email,
            in_password,
            in_phone,
            in_date_of_birth,
            'ACTIVE',
            NOW(),
            NOW()
        );
        
        SET out_status = 'SUCCESS';
        SET out_message = 'User registered successfully';
    END IF;
END //

-- Login procedure
CREATE PROCEDURE login_user(
    IN in_email VARCHAR(255),
    IN in_password VARCHAR(255),
    OUT out_user_id VARCHAR(36),
    OUT out_message VARCHAR(255),
    OUT out_status VARCHAR(20)
)
BEGIN
    DECLARE user_exists INT;
    
    -- Check credentials
    SELECT COUNT(*) INTO user_exists 
    FROM users 
    WHERE email = in_email AND password = in_password;
    
    IF user_exists > 0 THEN
        SELECT user_id INTO out_user_id 
        FROM users 
        WHERE email = in_email;
        
        SET out_status = 'SUCCESS';
        SET out_message = 'Login successful';
    ELSE
        SET out_status = 'ERROR';
        SET out_message = 'Invalid credentials';
    END IF;
END //

-- Generate and store OTP
CREATE PROCEDURE generate_otp(
    IN in_user_id VARCHAR(36),
    IN in_request_id VARCHAR(36),
    OUT out_otp VARCHAR(6),
    OUT out_message VARCHAR(255),
    OUT out_status VARCHAR(20)
)
BEGIN
    -- Generate 6-digit OTP
    SET out_otp = LPAD(FLOOR(RAND() * 1000000), 6, '0');
    
    -- Store OTP with expiry
    INSERT INTO otp_verification (
        user_id,
        request_id,
        otp,
        expiry_time,
        created_at
    ) VALUES (
        in_user_id,
        in_request_id,
        out_otp,
        DATE_ADD(NOW(), INTERVAL 10 MINUTE),
        NOW()
    );
    
    SET out_status = 'SUCCESS';
    SET out_message = 'OTP generated successfully';
END //

-- Verify OTP
CREATE PROCEDURE verify_otp(
    IN in_user_id VARCHAR(36),
    IN in_request_id VARCHAR(36),
    IN in_otp VARCHAR(6),
    OUT out_message VARCHAR(255),
    OUT out_status VARCHAR(20)
)
BEGIN
    DECLARE otp_exists INT;
    DECLARE is_expired INT;
    
    -- Check if OTP exists and is valid
    SELECT COUNT(*) INTO otp_exists 
    FROM otp_verification 
    WHERE user_id = in_user_id 
    AND request_id = in_request_id 
    AND otp = in_otp 
    AND expiry_time > NOW();
    
    IF otp_exists > 0 THEN
        -- Mark OTP as used
        UPDATE otp_verification 
        SET used = true 
        WHERE user_id = in_user_id 
        AND request_id = in_request_id;
        
        SET out_status = 'SUCCESS';
        SET out_message = 'OTP verified successfully';
    ELSE
        SET out_status = 'ERROR';
        SET out_message = 'Invalid or expired OTP';
    END IF;
END //

-- Verify web token
CREATE PROCEDURE verify_webtoken(
    IN in_user_id VARCHAR(36),
    IN in_request_id VARCHAR(36),
    IN in_dob VARCHAR(10),
    OUT out_message VARCHAR(255),
    OUT out_status VARCHAR(20),
    OUT out_request_id VARCHAR(36)
)
BEGIN
    DECLARE user_exists INT;
    DECLARE dob_match INT;
    
    -- Check if user exists and DOB matches
    SELECT COUNT(*) INTO user_exists 
    FROM users 
    WHERE user_id = in_user_id;
    
    IF user_exists = 0 THEN
        SET out_status = 'ERROR';
        SET out_message = 'User not found';
    ELSE
        SELECT COUNT(*) INTO dob_match 
        FROM users 
        WHERE user_id = in_user_id 
        AND DATE_FORMAT(date_of_birth, '%d-%m-%Y') = in_dob;
        
        IF dob_match = 0 THEN
            SET out_status = 'ERROR';
            SET out_message = 'Invalid date of birth';
        ELSE
            -- Generate new request ID for OTP
            SET out_request_id = UUID();
            SET out_status = 'SUCCESS';
            SET out_message = 'Web token verified successfully';
        END IF;
    END IF;
END //

-- Forgot password procedure
CREATE PROCEDURE forgot_password(
    IN in_email VARCHAR(255),
    IN in_phone VARCHAR(20),
    IN in_user_id VARCHAR(36),
    OUT out_message VARCHAR(255),
    OUT out_status VARCHAR(20),
    OUT out_request_id VARCHAR(36)
)
BEGIN
    DECLARE user_exists INT;
    
    -- Check if user exists with matching email and phone
    SELECT COUNT(*) INTO user_exists 
    FROM users 
    WHERE user_id = in_user_id 
    AND email = in_email 
    AND phone = in_phone;
    
    IF user_exists = 0 THEN
        SET out_status = 'ERROR';
        SET out_message = 'Invalid user information';
    ELSE
        -- Generate new request ID for OTP
        SET out_request_id = UUID();
        SET out_status = 'SUCCESS';
        SET out_message = 'User verified successfully';
    END IF;
END //

-- Update password procedure
CREATE PROCEDURE update_password(
    IN in_user_id VARCHAR(36),
    IN in_new_password VARCHAR(255),
    OUT out_message VARCHAR(255),
    OUT out_status VARCHAR(20)
)
BEGIN
    DECLARE user_exists INT;
    
    -- Check if user exists
    SELECT COUNT(*) INTO user_exists 
    FROM users 
    WHERE user_id = in_user_id;
    
    IF user_exists = 0 THEN
        SET out_status = 'ERROR';
        SET out_message = 'User not found';
    ELSE
        -- Update password
        UPDATE users 
        SET password = in_new_password,
            updated_at = NOW()
        WHERE user_id = in_user_id;
        
        SET out_status = 'SUCCESS';
        SET out_message = 'Password updated successfully';
    END IF;
END //

DELIMITER ; 