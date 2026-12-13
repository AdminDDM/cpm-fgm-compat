package rolano.fgmcpm.legacy;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class LegacyPixelConsumer implements VertexConsumer {
    private final VertexConsumer delegate;
    private final float scaleU;
    private final float scaleV;

    public LegacyPixelConsumer(VertexConsumer delegate, int width, int height) {
        this.delegate = delegate;
        this.scaleU = 64f / width;
        this.scaleV = 64f / height;
    }

    @Override public VertexConsumer vertex(double x, double y, double z) {
        delegate.vertex(x, y, z);
        return this;
    }

    @Override public VertexConsumer color(int r, int g, int b, int a) {
        delegate.color(r, g, b, a);
        return this;
    }

    @Override public VertexConsumer uv(float u, float v) {
        delegate.uv(u * scaleU, v * scaleV);
        return this;
    }

    @Override public VertexConsumer overlayCoords(int u, int v) {
        delegate.overlayCoords(u, v);
        return this;
    }

    @Override public VertexConsumer uv2(int u, int v) {
        delegate.uv2(u, v);
        return this;
    }

    @Override public VertexConsumer normal(float x, float y, float z) {
        delegate.normal(x, y, z);
        return this;
    }

    @Override public void endVertex() { delegate.endVertex(); }

    @Override public void defaultColor(int r, int g, int b, int a) { delegate.defaultColor(r, g, b, a); }

    @Override public void unsetDefaultColor() { delegate.unsetDefaultColor(); }

    @Override public void vertex(float x, float y, float z, float r, float g, float b, float a,
                                 float u, float v, int overlay, int light, float nx, float ny, float nz) {
        delegate.vertex(x, y, z, r, g, b, a, u * scaleU, v * scaleV, overlay, light, nx, ny, nz);
    }
}
