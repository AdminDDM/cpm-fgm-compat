package qa.fgmcpm.mixin;
import qa.fgmcpm.RenderQa;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.CameraType;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.resources.Identifier;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.model.Model;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wildfire.client.render.*;
import com.wildfire.common.entities.players.PlayerConfigHolder;
import com.wildfire.api.Gender;
import rolano.fgmcpm.client.TextureSize;
import rolano.fgmcpm.client.PixelBreast;
import java.lang.reflect.*;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class ClientQaMixin {
    @Unique private int qa$phase=0;
    @Unique private int qa$ticks=0;
    @Inject(method="tick",at=@At("TAIL"))
    private void qa$tick(CallbackInfo ci) {
        Minecraft mc=(Minecraft)(Object)this;
        try {
            if (qa$phase==0 && mc.gui.overlay()==null && mc.gui.screen() instanceof TitleScreen) {
                qa$phase=1;
                mc.options.pauseOnLostFocus=false;
                mc.createWorldOpenFlows().createFreshLevel("FGMCompatQA",new LevelSettings("FGM Compat QA",GameType.CREATIVE,LevelSettings.DifficultySettings.DEFAULT,true,WorldDataConfiguration.DEFAULT),new WorldOptions(735921L,false,false),WorldPresets::createTestWorldDimensions,mc.gui.screen());
            } else if(qa$phase==1 && mc.player!=null && mc.level!=null && ++qa$ticks>20) {
                qa$phase=2;
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                RenderQa.run(mc);
                System.out.println("FGMCPM-QA: WORLD_RENDER_TEST_PASS");
            } else if(qa$phase==2 && ++qa$ticks>120) {
                System.out.println("FGMCPM-QA: WORLD_TICKS_PASS");
                qa$phase=3;
                mc.stop();
            }
        } catch(Throwable t) {
            System.err.println("FGMCPM-QA: FAILURE");
            t.printStackTrace();
            qa$phase=3;
            mc.stop();
        }
    }
}
