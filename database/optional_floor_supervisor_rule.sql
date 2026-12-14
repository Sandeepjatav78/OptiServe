-- OPTIONAL: database rule "only a FLOOR_SUPERVISOR can have floors, at most 2".
-- Run AFTER optiserve_public_schema.sql. Select ALL the text below and run it as ONE statement
-- (your extension may split on ";", so run each of the two blocks separately if needed).

-- Rule: only FLOOR_SUPERVISOR users can have floors, and at most 2 of them
CREATE FUNCTION check_user_floor() RETURNS trigger AS $$
BEGIN
    IF (SELECT role FROM users WHERE user_id = NEW.user_id) <> 'FLOOR_SUPERVISOR' THEN
        RAISE EXCEPTION 'Only a FLOOR_SUPERVISOR can be given floors (user_id %)', NEW.user_id;
    END IF;
    IF (SELECT COUNT(*) FROM user_floors WHERE user_id = NEW.user_id) >= 2 THEN
        RAISE EXCEPTION 'A Floor Supervisor can manage at most 2 floors (user_id %)', NEW.user_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql
SET search_path = public;   -- always look up "users" in this service's own schema

CREATE TRIGGER trg_user_floors_check
    BEFORE INSERT ON user_floors
    FOR EACH ROW EXECUTE FUNCTION check_user_floor();
