package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.lendengine.common.mq.LendOrderHoldMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 借款订单相关处理消费者
 *
 * @author: 黄昊
 * @date: 2025/8/14 5:27 PM
 */
@Component
@Slf4j
public class LendOrderConsumer {

    @Resource
    private CacheService cacheService;
    private static final String HOLD_END = "end";

    /**
     * hold单订单缓存信息删除
     *
     * @param lendOrderHoldMsg hold单订单释放消息
     */
    public void orderCacheDelete(@Payload LendOrderHoldMsg lendOrderHoldMsg) {

        boolean holdEnd = Objects.nonNull(lendOrderHoldMsg)
                && Objects.nonNull(lendOrderHoldMsg.getUid())
                && StringUtils.isNotBlank(lendOrderHoldMsg.getHoldStatus())
                && HOLD_END.equals(lendOrderHoldMsg.getHoldStatus());
        if (holdEnd) {
            // 缓存删除
            deleteCache(lendOrderHoldMsg.getBizSerial(), lendOrderHoldMsg.getUid(), true);
        }
    }

    /**
     * 清除订单缓存
     *
     * @param loanLifeToken 借款流水号
     * @param uid           用户uid
     */
    public void deleteCache(String loanLifeToken, String uid, Boolean equityHoldEnd) {
        try {
            // 清除首页权益订单缓存
            cacheService.deleteKey(HbloandealConstants.HOME_PAGE_EQUITY_CACHE_KEY + uid);

            if (BooleanUtils.isTrue(equityHoldEnd)) {
                // 清除权益息差金额缓存
                cacheService.deleteKey(LendV2CacheService.EQUITY_RELIEF_FEE + loanLifeToken);
            }
        } catch (Exception e) {
            log.error("清除订单缓存异常", e);
        }
    }

}
