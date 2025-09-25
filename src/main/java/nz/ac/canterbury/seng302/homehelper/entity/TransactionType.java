package nz.ac.canterbury.seng302.homehelper.entity;

public enum TransactionType {
    TOPUP(0),
    DONATION_TO(1),
    DONATION_FROM(2);

    private final int value;

    TransactionType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static TransactionType fromInt(int value) {
        for (TransactionType type : TransactionType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid TransactionType value: " + value);
    }

}
