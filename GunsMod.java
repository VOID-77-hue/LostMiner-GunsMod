package guns;

import java.lang.reflect.*;
import java.util.Map;

/** 1-bosqich: B tugmasi bosilganda qurol o'q otadi. */
public class GunsMod {
    private static final String P = "com.fsilva.marcelo.lostminer.";
    private static final long PAUSE_MS = 400;   // o'qlar orasidagi vaqt
    private static final int FLIP = 1;          // o'q teskari uchsa: -1

    private boolean wasPressed, broken;
    private long lastShot;

    public void onPlayerTick(Object player, float dt) {
        if (broken) return;
        try {
            Object r = Class.forName(P + "utils.ClassContainer").getField("renderer").get(null);
            if (r == null) return;
            boolean b = (Boolean) get(r, "bot1");
            boolean click = b && !wasPressed;
            wasPressed = b;
            if (!click || System.currentTimeMillis() - lastShot < PAUSE_MS) return;

            Object gui = get(r, "gui1");
            int id = (Integer) call(gui, "getIdSelected", new Class<?>[0]);
            if (!isGun(id)) return;

            float cx = ((Number) get(r, "fbW")).floatValue() / 2;
            float cy = ((Number) get(r, "fbH")).floatValue() / 2;
            int dir = ((Number) get(player, "qualdirecao")).intValue() > 0 ? 1 : -1;
            float touchX = cx - dir * FLIP * cx / 2;   // kamonni orqaga tortishga o'xshaydi

            Class<?>[] two = {int.class, boolean.class};
            call(player, "preQuerAtirarAlgo", two, id, false);
            if (!(Boolean) get(player, "queratiraralgo")) return;
            call(player, "querAtirarAlgo",
                    new Class<?>[]{int.class, boolean.class, float.class, float.class, float.class, float.class},
                    id, false, cx, cy, touchX, cy);
            call(player, "atiraAlgo", two, id, false);
            lastShot = System.currentTimeMillis();
        } catch (Throwable e) {
            broken = true;
            report("Guns xato: " + (e.getCause() != null ? e.getCause() : e));
        }
    }

    private static boolean isGun(int id) throws Exception {
        Field f = Class.forName(P + "mods.ModLoader").getDeclaredField("items");
        f.setAccessible(true);
        Object thing = ((Map<?, ?>) f.get(null)).get(id);
        if (thing == null || !"guns".equals(get(thing, "mod"))) return false;
        String key = (String) get(thing, "key");
        return key.equals("pistol") || key.equals("rifle") || key.equals("shotgun");
    }

    private static Object get(Object o, String name) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object call(Object o, String name, Class<?>[] types, Object... args) throws Exception {
        Method m = o.getClass().getDeclaredMethod(name, types);
        m.setAccessible(true);
        return m.invoke(o, args);
    }

    private static void report(String msg) {
        try {
            Object r = Class.forName(P + "utils.ClassContainer").getField("renderer").get(null);
            call(r, "showToast", new Class<?>[]{String.class}, msg);
        } catch (Throwable ignored) { }
    }
}
