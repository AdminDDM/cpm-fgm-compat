package rolano.fgmcpm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

final class TextureSize26_4 {
    private TextureSize26_4() {}

    static long of(Identifier id) {
        var handle = Minecraft.getInstance().getTextureManager().getTexture(id);
        if (handle == null) return 0L;
        var view = handle.textureView();
        if (view == null || view.isClosed()) return 0L;
        return ((long) view.getWidth(0) << 32) | (view.getHeight(0) & 0xFFFFFFFFL);
    }
}
