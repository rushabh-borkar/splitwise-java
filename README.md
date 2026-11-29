# Splitwise Java Clone

A backend-focused Splitwise clone built using pure Java and OOP concepts.

## Completed Features

### Phase 1 - User Management
- `User` model with `equals` / `hashCode` based on `userId`
- `UserService` for user creation, retrieval, and listing (`HashMap`-based storage)

### Phase 2 - Expense Management
- `Expense`, `Split`, and `SplitType` models
- `ExpenseService` supporting expense recording and split breakdown printing

### Phase 3 - Balance Tracking
- `BalanceTracking` with pairwise net balance matrix (`Map<User, Map<User, Double>>`)
- Per-user (`showBalance`) and global (`showBalances`, `showNetBalances`) views

### Phase 4 - Debt Management
- `settleUp(payer, receiver, amount)` to record payments and clear/reduce debts
- `simplifyDebts()` using greedy creditor-debtor matching for minimum transactions

### Phase 5 - Exact & Percentage Splits
- `SplitType.EQUAL`, `SplitType.EXACT`, and `SplitType.PERCENTAGE`
- Validation ensuring exact splits sum to total amount and percentage splits sum to 100%

### Phase 6 - Group Expenses
- `Group` model and `GroupService` for group-scoped expenses, member validation, and group balances

### Phase 7 - Interactive CLI & Unit Tests
- Interactive CLI menu in `src/Main.java` (or run with `--demo` for a quick sample run)
- JUnit tests in `test/SplitWiseTest.java` covering all services, split types, debt simplification, and group validation

## Tech Stack
- Java
- Collections Framework (`HashMap`, `ArrayList`, `PriorityQueue`)
- JUnit (`lib/junit-platform-console-standalone-6.1.3.jar`)

## How to Compile, Run, and Test

```powershell
# Compile main sources
if (!(Test-Path out)) { New-Item -ItemType Directory -Path out | Out-Null }
javac -d out src/model/*.java src/service/*.java src/Main.java

# Run interactive CLI (or pass --demo for a sample run)
java -cp out Main

# Compile & run JUnit tests
javac -d out -cp "out;lib/junit-platform-console-standalone-6.1.3.jar" test/SplitWiseTest.java
java -jar lib/junit-platform-console-standalone-6.1.3.jar execute --class-path out --scan-class-path
```
