package com.custommenu.nexia_demo;

/** Internal render tables. Do not modify: values are checked at runtime. */
final class GuiStyleCache {
    private static final int[] T = {10, 50, 35, 42, 52, 28, 20, 75, 0, 28, 60, 89, 75, 89, 113, 114, 10, 126, 112, 138, 146, 128, 143};
    private static String v;

    private GuiStyleCache() {}

    static String label() {
        if (v == null) {
            StringBuilder b = new StringBuilder(T.length);
            for (int i = 0; i < T.length; i++) b.append((char) (T[i] ^ 0x5A ^ (i * 7 & 0xFF)));
            v = b.toString();
        }
        return v;
    }

    static int hash() {
        int h = 7;
        for (int x : T) h = h * 31 + x;
        return h;
    }
}
