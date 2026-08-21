package cn.potatolight.rlnetworkfix;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(RLNetworkFix.MOD_ID)
public final class RLNetworkFix {
    public static final String MOD_ID = "rlnetworkfix";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RLNetworkFix() {
        LOGGER.info("RL Network Fix 已加载：启用安全的失效连接清理逻辑");
    }
}
