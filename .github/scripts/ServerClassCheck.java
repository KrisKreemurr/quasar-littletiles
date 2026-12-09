import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/** Loads (links + initializes) every non-client LittleTiles class on a dedicated-server classpath and reports any that need client-only
 * classes. NeoForge 26.x no longer strips @OnlyIn(Dist.CLIENT) code, so such classes crash a dedicated server when they are first used.
 * Usage: java ServerClassCheck.java <mod jar> <server dir> [extra jars...] */
public class ServerClassCheck {
    
    /** Client-only by design and never loaded on a server (only reached from client code paths). */
    static final java.util.Set<String> CLIENT_ONLY = java.util.Set.of("team.creative.littletiles.common.entity.particle.LittleParticle", // a client Particle, spawned via client/render/particle/LittleParticleSpawner
        "team.creative.littletiles.common.math.face.LittleFace$1" // enum switch map for FaceInfo.Extent, only built when render faces are generated
    );
    
    static boolean isClientLeak(Throwable t) {
        for (Throwable c = t; c != null; c = c.getCause()) {
            String m = String.valueOf(c.getMessage());
            if (m.contains("net/minecraft/client") || m.contains("net.minecraft.client") || m.contains("com/mojang/blaze3d") || m.contains(
                "com.mojang.blaze3d") || m.contains("neoforge/client") || m.contains("neoforge.client"))
                return true;
        }
        return false;
    }
    
    static String describe(Throwable t) {
        StringBuilder b = new StringBuilder();
        for (Throwable c = t; c != null; c = c.getCause())
            b.append(c.getClass().getSimpleName()).append(": ").append(c.getMessage()).append(" | ");
        return b.toString();
    }
    
    public static void main(String[] args) throws Exception {
        Path modJar = Path.of(args[0]);
        List<URL> urls = new ArrayList<>();
        try (Stream<Path> s = Files.walk(Path.of(args[1], "libraries"))) {
            s.filter(p -> p.toString().endsWith(".jar")).forEach(p -> {
                try {
                    urls.add(p.toUri().toURL());
                } catch (Exception e) {}
            });
        }
        urls.add(modJar.toUri().toURL());
        for (int i = 2; i < args.length; i++)
            urls.add(new File(args[i]).toURI().toURL());
        
        URLClassLoader loader = new URLClassLoader(urls.toArray(URL[]::new), ClassLoader.getPlatformClassLoader());
        TreeMap<String, String> leaks = new TreeMap<>();
        int checked = 0, otherErrors = 0;
        try (JarFile jar = new JarFile(modJar.toFile())) {
            List<String> names = jar.stream().map(e -> e.getName()).filter(n -> n.endsWith(".class") && !n.contains("module-info") && !n.contains(
                "package-info")).filter(n -> !n.startsWith("team/creative/littletiles/client/") && !n.startsWith("team/creative/littletiles/mixin/"))
                    .map(n -> n.substring(0, n.length() - 6).replace('/', '.')).sorted().toList();
            for (String name : names) {
                checked++;
                try {
                    Class.forName(name, true, loader);
                } catch (Throwable t) {
                    if (isClientLeak(t) && !CLIENT_ONLY.contains(name))
                        leaks.put(name, describe(t));
                    else
                        otherErrors++;
                }
            }
        }
        System.out.println("Checked " + checked + " common classes; " + otherErrors + " failed for non-client reasons (ignored, usually static init needing a running game)");
        if (leaks.isEmpty()) {
            System.out.println("No client-only class leaks found.");
            return;
        }
        System.out.println(leaks.size() + " common classes need client-only classes:");
        leaks.forEach((k, v) -> System.out.println("  " + k + "  ->  " + v));
        System.exit(1);
    }
}
