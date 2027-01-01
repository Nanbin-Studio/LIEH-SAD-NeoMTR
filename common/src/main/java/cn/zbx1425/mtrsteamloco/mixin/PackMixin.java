package cn.zbx1425.mtrsteamloco.mixin;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.InputStream;
#if MC_VERSION >= "260200"
import java.util.stream.Stream;
#endif

@Mixin(Pack.class)
public abstract class PackMixin {
#if MC_VERSION < "260200"
    @Shadow @Final private Pack.ResourcesSupplier resources;
    @Shadow @Final private PackLocationInfo location;
#else
    /**
     * MC 26.3 replaced the single primary resource handle with a stream of them.
     */
    @Shadow
    public abstract Stream<PackResources> open();
#endif
    @Unique private Boolean isMTRPack = null;

    @Inject(method = "getCompatibility", at = @At("HEAD"), cancellable = true)
    private void getCompatibility(CallbackInfoReturnable<PackCompatibility> cir) {
        if (isMTRPack == null) {
#if MC_VERSION >= "260200"
            try (Stream<PackResources> packResources = open()) {
                isMTRPack = packResources.anyMatch(PackMixin::hasMtrResources);
            } catch (Exception ignored) {
                isMTRPack = false;
            }
#else
            try (PackResources packResources = resources.openPrimary(location)) {
                isMTRPack = hasMtrResources(packResources);
            } catch (Exception ignored) {
                isMTRPack = false;
            }
#endif
        }
        if (isMTRPack) cir.setReturnValue(PackCompatibility.COMPATIBLE);
    }

    @Unique
    private static boolean hasMtrResources(PackResources packResources) {
        try {
            final IoSupplier<InputStream> ioSupplier = packResources.getResource(PackType.CLIENT_RESOURCES,
                    Identifier.fromNamespaceAndPath("mtr", "mtr_custom_resources.json"));
            return ioSupplier != null;
        } catch (Exception ignored) {
            return false;
        }
    }
}
