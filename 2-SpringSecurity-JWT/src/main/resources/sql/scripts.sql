INSERT INTO `accounts` (`customer_id`, `account_number`, `account_type`, `branch_address`, `created_at`)
VALUES (1, 1865764534, 'Savings', '123 Main Street, New York', CURDATE());

INSERT INTO `accounts` (`customer_id`, `account_number`, `account_type`, `branch_address`, `created_at`)
VALUES (1, 2365764008, 'Chequing', '25 Lascells Boulevard, Toronto', CURDATE());


-----------------------------------------------------------
drop table contact_us;
drop table authorities;
drop table accounts;
drop table customer;