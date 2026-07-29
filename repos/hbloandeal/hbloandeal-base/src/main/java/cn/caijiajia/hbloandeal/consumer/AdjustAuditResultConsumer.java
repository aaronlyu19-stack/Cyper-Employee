package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskbizcore.common.msg.AdjustLimitMsg;
import cn.caijiajia.riskbizcore.common.msg.AdjustPriceList;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 风险交易定价消息
 *
 * @author gyk
 * @date 2022/6/21 10:51 AM
 */
@Component
@Slf4j
public class AdjustAuditResultConsumer {

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private DistributedLock distributedLock;

    // 此消息在极速借款-精准捞回后废弃
    public void dealAdjustAuditResult(@Payload AdjustLimitMsg adjustLimitMsg) {
        if (null == adjustLimitMsg) {
            log.warn("dealAdjustAuditResult消息体为空");
            return;
        }
        String lockKey = "LOCK-" + adjustLimitMsg.getBizSerialNo();
        try {
            distributedLock.lock(lockKey);
            String uid = adjustLimitMsg.getUid();
            log.info("hbloandeal接收风险调价消息:{}",JSON.toJSONString(adjustLimitMsg));

            boolean isSuccess = "SUCCESS".equals(adjustLimitMsg.getStatus());
            boolean existOrderNo = StringUtil.isNotEmpty(adjustLimitMsg.getOrderNo());
            boolean isAdjust = false;
            List<AdjustPriceList> adjustPriceList = adjustLimitMsg.getAdjustPriceList();
            if (CollectionUtils.isNotEmpty(adjustPriceList)){
                List<String> convenientV2AdjustReasons = configs.getConvenientV2AdjustReasons();
                isAdjust = adjustPriceList.stream().anyMatch(x-> convenientV2AdjustReasons.contains(x.getAdjustReason()));
            }
            if (isSuccess && existOrderNo && isAdjust){
                log.info("极速借款二期校验-风险消息通过");
                //更新缓存
                cacheService.cacheAdjustAuditResult(uid,JSON.toJSONString(adjustLimitMsg));
                //尝试删除资方拒绝的缓存
                cacheService.deleteLendFailResultForConvenient(uid);
            }
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("dealAdjustAuditResult error:" + JSON.toJSONString(adjustLimitMsg), e);
            }
            throw e;
        }finally {
            distributedLock.unlock(lockKey);
        }
    }
}
