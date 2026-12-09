 Transactions

## Objective

Practice MySQL transactions by transferring money between bank accounts, handling failures with `ROLLBACK`, and understanding concurrent transaction problems using two MySQL sessions.

## Topics Covered

### 1. Transactions

A transaction is a group of SQL operations treated as one logical unit.

Important commands:

| Command | Purpose |
|---|---|
| `START TRANSACTION` | Begins a transaction |
| `COMMIT` | Permanently saves changes |
| `ROLLBACK` | Cancels uncommitted changes |
| `SAVEPOINT` | Creates a point to roll back to |
| `SELECT FOR UPDATE` | Locks selected rows for updates |

### 2. Bank Transfer Using COMMIT

Created a database named `day21_bank_lab` and an `accounts` table.

Sample accounts:

| Account | Initial Balance |
|---|---:|
| Arun | 5000 |
| Bala | 3000 |

Transferred ₹1000 from Arun to Bala.

Operations:
1. Start a transaction.
2. Deduct ₹1000 from Arun.
3. Add ₹1000 to Bala.
4. Commit the transaction.

Expected result:

| Account | Final Balance |
|---|---:|
| Arun | 4000 |
| Bala | 4000 |

**Concept:** COMMIT permanently saves all successful transaction changes.

### 3. Forced Failure Using ROLLBACK

Attempted to deduct more money than Arun's available balance.

The account table had a CHECK constraint to prevent negative balances.

When the operation failed, the transaction was rolled back.

**Concept:** ROLLBACK cancels uncommitted transaction changes and restores the previous state.

Note: A failed SQL statement does not necessarily roll back the entire MySQL transaction automatically. Explicitly use `ROLLBACK` when required.

### 4. Lost Update Problem

Used two separate MySQL Workbench connections:

- Session A
- Session B

Both sessions read Arun's balance as ₹5000.

Session A calculated a withdrawal of ₹500:

`5000 - 500 = 4500`

Session B calculated a withdrawal of ₹800:

`5000 - 800 = 4200`

Both sessions then updated the balance using their previously calculated values.

If Session B saves ₹4200 first and Session A subsequently saves ₹4500, Session A overwrites Session B's update.

Expected correct balance:

`5000 - 500 - 800 = 3700`

But the final balance becomes ₹4500.

**Concept:** A lost update happens when concurrent transactions overwrite each other's changes because they use outdated data.

### 5. Preventing Lost Updates Using SELECT FOR UPDATE

Used `SELECT FOR UPDATE` inside an active transaction.

It locks the selected account row until the transaction finishes.

Process:

1. Session A starts a transaction.
2. Session A executes `SELECT ... FOR UPDATE`.
3. Session B tries to lock the same row and waits.
4. Session A updates the balance and commits.
5. Session B obtains the lock and reads the updated balance.
6. Session B updates the balance and commits.

Final balance:

`5000 - 500 - 800 = 3700`

**Concept:** `SELECT FOR UPDATE` prevents other transactions from modifying or locking the selected row until the current transaction commits or rolls back.

### 6. InnoDB and Row-Level Locking

InnoDB is a MySQL storage engine that supports transactions and row-level locking.

Important points:

- Supports ACID properties.
- Supports COMMIT and ROLLBACK.
- Provides row-level locks.
- Supports `SELECT FOR UPDATE`.
- Releases transaction locks after COMMIT or ROLLBACK.

### 7. ACID Properties

| Property | Meaning |
|---|---|
| Atomicity | All operations succeed or the transaction is rolled back. |
| Consistency | Data remains valid before and after a transaction. |
| Isolation | Concurrent transactions should not interfere incorrectly. |
| Durability | Committed changes are permanently saved. |

## Practical Work Completed

- Created the `day21_bank_lab` database.
- Created the bank accounts table using InnoDB.
- Performed a bank transfer using COMMIT.
- Tested a failed transaction using ROLLBACK.
- Opened two separate MySQL Workbench sessions.
- Inspected active connections using `SHOW FULL PROCESSLIST`.
- Investigated unfinished transactions using `information_schema.innodb_trx`.
- Studied the lost update problem.
- Learned how `SELECT FOR UPDATE` prevents concurrent update conflicts.

## Key Takeaways

- Transactions help maintain data consistency.
- COMMIT saves changes; ROLLBACK cancels uncommitted changes.
- Concurrent transactions can cause lost updates.
- `SELECT FOR UPDATE` locks rows during a transaction.
- InnoDB provides transaction and locking support.
- Always finish transactions with COMMIT or ROLLBACK to avoid leaving locks open.

## Tools Used

- Visual Studio Code – SQL script editing.
- MySQL Workbench – SQL execution and multiple sessions.
- MySQL 8.0 – Database and transaction management.
