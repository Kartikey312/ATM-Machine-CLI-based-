package state;

import machine.ATMMachineContext;

public class SelectOperationState implements ATMState {
    public SelectOperationState() {
        System.out.println("ATM is in Select Operation State - Choose operation");
        System.out.println("1. Withdraw Cash\n2. Check Balance");
    }

    @Override
    public String getStateName() {
        return "SelectOperationState";
    }

    @Override
    public ATMState next(ATMMachineContext context) {
        if (context.getCurrentCard() == null)
            return context.getStateFactory().createIdleState();

        if (context.getSelectedOperation() != null)
            return context.getStateFactory().createTransactionState();

        return this;
    }
}
