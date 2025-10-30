package machine;

import java.util.*;
import model.*;
import state.*;

public class ATMMachineContext {
    private ATMState currentState;
    private Card currentCard;
    private Account currentAccount;
    private ATMInventory atmInventory;
    private Map<String, Account> accounts;
    private ATMStateFactory stateFactory;
    private TransactionType selectedOperation;

    public ATMMachineContext() {
        this.stateFactory = ATMStateFactory.getInstance();
        this.currentState = stateFactory.createIdleState();
        this.atmInventory = new ATMInventory();
        this.accounts = new HashMap<>();
        System.out.println("ATM initialized in: " + currentState.getStateName());
    }

    public void advanceState() {
        ATMState nextState = currentState.next(this);
        currentState = nextState;
        System.out.println("Current state: " + currentState.getStateName());
    }

    public void insertCard(Card card) {
        if (currentState instanceof state.IdleState) {
            System.out.println("Card inserted");
            this.currentCard = card;
            advanceState();
        } else {
            System.out.println("Cannot insert card in " + currentState.getStateName());
        }
    }

    public void enterPin(int pin) {
        if (currentState instanceof state.HasCardState) {
            if (currentCard.validatePin(pin)) {
                System.out.println("PIN authenticated successfully");
                currentAccount = accounts.get(currentCard.getAccountNumber());
                advanceState();
            } else {
                System.out.println("Invalid PIN. Please try again");
            }
        } else {
            System.out.println("Cannot enter PIN in " + currentState.getStateName());
        }
    }

    public void selectOperation(TransactionType type) {
        if (currentState instanceof state.SelectOperationState) {
            this.selectedOperation = type;
            System.out.println("Selected operation: " + type);
            advanceState();
        } else {
            System.out.println("Cannot select operation in " + currentState.getStateName());
        }
    }

    public void performTransaction(double amount) {
        if (currentState instanceof state.TransactionState) {
            try {
                if (selectedOperation == TransactionType.WITHDRAW_CASH) {
                    performWithdrawal(amount);
                } else if (selectedOperation == TransactionType.CHECK_BALANCE) {
                    checkBalance();
                }
                advanceState();
            } catch (Exception e) {
                System.out.println("Transaction failed: " + e.getMessage());
                currentState = stateFactory.createSelectOperationState();
            }
        } else {
            System.out.println("Cannot perform transaction in " + currentState.getStateName());
        }
    }

    private void performWithdrawal(double amount) throws Exception {
        if (!currentAccount.withdraw(amount)) {
            throw new Exception("Insufficient funds in account");
        }
        if (!atmInventory.hasSufficientCash((int) amount)) {
            currentAccount.deposit(amount);
            throw new Exception("Insufficient cash in ATM");
        }
        Map<CashType, Integer> dispensed = atmInventory.dispenseCash((int) amount);
        if (dispensed == null) {
            currentAccount.deposit(amount);
            throw new Exception("Unable to dispense exact amount");
        }
        System.out.println("Please collect your cash:");
        for (Map.Entry<CashType, Integer> e : dispensed.entrySet()) {
            System.out.println(e.getValue() + " x $" + e.getKey().value);
        }
    }

    private void checkBalance() {
        System.out.println("Your current balance is: $" + currentAccount.getBalance());
    }

    public void returnCard() {
        if (currentCard != null) {
            System.out.println("Card returned");
            resetATM();
        } else {
            System.out.println("No card to return");
        }
    }

    private void resetATM() {
        this.currentCard = null;
        this.currentAccount = null;
        this.selectedOperation = null;
        this.currentState = stateFactory.createIdleState();
    }

    // Getters
    public Card getCurrentCard() { return currentCard; }
    public Account getCurrentAccount() { return currentAccount; }
    public TransactionType getSelectedOperation() { return selectedOperation; }
    public ATMStateFactory getStateFactory() { return stateFactory; }

    public void addAccount(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }
}
