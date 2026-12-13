package rolano.fgmcpm.legacy;

import com.mojang.blaze3d.vertex.VertexConsumer;

public abstract class PixelConsumer implements VertexConsumer {
    protected final VertexConsumer delegate;
    private final float scaleU;
    private final float scaleV;

    public PixelConsumer(VertexConsumer delegate, int width, int height) {
        this.delegate = delegate;
        this.scaleU = 64f / width;
        this.scaleV = 64f / height;
    }

    @Override public VertexConsumer addVertex(float x, float y, float z) {
        delegate.addVertex(x, y, z);
        return this;
    }

    @Override public VertexConsumer setColor(int r, int g, int b, int a) {
        delegate.setColor(r, g, b, a);
        return this;
    }

    @Override public VertexConsumer setUv(float u, float v) {
        delegate.setUv(u * scaleU, v * scaleV);
        return this;
    }

    @Override public VertexConsumer setUv1(int u, int v) {
        delegate.setUv1(u, v);
        return this;
    }

    @Override public VertexConsumer setUv2(int u, int v) {
        delegate.setUv2(u, v);
        return this;
    }

    @Override public VertexConsumer setNormal(float x, float y, float z) {
        delegate.setNormal(x, y, z);
        return this;
    }

    @Override public void addVertex(float x, float y, float z, int color, float u, float v,
                                    int overlay, int light, float nx, float ny, float nz) {
        delegate.addVertex(x, y, z, color, u * scaleU, v * scaleV, overlay, light, nx, ny, nz);
    }
}
