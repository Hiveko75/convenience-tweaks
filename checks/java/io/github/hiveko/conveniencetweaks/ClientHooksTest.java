package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.Map;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.CreativeSearchKeepMixin;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.StripLogsMixin;
import io.github.hiveko.conveniencetweaks.mixin.locatormarkers.BossOverlayAccessor;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientHooksTest extends ClientFixture {
    @Test
    void creativeSearchIsNotOverwrittenByTransientTabChanges() throws Exception {
        var type = CreativeSearchKeepMixin.class;
        var screen = mock(type,CALLS_REAL_METHODS);
        var tab = mock(CreativeModeTab.class);
        var box = mock(EditBox.class);
        field(type,"searchBox").set(screen,box);
        when(box.getValue()).thenReturn("stone");
        when(tab.getType()).thenReturn(CreativeModeTab.Type.SEARCH);
        set(type,"selectedTab",tab);
        Tweaks.setCreativeSearch("");
        try {
            invoke(type,screen,"convenienceTweaks$selectStart",tab,null);
            invoke(type,screen,"convenienceTweaks$save",(Object)null);
            assertEquals("",Tweaks.creativeSearch());
            invoke(type,screen,"convenienceTweaks$restore",tab,null);
            invoke(type,screen,"convenienceTweaks$save",(Object)null);
            assertEquals("stone",Tweaks.creativeSearch());
            invoke(type,screen,"convenienceTweaks$restore",tab,null);
            verify(box,never()).setValue(anyString());
            when(tab.getType()).thenReturn(CreativeModeTab.Type.CATEGORY);
            when(box.getValue()).thenReturn("dirt");
            invoke(type,screen,"convenienceTweaks$restore",tab,null);
            invoke(type,screen,"convenienceTweaks$save",(Object)null);
            assertEquals("stone",Tweaks.creativeSearch());
        } finally {
            set(type,"selectedTab",null);
            Tweaks.setCreativeSearch("");
        }
    }

    @Test
    void nameTagRequiresTheLocalThirdPersonCameraAndVisibleHud() throws Exception {
        Gui gui = mock(Gui.class);
        Hud hud = mock(Hud.class,RETURNS_DEEP_STUBS);
        field(Minecraft.class,"gui").set(mc,gui);
        field(Gui.class,"hud").set(gui,hud);
        field(Minecraft.class,"options").set(mc,mock(Options.class));
        Tweaks.set(Tweaks.OWN_NAME_TAG_SHOWN,true);
        when(mc.getCameraEntity()).thenReturn(null,player);
        assertFalse(NameTags.show(player,false));
        when(mc.options.getCameraType()).thenReturn(CameraType.FIRST_PERSON,CameraType.THIRD_PERSON_BACK);
        assertFalse(NameTags.show(player,false));
        when(hud.isHidden()).thenReturn(true,false);
        assertFalse(NameTags.show(player,false));
        assertTrue(NameTags.show(player,false));
        var overlay = mock(BossHealthOverlay.class,withSettings().extraInterfaces(BossOverlayAccessor.class));
        when(hud.getBossOverlay()).thenReturn(overlay);
        doReturn(Map.of()).when((BossOverlayAccessor)overlay).convenienceTweaks$events();
        assertTrue(GameCompat.bossEvents(mc).isEmpty());
        assertNull(GameCompat.waypointStyle(null));
        Screen screen = mock(Screen.class);
        when(gui.screen()).thenReturn(screen);
        assertSame(screen,ScreenCompat.open());
        ScreenCompat.show(screen);
        verify(gui).setScreen(screen);
        OptionsList options = mock(OptionsList.class);
        Component title = Component.literal("group");
        ScreenCompat.addHeader(options,title,null);
        verify(options).addHeader(title);
    }

    @Test
    @SuppressWarnings("unchecked")
    void stripGuardChecksTheActualTransformationBeforeBlocking() throws Exception {
        var stack = stack(1);
        Level level = mock(Level.class);
        when(player.level()).thenReturn(level);
        when(player.getItemInHand(InteractionHand.MAIN_HAND)).thenReturn(stack);
        Holder.Reference<BlockTransformer> axe = mock(Holder.Reference.class);
        when(stack.get(DataComponents.BLOCK_TRANSFORMER)).thenReturn(axe);
        assertFalse(AxeStrip.wouldStrip(stack,level,BlockPos.ZERO));
        when(axe.is(BlockTransformers.AXE)).thenReturn(true);
        var transformer = mock(BlockTransformer.class);
        when(axe.value()).thenReturn(transformer);
        assertFalse(AxeStrip.wouldStrip(stack,level,BlockPos.ZERO));
        var transform = mock(BlockTransformer.BlockTransformData.class);
        when(transformer.transforms()).thenReturn(List.of(transform));
        var provider = mock(BlockStateProvider.class);
        when(transform.blockStateProvider()).thenReturn(Holder.direct(provider));
        when(provider.getOptionalState(eq(level),any(),eq(BlockPos.ZERO)))
                .thenReturn(null,Blocks.STRIPPED_OAK_LOG.defaultBlockState());
        var type = StripLogsMixin.class;
        var hook = mock(type,CALLS_REAL_METHODS);
        var hit = new BlockHitResult(Vec3.ZERO,Direction.UP,BlockPos.ZERO,false);
        when(player.isShiftKeyDown()).thenReturn(true,false);
        var result = new CallbackInfoReturnable<InteractionResult>("use",true);
        for (int i = 0; i < 3; i++) {
            invoke(type,hook,"convenienceTweaks$onlyWithShift",player,InteractionHand.MAIN_HAND,hit,result);
            assertEquals(i == 2,result.isCancelled());
        }
        assertSame(InteractionResult.FAIL,result.getReturnValue());
    }
}
