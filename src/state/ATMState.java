package state;

import machine.ATMMachineContext;

public interface ATMState {
    String getStateName();
    ATMState next(ATMMachineContext context);
}
