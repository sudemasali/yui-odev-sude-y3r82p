CREATE FUNCTION prevent_transaction_deletion()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    RAISE EXCEPTION 'Transaction history cannot be deleted';
    RETURN NULL;
END;
$$;

CREATE TRIGGER protect_transaction_history
BEFORE DELETE OR TRUNCATE ON transactions
FOR EACH STATEMENT
EXECUTE FUNCTION prevent_transaction_deletion();