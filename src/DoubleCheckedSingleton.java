import java.io.Serializable;

final class DoubleCheckedSingleton implements Serializable, Cloneable {
    private static final long serialVersionUID = 1L;


    // volatile is required for correct double-checked locking
    private static volatile DoubleCheckedSingleton instance;


    // flag to detect reflection attempts (safe-guard)
    private static boolean instanceCreated = false;


    private DoubleCheckedSingleton() {
// Reflection guard: constructor çağrıldığında zaten bir instance varsa yeni instance oluşturulmasını engelle
        if (instanceCreated) {
            throw new RuntimeException("Reflection ile yeni singleton oluşturulmasına izin verilmiyor");
        }
// iş bittikten sonra flag'i set et
        instanceCreated = true;


// (isteğe bağlı) başka initialization kodu
    }


    public static DoubleCheckedSingleton getInstance() {
        if (instance == null) {
            synchronized (DoubleCheckedSingleton.class) {
                if (instance == null) {
                    instance = new DoubleCheckedSingleton();
                }
            }
        }
        return instance;
    }


    // Serialization güvenliği: deserialize edildiğinde aynı instance'ı döndür
    private Object readResolve() {
        return getInstance();
    }


    // Clone koruması
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Singleton klonlanamaz");
    }


    @Override
    public String toString() {
        return "DoubleCheckedSingleton@" + Integer.toHexString(System.identityHashCode(this));
    }
}