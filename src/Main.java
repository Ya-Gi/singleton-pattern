import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.CountDownLatch;

/**
 * - tek dosyada birkaç farklı güvenli Singleton uygulaması
 * - Double-checked locking (volatile)
 * - Initialization-on-demand holder idiom (lazy, thread-safe)
 * - Enum singleton (en güvenlisi: serialization + reflection'a karşı doğal koruma)
 * - Serialization-safe (readResolve)
 * - Reflection koruması (constructor içindeki kontrol)
 * - Cloning koruması (clone() override)
 *
 * Tek bir demo class (SingletonDemo) içinde örnek kullanım ve testler bulunur.
 */
void main() throws InterruptedException, IOException, ClassNotFoundException {
    System.out.println("--- Singleton Demo Başlıyor ---\n");


// 1) DoubleCheckedSingleton test (çoklu thread)
    int threads = 10;
    final CountDownLatch latch = new CountDownLatch(threads);
    for (int i = 0; i < threads; i++) {
        new Thread(() -> {
            DoubleCheckedSingleton instance = DoubleCheckedSingleton.getInstance();
            System.out.println(Thread.currentThread().getName() + " -> " + instance);
            latch.countDown();
        }, "T-" + i).start();
    }
    latch.await();


// 2) HolderSingleton (Initialization-on-demand) kullanım
    System.out.println("HolderSingleton: " + HolderSingleton.getInstance());


// 3) Enum singleton kullanım
    System.out.println("EnumSingleton: " + EnumSingleton.INSTANCE);


// 4) Serialization güvenliği testi (DoubleCheckedSingleton)
    String file = "singleton.ser";
    serialize(DoubleCheckedSingleton.getInstance(), file);
    DoubleCheckedSingleton deserialized = (DoubleCheckedSingleton) deserialize(file);
    System.out.println("Deserialized DoubleCheckedSingleton: " + deserialized);
    System.out.println("Aynı instance mı (==)? : " + (deserialized == DoubleCheckedSingleton.getInstance()));


// 5) Reflection ile instantiation denemesi (koruma gösterimi)
    try {
        Constructor<DoubleCheckedSingleton> cons = DoubleCheckedSingleton.class.getDeclaredConstructor();
        cons.setAccessible(true);
        DoubleCheckedSingleton reflectInstance = cons.newInstance(); // bu satır exception atmalı
        System.out.println("Reflection ile yeni instance: " + reflectInstance);
    } catch (InvocationTargetException ite) {
        System.out.println("Reflection denemesi başarısız: " + ite.getTargetException());
    } catch (Exception e) {
        System.out.println("Reflection denemesi sırasında hata: " + e);
    }


// 6) Clone denemesi (klonlama koruması)
    try {
        DoubleCheckedSingleton s = DoubleCheckedSingleton.getInstance();
        DoubleCheckedSingleton cloned = (DoubleCheckedSingleton) s.clone();
        System.out.println("Clone başardı (olmamalı): " + cloned);
    } catch (CloneNotSupportedException cns) {
        System.out.println("Clone engellendi: " + cns.getMessage());
    }


    System.out.println("\n--- Demo Bitti ---");
}


// Basit serializer helper
private static void serialize(Object obj, String filename) throws IOException {
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
        oos.writeObject(obj);
    }
}


private static Object deserialize(String filename) throws IOException, ClassNotFoundException {
    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
        return ois.readObject();
    }
}

