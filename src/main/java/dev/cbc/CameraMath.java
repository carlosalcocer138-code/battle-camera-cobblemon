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

    /** Plano frontal tres cuartos: la cámara se coloca entre el rival y el aliado. */
    public static V frontPosition(V enemy, V ally, double distance, double height, double sideDegrees) {
        V toAlly = flatDir(enemy, ally);
        double a = Math.toRadians(sideDegrees);
        V dir = toAlly.mul(Math.cos(a)).add(right(toAlly).mul(Math.sin(a)));
        return enemy.add(dir.mul(distance)).add(UP.mul(height));
    }

    /** Sobre el hombro del aliado, mirando hacia el rival. */
    public static V behindPosition(V ally, V enemy, double back, double height, double shoulder) {
        V forward = flatDir(ally, enemy);
        return ally.sub(forward.mul(back)).add(right(forward).mul(shoulder)).add(UP.mul(height));
    }

    public static V orbitPosition(V pivot, float yaw, float pitch, double radius) {
        double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
        V look = new V(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
        return pivot.sub(look.mul(radius));
    }

    public static Pose lerp(Pose a, Pose b, double t) {
        double s = t * t * (3 - 2 * t);
        float dyaw = ((b.yaw() - a.yaw()) % 360 + 540) % 360 - 180; // camino corto
        return new Pose(a.pos().add(b.pos().sub(a.pos()).mul(s)),
                (float) (a.yaw() + dyaw * s),
                (float) (a.pitch() + (b.pitch() - a.pitch()) * s));
    }
}
