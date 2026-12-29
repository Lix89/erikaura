package face;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stamps the face onto every downloaded player skin. */
@Mixin(SkinTextureDownloader.class)
public class SkinMixin {
    @Inject(method = "processLegacySkin", at = @At("RETURN"), cancellable = true)
    private static void addFace(NativeImage in, String url, CallbackInfoReturnable<NativeImage> cir) {
        NativeImage skin = cir.getReturnValue();
        try (var stream = SkinMixin.class.getResourceAsStream("/face.png");
             NativeImage face = NativeImage.read(stream)) {
            int s = 16; // 64px skin -> 1024px, so the face stays sharp
            NativeImage out = new NativeImage(64 * s, 64 * s, true);
            for (int x = 0; x < 64 * s; x++)
                for (int y = 0; y < 64 * s; y++)
                    out.setPixel(x, y, skin.getPixel(x / s, y / s));
            for (int x = 0; x < 8 * s; x++)
                for (int y = 0; y < 8 * s; y++) {
                    out.setPixel(8 * s + x, 8 * s + y, face.getPixel(x, y));
                    out.setPixel(40 * s + x, 8 * s + y, 0); // clear the hat layer in front
                }
            skin.close();
            cir.setReturnValue(out);
        } catch (Exception e) {
            e.printStackTrace(); // keep the normal skin if anything fails
        }
    }
}
