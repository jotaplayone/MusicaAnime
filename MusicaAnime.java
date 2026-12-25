import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.Arrays;
import java.util.Random;

// Pistas originales: reguetón, electrónica y acción anime
public class MusicaAnime extends JavaPlugin {
    private enum Estilo { REGUETON, ELECTRONICA, ANIME }
    private record Pista(String nombre, Estilo estilo, int semilla, int[] acordes) {}

    // Acordes (nota grave): 10=Mi menor, 6=Do, 13=Sol, 8=Re, 3=La menor, 5=Si menor
    private static final int[] A = {10, 6, 13, 8}, B = {3, 6, 13, 8}, C = {10, 8, 6, 5}, D = {6, 8, 5, 10}, E = {10, 3, 8, 13}, F = {3, 10, 6, 8};

    private final Pista[] pistas = {
        new Pista("Perreo en el Nether", Estilo.REGUETON, 11, A), new Pista("Drop del Dragón", Estilo.ELECTRONICA, 21, C),
        new Pista("Furia Ninja", Estilo.ANIME, 31, D), new Pista("Noche de Esmeraldas", Estilo.REGUETON, 12, B),
        new Pista("Neón Creeper", Estilo.ELECTRONICA, 22, A), new Pista("Último Poder", Estilo.ANIME, 32, E),
        new Pista("Flow del Aldeano", Estilo.REGUETON, 13, E), new Pista("Portal Rave", Estilo.ELECTRONICA, 23, F),
        new Pista("Corazón de Héroe", Estilo.ANIME, 33, A), new Pista("Bajo la Luna Roja", Estilo.REGUETON, 14, C),
        new Pista("Energía Redstone", Estilo.ELECTRONICA, 24, B), new Pista("Duelo de Espadas", Estilo.ANIME, 34, C),
        new Pista("Fiesta en la Base", Estilo.REGUETON, 15, D), new Pista("Velocidad Elytra", Estilo.ELECTRONICA, 25, E),
        new Pista("Despertar", Estilo.ANIME, 35, F), new Pista("Dembow Diamante", Estilo.REGUETON, 16, F),
        new Pista("Pulso del End", Estilo.ELECTRONICA, 26, D), new Pista("Victoria Final", Estilo.ANIME, 36, B)
    };

    private static final int[] ESCALA = {8, 10, 12, 13, 15, 17, 18, 20, 22, 24};
    private final int[] gancho = new int[64];
    private int actual = 0, paso = 0, vuelta = 0, espera = 0, reloj = 0;

    @Override public void onEnable() {
        componer();
        Bukkit.getScheduler().runTaskTimer(this, this::tocar, 40L, 1L);
    }

    private boolean enAcorde(int nota, int raiz) {
        int d = Math.floorMod(nota - raiz, 12);
        return d == 0 || d == 3 || d == 4 || d == 7;
    }

    // Crea un motivo corto y lo repite sobre cada acorde para que se quede en la cabeza
    private void componer() {
        Pista p = pistas[actual];
        Random r = new Random(p.semilla());
        int[][] ritmos = switch (p.estilo()) {
            case REGUETON -> new int[][]{{0, 3, 6, 8, 11, 14}, {0, 3, 4, 6, 10, 12}, {2, 3, 6, 8, 10, 11}};
            case ELECTRONICA -> new int[][]{{0, 2, 3, 6, 8, 10, 11, 14}, {0, 3, 6, 9, 12, 14}, {2, 4, 6, 10, 12, 14}};
            case ANIME -> new int[][]{{0, 2, 4, 6, 7, 8, 12}, {0, 4, 6, 8, 10, 12, 14}, {0, 1, 2, 4, 8, 10, 12}};
        };
        int[] ritmo = ritmos[r.nextInt(ritmos.length)];
        int[] forma = new int[ritmo.length];
        for (int i = 0; i < forma.length; i++) forma[i] = 2 + r.nextInt(5);
        Arrays.fill(gancho, -1);
        for (int compas = 0; compas < 4; compas++) {
            int raiz = p.acordes()[compas];
            for (int i = 0; i < ritmo.length; i++) {
                int indice = forma[i] + (compas == 3 && i >= ritmo.length / 2 ? 2 : 0);
                indice = Math.min(indice, ESCALA.length - 1);
                // En los golpes fuertes usa una nota del acorde
                if (ritmo[i] % 4 == 0)
                    while (!enAcorde(ESCALA[indice], raiz)) indice = (indice + 1) % ESCALA.length;
                gancho[compas * 16 + ritmo[i]] = ESCALA[indice];
            }
        }
    }

    private void tocar() {
        if (Bukkit.getOnlinePlayers().isEmpty()) return;
        if (++reloj % 40 == 0) Bukkit.getOnlinePlayers().forEach(p -> p.stopSound(SoundCategory.MUSIC));
        Pista pista = pistas[actual];
        if (++espera < (pista.estilo() == Estilo.REGUETON ? 3 : 2)) return;
        espera = 0;
        // 16 compases: entrada (4), coro (8) y final (4)
        int compas = paso / 16, s = paso % 16;
        boolean entrada = compas < 4, coro = compas >= 4 && compas < 12;
        int raiz = pista.acordes()[compas % 4];
        int nota = gancho[paso % 64];
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (paso == 0 && vuelta == 0) p.sendActionBar(Component.text("♫ " + pista.nombre(), NamedTextColor.LIGHT_PURPLE));
            if (nota >= 0) {
                Sound voz = pista.estilo() == Estilo.ELECTRONICA ? Sound.BLOCK_NOTE_BLOCK_BIT : Sound.BLOCK_NOTE_BLOCK_PLING;
                nota(p, voz, nota, entrada ? 0.25f : 0.5f);
                if (coro && s % 4 == 0) nota(p, Sound.BLOCK_NOTE_BLOCK_BELL, nota, 0.2f);
            }
            switch (pista.estilo()) {
                case REGUETON -> {
                    if (s % 4 == 0) nota(p, Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 6, 0.7f);
                    if (s == 3 || s == 6 || s == 11 || s == 14) nota(p, Sound.BLOCK_NOTE_BLOCK_SNARE, 10, 0.45f);
                    if (s == 0 || s == 6 || s == 8 || s == 14) nota(p, Sound.BLOCK_NOTE_BLOCK_BASS, raiz, 0.7f);
                }
                case ELECTRONICA -> {
                    if (s % 4 == 0) nota(p, Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 6, 0.7f);
                    if (s % 4 == 2) nota(p, Sound.BLOCK_NOTE_BLOCK_BASS, raiz, 0.7f);
                    if (s == 4 || s == 12) nota(p, Sound.BLOCK_NOTE_BLOCK_SNARE, 12, 0.4f);
                }
                case ANIME -> {
                    if (s % 2 == 0) nota(p, Sound.BLOCK_NOTE_BLOCK_BASS, raiz, 0.5f);
                    if (s == 0 || s == 8 || s == 10) nota(p, Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 8, 0.6f);
                    if (s == 4 || s == 12) nota(p, Sound.BLOCK_NOTE_BLOCK_SNARE, 12, 0.45f);
                }
            }
            if (!entrada && s % 2 == 0) nota(p, Sound.BLOCK_NOTE_BLOCK_HAT, 14, 0.15f);
        }
        if (++paso >= 256) {
            paso = 0;
            if (++vuelta >= 2) cambiar();
        }
    }

    private void nota(Player p, Sound s, int n, float volumen) {
        p.playSound(p, s, SoundCategory.RECORDS, volumen, (float) Math.pow(2, (n - 12) / 12.0));
    }

    private void cambiar() {
        actual = (actual + 1) % pistas.length;
        paso = 0;
        vuelta = 0;
        componer();
    }

    @Override public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (a.length > 0 && a[0].equalsIgnoreCase("siguiente") && s.isOp()) cambiar();
        s.sendMessage(Component.text("♫ Sonando: " + pistas[actual].nombre(), NamedTextColor.LIGHT_PURPLE));
        return true;
    }
}
