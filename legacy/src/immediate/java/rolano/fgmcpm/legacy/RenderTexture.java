package rolano.fgmcpm.legacy;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class RenderTexture {
    private static final MappingResolver MAPPINGS = FabricLoader.getInstance().getMappingResolver();
    private static final String COMPOSITE = "net.minecraft.class_1921$class_4687";
    private static final String STATE = "net.minecraft.class_1921$class_4688";
    private static final String SHARD = "net.minecraft.class_4668$class_5939";
    private static final Class<?> TYPE = type(COMPOSITE);
    private static final Field RENDER_STATE = field(TYPE, COMPOSITE, "field_21403", "Lnet/minecraft/class_1921$class_4688;");
    private static final Field TEXTURE_STATE = field(type(STATE), STATE, "field_21406", "Lnet/minecraft/class_4668$class_5939;");
    private static final Method TEXTURE = textureMethod();

    private RenderTexture() {}

    public static ResourceLocation of(RenderType type) {
        if (!TYPE.isInstance(type)) return null;
        try {
            var id = ((Optional<?>) TEXTURE.invoke(TEXTURE_STATE.get(RENDER_STATE.get(type)))).orElse(null);
            return id instanceof ResourceLocation location ? location : null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Class<?> type(String name) {
        try {
            return Class.forName(MAPPINGS.mapClassName("intermediary", name), false, RenderTexture.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Field field(Class<?> type, String owner, String name, String descriptor) {
        try {
            var field = type.getDeclaredField(MAPPINGS.mapFieldName("intermediary", owner, name, descriptor));
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Method textureMethod() {
        try {
            var method = type(SHARD).getDeclaredMethod(MAPPINGS.mapMethodName(
                    "intermediary", SHARD, "method_23564", "()Ljava/util/Optional;"));
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
