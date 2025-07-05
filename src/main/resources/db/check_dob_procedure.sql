CREATE PROCEDURE CheckDOB(IN dob DATE)
BEGIN
    DECLARE userCount INT;
    SELECT COUNT(*) INTO userCount FROM users WHERE date_of_birth = dob;
    IF userCount > 0 THEN
        SELECT 'DOB found' AS message;
    ELSE
        SELECT 'DOB not found' AS message;
    END IF;
END;