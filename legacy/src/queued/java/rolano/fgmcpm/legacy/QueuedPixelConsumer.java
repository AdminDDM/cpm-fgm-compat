package rolano.fgmcpm.legacy;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class QueuedPixelConsumer extends PixelConsumer {
    public QueuedPixelConsumer(VertexConsumer delegate, int width, int height) {
        super(delegate, width, height);
    }

    @Override public VertexConsumer setColor(int color) {
        delegate.setColor(color);
        return this;
    }

    @Override public VertexConsumer setLineWidth(float lineWidth) {
        delegate.setLineWidth(lineWidth);
        return this;
    }
}
