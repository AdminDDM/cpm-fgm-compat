package rolano.fgmcpm.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class TextureSize {
    private static final boolean MODERN = FabricLoader.getInstance().getModContainer("minecraft")
            .orElseThrow().getMetadata().getVersion().getFriendlyString().equals("26.4");

    private TextureSize() {}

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
