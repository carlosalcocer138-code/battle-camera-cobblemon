package dev.cbc;

/** Vectores de cámara. Convención de Minecraft: yaw 0 = +Z, yaw 90 = -X, pitch positivo = abajo. */
public final class CameraMath {
    private CameraMath() {}

    public record V(double x, double y, double z) {
        public V add(V o) { return new V(x + o.x, y + o.y, z + o.z); }
        public V sub(V o) { return new V(x - o.x, y - o.y, z - o.z); }
        public V mul(double s) { return new V(x * s, y * s, z * s); }
        public double length() { return Math.sqrt(x * x + y * y + z * z); }
    }

    public record Pose(V pos, float yaw, float pitch) {}

    private static final V UP = new V(0, 1, 0);

    /** Dirección horizontal unitaria de a hacia b (+Z si están encimados). */
    public static V flatDir(V a, V b) {
        V d = new V(b.x() - a.x(), 0, b.z() - a.z());
        return d.length() < 1e-4 ? new V(0, 0, 1) : d.mul(1 / d.length());
    }

    /** Derecha de quien mira hacia forward. */
    public static V right(V forward) {
        return new V(-forward.z(), 0, forward.x());
    }

    public static Pose lookAt(V from, V target) {
        V d = target.sub(from);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x(), d.z()));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y(), Math.hypot(d.x(), d.z())));
        return new Pose(from, yaw, pitch);
    }

    /** Plano frontal tres cuartos de subject, desde el lado de opponent y sin rebasarlo. */
    public static V frontPosition(V subject, V opponent, double distance, double height, double sideDegrees) {
        V toOpponent = flatDir(subject, opponent);
        double separation = Math.hypot(opponent.x() - subject.x(), opponent.z() - subject.z());
        double d = separation > 2 ? Math.min(distance, separation * 0.7) : distance;
        double a = Math.toRadians(sideDegrees);
        V dir = toOpponent.mul(Math.cos(a)).add(right(toOpponent).mul(Math.sin(a)));
        return subject.add(dir.mul(d)).add(UP.mul(height));
    }

    /** Vista amplia trasera: cuanto más separados estén, más se aleja y sube. */
    public static V pullbackPosition(V ally, V enemy, double back, double height, double shoulder) {
        V forward = flatDir(ally, enemy);
        double separation = Math.hypot(enemy.x() - ally.x(), enemy.z() - ally.z());
        return ally.sub(forward.mul(back + separation * 0.35))
                .add(right(forward).mul(shoulder))
                .add(UP.mul(height + separation * 0.2));
    }
}
