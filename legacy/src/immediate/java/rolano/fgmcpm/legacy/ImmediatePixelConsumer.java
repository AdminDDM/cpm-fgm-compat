package rolano.fgmcpm.legacy;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class ImmediatePixelConsumer extends PixelConsumer {
    public ImmediatePixelConsumer(VertexConsumer delegate, int width, int height) {
        super(delegate, width, height);
    }
}
