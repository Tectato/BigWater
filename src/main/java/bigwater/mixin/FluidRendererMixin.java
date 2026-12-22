package bigwater.mixin;

/*import bigwater.BigWater;
import bigwater.access.FluidRendererAccess;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.Iterator;

@Mixin(LiquidBlockRenderer.class)
public class FluidRendererMixin implements FluidRendererAccess {
    @Final
    @Shadow
    public FluidStateModelSet fluidModels;

    @Unique
    BlockPos pos;

    @Unique
    FluidModel bigwater$sprites;

    @Unique
    FluidState bigwater$state;

    @Unique
    Vec3 flow;

    @Unique
    Direction direction;

    @Override
    public void bigwater$setPos(BlockPos pos){this.pos = pos;}

    @Override
    public BlockPos bigwater$getPos() {return pos;}

    @Override
    public void bigwater$setSprites(FluidModel sprites){this.bigwater$sprites = sprites;}

    @Override
    public FluidModel bigwater$getSprites(){return this.bigwater$sprites;}

    @Override
    public void bigwater$setFluidState(FluidState state){this.bigwater$state = state;}

    @Override
    public FluidState getFluidState(){return state;}

    @Override
    public void setFlow(Vec3 flow){this.flow = flow;}

    @Override
    public Vec3 getFlow(){return flow;}

    @Override
    public void setDirection(Direction dir){direction = dir;}

    @Override
    public Direction getDirection(){return direction;}


    @Inject(
            at = @At(
                    value = "HEAD"
            ),
            method = "Lnet/minecraft/client/renderer/block/LiquidBlockRenderer;tesselate(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V"
    )
    public void tesselateHeadInject(net.minecraft.world.level.BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState, CallbackInfo ci){
        bigwater$setSprites(fluidModels.get(fluidState));
        bigwater$setPos(pos);
        bigwater$setFluidState(fluidState);
        bigwater$setFlow(fluidState.getFlow(level, pos));
    }

    @Inject(
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/block/FluidRenderer;isFaceOccludedByNeighbor(Lnet/minecraft/core/Direction;FLnet/minecraft/world/level/block/state/BlockState;)Z",
                    ordinal = 2
            ),
            method = "Lnet/minecraft/client/renderer/block/LiquidBlockRenderer;tesselate(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V",
            locals = LocalCapture.CAPTURE_FAILSOFT
    )
    public void isFaceOccludedInject(net.minecraft.world.level.BlockAndTintGetter blockAndTintGetter, BlockPos pos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState, CallbackInfo ci,
                                        BlockState blockStateDown,
                                        FluidState fluidStateDown,
                                        BlockState blockStateUp,
                                        FluidState fluidStateUp,
                                        BlockState blockStateNorth,
                                        FluidState fluidStateNorth,
                                        BlockState blockStateSouth,
                                        FluidState fluidStateSouth,
                                        BlockState blockStateWest,
                                        FluidState fluidStateWest,
                                        BlockState blockStateEast,
                                        FluidState fluidStateEast,
                                        boolean renderUp,
                                        boolean renderDown,
                                        boolean renderNorth,
                                        boolean renderSouth,
                                        boolean renderWest,
                                        boolean renderEast,
                                        FluidModel model,
                                        VertexConsumer builder,
                                        int tintColor,
                                        CardinalLighting cardinalLighting,
                                        Fluid type,
                                        float heightNorthEast,
                                        float heightNorthWest,
                                        float heightSouthEast,
                                        float heightSouthWest,
                                        float heightSelf,
                                        float x,
                                        float y,
                                        float z,
                                        float offs,
                                        float bottomOffs,
                                        int sideLightCoords,
                                        Iterator var40,
                                        Direction faceDir
                                     ){
        setDirection(faceDir);
    }

    @ModifyExpressionValue(
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/resources/model/sprite/Material$Baked;sprite()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"
            ),
            method = "Lnet/minecraft/client/renderer/block/LiquidBlockRenderer;tesselate(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V"
    )
    public TextureAtlasSprite spriteReturnInject(TextureAtlasSprite original){
        TextureAtlasSprite sprite = BigWater.getTexture(original.contents().name().toString());
        if(sprite == null) return original;
        return sprite;
    }
}*/
