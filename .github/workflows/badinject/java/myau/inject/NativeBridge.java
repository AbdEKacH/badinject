package myau.inject;

public final class NativeBridge {
    static native void retransform(String[] names);

    public static byte[] transform(String name, byte[] bytes) {
        return bytes;
    }

    public static void install() {
    }

    public static void retransformLoaded() {
    }

    public static void start() {
        ModBootstrap.start();
    }
}
