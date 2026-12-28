package rolano.fgmcpm.client;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class TextureSize {
    private static final boolean MODERN = isModernVersion(SharedConstants.getCurrentVersion().name());

    private TextureSize() {}

    // 26.4 introduced texture handles instead of direct AbstractTexture access;
    // its maintenance releases retain the same texture API.
    private static boolean isModernVersion(String version) {
        return version.equals("26.4") || version.equals("26.4.1");
    }

    public static long of(Identifier id) {
        if (MODERN) return TextureSize26_4.of(id);
        var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
        if (!(texture instanceof DynamicTexture dynamic)) return 0L;
        var pixels = dynamic.getPixels();
        return pixels == null ? 0L : pack(pixels.getWidth(), pixels.getHeight());
    }

    static long pack(int width, int height) {
        return ((long) width << 32) | (height & 0xFFFFFFFFL);
    }
}
