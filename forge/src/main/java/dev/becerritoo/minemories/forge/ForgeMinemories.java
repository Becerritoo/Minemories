package dev.becerritoo.minemories.forge;

import dev.becerritoo.minemories.client.MinemoriesClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Forge 模组入口；只在物理客户端启动摄影逻辑。 */
@Mod(MinemoriesClient.MOD_ID)
public final class ForgeMinemories {
    public ForgeMinemories(FMLJavaModLoadingContext context) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeClient.initialize();
        }
    }
}
