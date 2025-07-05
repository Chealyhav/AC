-- DOB Verification Stored Procedure by User ID
-- This procedure verifies DOB for a specific user ID

DELIMITER $$

CREATE OR REPLACE PROCEDURE SP_VERIFY_DOB_BY_USERID (
    IN p_userid INT,
    IN p_dob DATE,
    OUT p_code INT,
    OUT p_message VARCHAR(255)
)
BEGIN
    DECLARE v_dob DATE;

    -- Try to get the DOB for the given user ID
    SELECT dob INTO v_dob
    FROM users
    WHERE id = p_userid
    LIMIT 1;

    -- Check if user not found
    IF v_dob IS NULL THEN
        SET p_code = 1;
        SET p_message = 'User not found';
    ELSEIF v_dob = p_dob THEN
        SET p_code = 0;
        SET p_message = 'DOB valid';
    ELSE
        SET p_code = 2;
        SET p_message = 'DOB does not match';
    END IF;
END$$

DELIMITER ; 