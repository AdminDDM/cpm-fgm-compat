package rolano.fgmcpm.client;

import com.mojang.blaze3d.vertex.VertexConsumer;

public interface PixelBreast {
    void fgmcpm$dimensions(int width, int height);

    static VertexConsumer remap(VertexConsumer consumer, int width, int height) {
        return new PixelConsumer(consumer, 64f / width, 64f / height);
    }

    record PixelConsumer(VertexConsumer out, float scaleU, float scaleV) implements VertexConsumer {
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            out.addVertex(x, y, z, color, u * scaleU, v * scaleV, overlay, light, nx, ny, nz);
        }

        public VertexConsumer addVertex(float x, float y, float z) {
            out.addVertex(x, y, z);
            return this;
        }

        public VertexConsumer setColor(int r, int g, int b, int a) {
            out.setColor(r, g, b, a);
            return this;
        }

        public VertexConsumer setColor(int color) {
            out.setColor(color);
            return this;
        }

        public VertexConsumer setUv(float u, float v) {
            out.setUv(u * scaleU, v * scaleV);
            return this;
        }

        public VertexConsumer setUv1(int u, int v) {
            out.setUv1(u, v);
            return this;
        }

        public VertexConsumer setUv2(int u, int v) {
            out.setUv2(u, v);
            return this;
        }

        public VertexConsumer setNormal(float x, float y, float z) {
            out.setNormal(x, y, z);
            return this;
        }

        public VertexConsumer setLineWidth(float width) {
            out.setLineWidth(width);
            return this;
        }
    }
}
