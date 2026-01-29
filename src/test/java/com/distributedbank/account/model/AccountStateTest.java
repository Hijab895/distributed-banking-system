package com.distributedbank.account;

import com.distributedbank.account.model.AccountState;

public class AccountStateTest {

    public static void main(String[] args) {
        System.out.println("=== AccountState Enum Tests ===\n");

        testEnumValues();
        testEnumValueOf();
        testEnumEquality();
        testEnumToString();
        testEnumOrdinal();
        testEnumName();
        testEnumComparison();
        testEnumInSwitch();
        testAllStatesPresent();

        System.out.println("\n=== All AccountState Tests Completed ===");
    }

    private static void testEnumValues() {
        System.out.println("TEST: AccountState.values()");

        AccountState[] states = AccountState.values();
        System.out.println("  Total number of states: " + states.length);

        System.out.println("  All states:");
        for (AccountState state : states) {
            System.out.println("    - " + state);
        }

        if (states.length == 3) {
            System.out.println("  PASS: AccountState has 3 values\n");
        } else {
            System.out.println("  FAIL: Expected 3 values, got " + states.length + "\n");
        }
    }

    private static void testEnumValueOf() {
        System.out.println("TEST: AccountState.valueOf()");

        try {
            AccountState active = AccountState.valueOf("ACTIVE");
            AccountState frozen = AccountState.valueOf("FROZEN");
            AccountState closed = AccountState.valueOf("CLOSED");

            System.out.println("  valueOf(\"ACTIVE\"): " + active);
            System.out.println("  valueOf(\"FROZEN\"): " + frozen);
            System.out.println("  valueOf(\"CLOSED\"): " + closed);

            if (active == AccountState.ACTIVE &&
                    frozen == AccountState.FROZEN &&
                    closed == AccountState.CLOSED) {
                System.out.println("  PASS: valueOf() works correctly\n");
            } else {
                System.out.println("  FAIL: valueOf() returned incorrect values\n");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("  FAIL: valueOf() threw exception: " + e.getMessage() + "\n");
        }
    }

    private static void testEnumEquality() {
        System.out.println("TEST: AccountState Equality");

        AccountState state1 = AccountState.ACTIVE;
        AccountState state2 = AccountState.ACTIVE;
        AccountState state3 = AccountState.FROZEN;

        System.out.println("  ACTIVE == ACTIVE: " + (state1 == state2));
        System.out.println("  ACTIVE == FROZEN: " + (state1 == state3));
        System.out.println("  ACTIVE.equals(ACTIVE): " + state1.equals(state2));
        System.out.println("  ACTIVE.equals(FROZEN): " + state1.equals(state3));

        if (state1 == state2 && state1 != state3 &&
                state1.equals(state2) && !state1.equals(state3)) {
            System.out.println("  PASS: Equality works correctly\n");
        } else {
            System.out.println("  FAIL: Equality test failed\n");
        }
    }

    private static void testEnumToString() {
        System.out.println("TEST: AccountState.toString()");

        String activeStr = AccountState.ACTIVE.toString();
        String frozenStr = AccountState.FROZEN.toString();
        String closedStr = AccountState.CLOSED.toString();

        System.out.println("  ACTIVE.toString(): " + activeStr);
        System.out.println("  FROZEN.toString(): " + frozenStr);
        System.out.println("  CLOSED.toString(): " + closedStr);

        if ("ACTIVE".equals(activeStr) &&
                "FROZEN".equals(frozenStr) &&
                "CLOSED".equals(closedStr)) {
            System.out.println("  PASS: toString() returns correct values\n");
        } else {
            System.out.println("  FAIL: toString() returned incorrect values\n");
        }
    }

    private static void testEnumOrdinal() {
        System.out.println("TEST: AccountState.ordinal()");

        int activeOrdinal = AccountState.ACTIVE.ordinal();
        int frozenOrdinal = AccountState.FROZEN.ordinal();
        int closedOrdinal = AccountState.CLOSED.ordinal();

        System.out.println("  ACTIVE.ordinal(): " + activeOrdinal);
        System.out.println("  FROZEN.ordinal(): " + frozenOrdinal);
        System.out.println("  CLOSED.ordinal(): " + closedOrdinal);

        if (activeOrdinal == 0 && frozenOrdinal == 1 && closedOrdinal == 2) {
            System.out.println("  PASS: Ordinal values are correct (0, 1, 2)\n");
        } else {
            System.out.println("  FAIL: Ordinal values are incorrect\n");
        }
    }

    private static void testEnumName() {
        System.out.println("TEST: AccountState.name()");

        String activeName = AccountState.ACTIVE.name();
        String frozenName = AccountState.FROZEN.name();
        String closedName = AccountState.CLOSED.name();

        System.out.println("  ACTIVE.name(): " + activeName);
        System.out.println("  FROZEN.name(): " + frozenName);
        System.out.println("  CLOSED.name(): " + closedName);

        if ("ACTIVE".equals(activeName) &&
                "FROZEN".equals(frozenName) &&
                "CLOSED".equals(closedName)) {
            System.out.println("  PASS: name() returns correct values\n");
        } else {
            System.out.println("  FAIL: name() returned incorrect values\n");
        }
    }

    private static void testEnumComparison() {
        System.out.println("TEST: AccountState Comparison");

        AccountState active = AccountState.ACTIVE;
        AccountState frozen = AccountState.FROZEN;
        AccountState closed = AccountState.CLOSED;

        int activeFrozenCompare = active.compareTo(frozen);
        int frozenClosedCompare = frozen.compareTo(closed);
        int activeActiveCompare = active.compareTo(active);

        System.out.println("  ACTIVE.compareTo(FROZEN): " + activeFrozenCompare);
        System.out.println("  FROZEN.compareTo(CLOSED): " + frozenClosedCompare);
        System.out.println("  ACTIVE.compareTo(ACTIVE): " + activeActiveCompare);

        if (activeFrozenCompare < 0 &&
                frozenClosedCompare < 0 &&
                activeActiveCompare == 0) {
            System.out.println("  PASS: compareTo() works correctly\n");
        } else {
            System.out.println("  FAIL: compareTo() failed\n");
        }
    }

    private static void testEnumInSwitch() {
        System.out.println("TEST: AccountState in Switch Statement");

        String activeResult = getStateDescription(AccountState.ACTIVE);
        String frozenResult = getStateDescription(AccountState.FROZEN);
        String closedResult = getStateDescription(AccountState.CLOSED);

        System.out.println("  ACTIVE description: " + activeResult);
        System.out.println("  FROZEN description: " + frozenResult);
        System.out.println("  CLOSED description: " + closedResult);

        if ("Account is active and operational".equals(activeResult) &&
                "Account is frozen".equals(frozenResult) &&
                "Account is closed".equals(closedResult)) {
            System.out.println("  PASS: Switch statement works correctly\n");
        } else {
            System.out.println("  FAIL: Switch statement failed\n");
        }
    }

    private static void testAllStatesPresent() {
        System.out.println("TEST: All Expected States Present");

        boolean hasActive = false;
        boolean hasFrozen = false;
        boolean hasClosed = false;

        for (AccountState state : AccountState.values()) {
            switch (state) {
                case ACTIVE:
                    hasActive = true;
                    break;
                case FROZEN:
                    hasFrozen = true;
                    break;
                case CLOSED:
                    hasClosed = true;
                    break;
            }
        }

        System.out.println("  Has ACTIVE: " + hasActive);
        System.out.println("  Has FROZEN: " + hasFrozen);
        System.out.println("  Has CLOSED: " + hasClosed);

        if (hasActive && hasFrozen && hasClosed) {
            System.out.println("  PASS: All expected states are present\n");
        } else {
            System.out.println("  FAIL: Some expected states are missing\n");
        }
    }

    private static String getStateDescription(AccountState state) {
        switch (state) {
            case ACTIVE:
                return "Account is active and operational";
            case FROZEN:
                return "Account is frozen";
            case CLOSED:
                return "Account is closed";
            default:
                return "Unknown state";
        }
    }
}
