package injector;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.FlowLayout;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.jar.JarFile;

public class Main {
    static File mod;
    static File loader;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::gui);
    }

    static void gui() {
        JFrame f = new JFrame("BadInject");
        f.setSize(480, 180);
        f.setLayout(new FlowLayout());

        JButton bMod = new JButton("اختر مود (.jar)");
        JButton bLoader = new JButton("اختر myau_loader.exe");
        JLabel lMod = new JLabel("no mod");
        JLabel lLoader = new JLabel("no loader");
        JButton go = new JButton("Inject");
        go.setEnabled(false);

        bMod.addActionListener(e -> {
            mod = pick(f);
            if (mod != null) lMod.setText(mod.getName());
            go.setEnabled(mod != null && loader != null);
        });
        bLoader.addActionListener(e -> {
            loader = pick(f);
            if (loader != null) lLoader.setText(loader.getName());
            go.setEnabled(mod != null && loader != null);
        });

        go.addActionListener(e -> new Thread(() -> {
            try {
                File dir = new File(System.getProperty("user.home"), ".badinject");
                dir.mkdirs();
                Files.write(new File(dir, "config.properties").toPath(),
                        ("mod=" + mod.getAbsolutePath() + "\nmain=" + detectMain(mod) + "\n")
                                .getBytes(StandardCharsets.UTF_8));
                new ProcessBuilder(loader.getAbsolutePath()).inheritIO().start();
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(f,
                        "تم الحقن — راجع %TEMP%\\myau-native.log"));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(f, "فشل: " + ex));
            }
        }).start());

        f.add(bMod);
        f.add(lMod);
        f.add(bLoader);
        f.add(lLoader);
        f.add(go);
        f.setVisible(true);
    }

    static File pick(JFrame f) {
        JFileChooser c = new JFileChooser();
        return c.showOpenDialog(f) == JFileChooser.APPROVE_OPTION ? c.getSelectedFile() : null;
    }

    static String detectMain(File mod) throws Exception {
        try (JarFile zf = new JarFile(mod)) {
            if (zf.getEntry("mcmod.info") != null) {
                String xml = new String(zf.getInputStream(zf.getEntry("mcmod.info")).readAllBytes(),
                        StandardCharsets.UTF_8);
                java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("<mainClass>\\s*([^<\\s]+)").matcher(xml);
                if (m.find()) return m.group(1);
            }
            java.util.Enumeration<java.util.zip.ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                String n = en.nextElement().getName();
                if (n.endsWith("/Main.class")) {
                    return n.substring(0, n.length() - 6).replace('/', '.');
                }
            }
        }
        throw new IllegalStateException("ما لقيت كلاس رئيسي بالمود");
    }
}
