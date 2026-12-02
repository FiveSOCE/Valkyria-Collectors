package gg.valkyria.collectors;
import java.nio.file.*;
import java.io.IOException;
public final class ValkyriaCollectorsPlugin extends gg.mira.collectors.MiraCollectorsPlugin {
    @Override public void onEnable() {
        Path target = getDataFolder().toPath();
        Path legacy = target.resolveSibling("MiraCollectors");
        Path marker = target.resolve(".legacy-migration-complete");
        try {
            if (!Files.exists(marker) && Files.isDirectory(legacy)) {
                Path oldData = legacy.resolve("collectors.yml");
                Path newData = target.resolve("collectors.yml");
                if (Files.exists(oldData) && Files.exists(newData) && Files.mismatch(oldData, newData) != -1L) throw new IOException("Conflicting collector databases; reconcile before startup");
                try (var paths = Files.walk(legacy)) {
                    for (Path source : paths.toList()) {
                        Path destination = target.resolve(legacy.relativize(source));
                        if (Files.isSymbolicLink(source)) throw new IOException("Unexpected symbolic link in legacy data");
                        if (Files.isDirectory(source)) Files.createDirectories(destination);
                        else if (Files.isRegularFile(source) && !Files.exists(destination)) {
                            Files.createDirectories(destination.getParent());
                            Files.copy(source, destination);
                        }
                    }
                }
                Files.createDirectories(target);
                Files.writeString(marker, "Legacy migration complete\n", StandardOpenOption.CREATE_NEW);
            }
            Path data = target.resolve("collectors.yml");
            if (Files.exists(data)) {
                var yaml = new org.bukkit.configuration.file.YamlConfiguration();
                yaml.load(data.toFile());
            }
        } catch (IOException | org.bukkit.configuration.InvalidConfigurationException ex) {
            getLogger().severe("Legacy collector migration failed: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        super.onEnable();
    }
}
