package myau.inject;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Properties;

public final class ModBootstrap {
    private static volatile boolean started;

    public static void start() {
        if (started) return;
        started = true;
        try {
            File cfg = new File(System.getProperty("user.home"), ".badinject/config.properties");
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(cfg)) {
                p.load(in);
            }

            File modJar = new File(p.getProperty("mod"));
            String mainClass = p.getProperty("main");
            if (!modJar.isFile()) {
                Log.line("[BadInject] mod jar missing: " + modJar);
                return;
            }

            ClassLoader parent = ModBootstrap.class.getClassLoader();
            URLClassLoader cl = new URLClassLoader(new URL[]{modJar.toURI().toURL()}, parent);
            Class<?> c = Class.forName(mainClass, true, cl);
            Method init = c.getDeclaredMethod("init");
            init.setAccessible(true);
            init.invoke(null);
            Log.line("[BadInject] mod started: " + mainClass);
        } catch (Throwable t) {
            Log.line("[BadInject] mod start failed: " + t);
        }
    }
}
