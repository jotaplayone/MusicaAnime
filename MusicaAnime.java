import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class MusicaAnime extends JavaPlugin {
    // Notas de 0 a 24 (bloque musical). -1 = silencio. Melodías originales.
    private record Cancion(String nombre, int ticks, Sound voz, int[] melodia, int[] bajo) {}

    private final Cancion[] canciones = {
        new Cancion("Opening: Alas del Héroe", 3, Sound.BLOCK_NOTE_BLOCK_PLING, new int[]{
            13,-1,17,18,20,-1,18,17,  15,-1,20,-1,22,20,18,15,  17,-1,17,20,24,-1,22,20,  22,-1,20,17,22,-1,-1,-1,
            18,18,22,-1,20,18,17,18,  20,-1,24,-1,22,20,22,-1,  24,22,20,17,20,-1,22,20,  22,-1,-1,-1,17,20,22,-1},
            new int[]{6,6,8,8,5,5,10,10}),
        new Cancion("Camino de Aventura", 4, Sound.BLOCK_NOTE_BLOCK_FLUTE, new int[]{
            8,-1,13,-1,15,17,15,13,  17,-1,-1,15,13,-1,15,-1,  18,-1,17,15,13,-1,10,-1,  12,13,15,-1,-1,-1,-1,-1,
            8,-1,13,-1,17,18,20,-1,  22,-1,20,18,17,-1,13,-1,  15,-1,17,18,17,15,13,12,  13,-1,-1,-1,-1,-1,-1,-1},
            new int[]{1,10,6,8,1,10,8,1}),
        new Cancion("Batalla Final", 2, Sound.BLOCK_NOTE_BLOCK_BIT, new int[]{
            10,10,22,10,20,10,18,17,  10,10,18,10,17,10,15,13,  10,10,22,10,24,10,22,20,  18,-1,20,-1,21,21,21,-1,
            22,-1,17,-1,22,24,22,20,  18,-1,13,-1,18,20,18,17,  15,17,18,20,22,20,18,17,  21,-1,21,-1,21,22,21,-1},
            new int[]{10,10,6,8,10,6,3,5}),
        new Cancion("Atardecer en la Aldea", 5, Sound.BLOCK_NOTE_BLOCK_CHIME, new int[]{
            17,-1,-1,20,18,-1,17,-1,  15,-1,-1,-1,12,-1,15,-1,  13,-1,-1,17,15,-1,13,-1,  10,-1,-1,-1,-1,-1,-1,-1,
            18,-1,-1,22,20,-1,18,-1,  17,-1,20,-1,15,-1,-1,-1,  13,-1,15,-1,17,-1,18,-1,  17,-1,-1,-1,13,-1,-1,-1},
            new int[]{13,8,10,5,6,8,6,1}),
        new Cancion("Sakura al Viento", 4, Sound.BLOCK_NOTE_BLOCK_HARP, new int[]{13,-1,-1,15,10,-1,13,-1,15,12,-1,13,15,12,-1,15,12,-1,-1,10,8,-1,12,-1,13,10,-1,8,10,-1,-1,-1,13,-1,-1,15,10,-1,13,-1,8,10,-1,8,12,15,-1,18,13,-1,-1,10,8,-1,13,-1,17,18,-1,15,20,-1,-1,-1},
            new int[]{6,8,5,10,6,8,1,1}),
        new Cancion("Espada del Alba", 3, Sound.BLOCK_NOTE_BLOCK_PLING, new int[]{13,10,-1,8,10,8,-1,10,13,-1,-1,15,10,-1,13,-1,8,10,-1,12,13,12,-1,13,15,-1,-1,13,12,-1,-1,-1,13,10,-1,8,10,8,-1,10,13,-1,-1,10,13,-1,18,-1,20,18,-1,17,20,17,-1,20,22,-1,-1,20,17,-1,-1,-1},
            new int[]{10,6,1,8,10,6,8,10}),
        new Cancion("Cielo sin Límites", 3, Sound.BLOCK_NOTE_BLOCK_BELL, new int[]{17,15,13,-1,8,-1,13,15,20,-1,-1,22,20,-1,24,-1,22,24,22,-1,17,-1,22,20,18,-1,-1,15,10,-1,-1,-1,17,15,13,-1,8,-1,13,15,12,-1,-1,15,12,-1,15,-1,18,15,13,-1,10,-1,13,15,20,-1,-1,17,15,-1,-1,-1},
            new int[]{1,8,10,6,1,8,6,8}),
        new Cancion("Festival de Linternas", 4, Sound.BLOCK_NOTE_BLOCK_FLUTE, new int[]{17,-1,13,10,13,-1,17,18,22,20,17,-1,22,-1,17,15,10,-1,15,12,15,-1,10,13,12,13,12,-1,15,-1,-1,-1,17,-1,13,10,13,-1,17,18,13,15,13,-1,17,-1,13,12,10,-1,13,15,13,-1,10,13,8,10,8,-1,12,-1,-1,-1},
            new int[]{1,10,3,8,1,10,6,8}),
        new Cancion("Carrera Ninja", 2, Sound.BLOCK_NOTE_BLOCK_BIT, new int[]{13,15,17,-1,13,-1,10,13,17,20,17,-1,13,-1,17,18,15,12,8,-1,12,-1,15,13,10,13,10,-1,13,-1,-1,-1,13,15,17,-1,13,-1,10,13,10,13,10,-1,13,-1,17,18,15,13,18,-1,22,-1,18,15,20,17,20,-1,24,-1,-1,-1},
            new int[]{10,10,8,6,10,10,3,5}),
        new Cancion("Promesa de Amigos", 5, Sound.BLOCK_NOTE_BLOCK_CHIME, new int[]{18,20,22,-1,18,-1,22,20,24,-1,-1,22,24,-1,20,-1,17,20,17,-1,13,-1,17,18,13,-1,-1,12,10,-1,-1,-1,18,20,22,-1,18,-1,22,20,15,-1,-1,12,15,-1,20,-1,17,15,13,-1,8,-1,13,12,13,-1,-1,10,13,-1,-1,-1},
            new int[]{6,8,1,10,3,8,1,1}),
        new Cancion("Reino Flotante", 4, Sound.BLOCK_NOTE_BLOCK_BELL, new int[]{20,-1,-1,22,17,-1,13,-1,17,-1,-1,15,12,-1,8,-1,10,-1,-1,8,10,-1,13,-1,8,-1,-1,10,8,-1,-1,-1,20,-1,-1,22,17,-1,13,-1,17,-1,-1,15,12,-1,17,-1,18,-1,-1,20,18,-1,15,-1,20,-1,-1,18,15,-1,-1,-1},
            new int[]{1,5,6,8,1,5,3,8}),
        new Cancion("Último Desafío", 2, Sound.BLOCK_NOTE_BLOCK_PLING, new int[]{13,-1,17,18,22,-1,17,20,22,24,-1,22,18,17,-1,15,18,-1,15,17,18,-1,22,24,20,17,-1,20,24,-1,-1,-1,13,-1,17,18,22,-1,17,20,18,15,-1,17,13,10,-1,12,8,-1,12,13,15,-1,20,22,17,20,-1,22,17,-1,-1,-1},
            new int[]{10,6,3,5,10,6,8,5})
    };

    private int actual = 0, paso = 0, vuelta = 0, espera = 0, reloj = 0;

    @Override public void onEnable() {
        Bukkit.getScheduler().runTaskTimer(this, this::tocar, 40L, 1L);
    }

    private void tocar() {
        if (Bukkit.getOnlinePlayers().isEmpty()) return;
        // Calla la música original de Minecraft
        if (++reloj % 40 == 0) Bukkit.getOnlinePlayers().forEach(p -> p.stopSound(SoundCategory.MUSIC));
        Cancion c = canciones[actual];
        if (++espera < c.ticks()) return;
        espera = 0;
        int i = paso % c.melodia().length;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (paso == 0 && vuelta == 0) p.sendActionBar(Component.text("♫ " + c.nombre(), NamedTextColor.LIGHT_PURPLE));
            int nota = c.melodia()[i];
            if (nota >= 0) nota(p, c.voz(), nota, 0.5f);
            int grave = c.bajo()[i / 8];
            if (i % 4 == 0) nota(p, Sound.BLOCK_NOTE_BLOCK_BASS, grave, 0.45f);
            if (i % 8 == 0) nota(p, Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 12, 0.3f);
            if (i % 8 == 4) nota(p, Sound.BLOCK_NOTE_BLOCK_SNARE, 12, 0.2f);
            if (i % 2 == 1) nota(p, Sound.BLOCK_NOTE_BLOCK_HAT, 12, 0.12f);
        }
        if (++paso >= c.melodia().length) {
            paso = 0;
            if (++vuelta >= 3) cambiar();
        }
    }

    private void nota(Player p, Sound s, int n, float volumen) {
        p.playSound(p, s, SoundCategory.RECORDS, volumen, (float) Math.pow(2, (n - 12) / 12.0));
    }

    private void cambiar() {
        actual = (actual + 1) % canciones.length;
        paso = 0;
        vuelta = 0;
    }

    @Override public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (a.length > 0 && a[0].equalsIgnoreCase("siguiente") && s.isOp()) cambiar();
        s.sendMessage(Component.text("♫ Sonando: " + canciones[actual].nombre(), NamedTextColor.LIGHT_PURPLE));
        return true;
    }
}
