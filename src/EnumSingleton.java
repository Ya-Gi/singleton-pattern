/**
 * 3) Enum singleton - Serialization ve reflection'a karşı en sağlam yöntem
 * - Java dil düzeyinde garantisi vardır: tek instance, serialization/readResolve gerektirmez
 */
enum EnumSingleton {
    INSTANCE;


    // örnek state
    private int value = 42;


    public int getValue() {
        return value;
    }


    public void setValue(int newValue) {
        this.value = newValue;
    }


    @Override
    public String toString() {
        return "EnumSingleton(" + value + ")@" + Integer.toHexString(System.identityHashCode(this));
    }
}