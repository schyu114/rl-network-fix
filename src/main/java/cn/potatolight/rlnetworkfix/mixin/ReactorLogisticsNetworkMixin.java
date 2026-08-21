package cn.potatolight.rlnetworkfix.mixin;

import java.util.Iterator;
import java.util.Set;

import cn.potatolight.rlnetworkfix.RLNetworkFix;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import nuclearscience.common.network.ReactorLogisticsNetwork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Nuclear Science 0.8.10 removes entries from acceptorSet inside an enhanced
 * for-loop. HashSet's iterator detects that structural modification and throws
 * ConcurrentModificationException, aborting the Voltaic network tick.
 */
@Mixin(value = ReactorLogisticsNetwork.class, remap = false)
public abstract class ReactorLogisticsNetworkMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
    private void potatolight$cleanInvalidAcceptorsSafely(CallbackInfo callback) {
        ReactorLogisticsNetwork network = (ReactorLogisticsNetwork) (Object) this;
        Iterator<BlockEntity> iterator = network.acceptorSet.iterator();
        int removed = 0;
        while (iterator.hasNext()) {
            BlockEntity tile = iterator.next();
            if (tile == null || tile.isRemoved()) {
                iterator.remove();
                network.acceptorInputMap.remove(tile);
                removed++;
            }
        }

        // Nuclear Science caches each receiver by concrete RL role (controller,
        // interface and modules). Clearing only acceptorSet leaves those role
        // caches stale, which makes a replacement controller fail canConnect().
        if (removed > 0) {
            network.resetReceiverStatistics();
            for (BlockEntity receiver : network.acceptorSet) {
                Set<Direction> directions = network.acceptorInputMap.get(receiver);
                if (directions == null) {
                    continue;
                }
                for (Direction direction : directions) {
                    network.updateRecieverStatistics(receiver, direction);
                }
            }
            RLNetworkFix.LOGGER.warn("RL Network Fix 清理了 {} 个失效连接并重建网络统计", removed);
        }
        callback.cancel();
    }
}
