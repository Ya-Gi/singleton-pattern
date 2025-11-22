/**
 * 2) Initialization-on-demand holder idiom (en zarif lazy, thread-safe)
 * - JVM sınıf yükleme mekanizmasına güvenerek thread-safe lazy init sağlar
 */
final class HolderSingleton {
    private HolderSingleton() {
// ekstra koruma: reflection'a karşı
        if (Holder.INSTANCE != null) {
            throw new RuntimeException("Reflection ile oluşturma engellendi");
        }
    }


    private static class Holder {
        private static final HolderSingleton INSTANCE = new HolderSingleton();
    }


    public static HolderSingleton getInstance() {
        return Holder.INSTANCE;
    }


    @Override
    public String toString() {
        return "HolderSingleton@" + Integer.toHexString(System.identityHashCode(this));
    }
}