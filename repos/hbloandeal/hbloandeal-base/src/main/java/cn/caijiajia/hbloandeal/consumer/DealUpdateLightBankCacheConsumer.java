package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.hbloandeal.bo.CreditLimitExchangeMessage;
import cn.caijiajia.hbloandeal.common.enums.LendMatchSceneEnums;
import cn.caijiajia.hbloandeal.service.cms.CMSLightLendService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author gyk
 * @date 2021/07/31
 */
@Component
@Slf4j
public class DealUpdateLightBankCacheConsumer {

    @Autowired
    private CMSLightLendService cmsLightLendService;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    public void dealUpdateLightBankCache(@Payload CreditLimitExchangeMessage creditLimitExchangeMessage) {
        try {
            if (creditLimitExchangeMessage == null) {
                return;
            }
            List<CreditLimitExchangeMessage.CreditLimitMessage> list = creditLimitExchangeMessage.getCreditLimitChangesDoms();
            log.info("riskAccountEngine开户提额消费开始:{}", JSON.toJSONString(creditLimitExchangeMessage));
            if (CollectionUtils.isEmpty(list)) {
                return;
            }
            for (CreditLimitExchangeMessage.CreditLimitMessage message : list) {
                //过滤轻资产类型 & 开户操作 & 轻资产重构流程
                if ((message.getBusinessType().contains("TT") || message.getBusinessType().contains("TT_CASH"))
                        && "OPEN_ACCOUNT".equals(message.getEvent())) {
                    String uid = message.getUid();
                    log.info("属于轻资产重构流程-开户提额消息-开始更新缓存:uid-{}", uid);
                    //调用lend_match,更新缓存
                    LendMatchV2Resp response = tryLendV4Manage.launchLendMatchV2(uid, true, cmsLightLendService.buildLendMatchParamForCmsV2(uid, LendMatchSceneEnums.LIGHT_ACCOUNT_OPEN_MSG.name()));
                    //更新缓存
                    cacheService.cacheLightLendMatch(uid, response);
                    break;
                }
            }
        } catch (Exception e) {
            log.error("轻资产开户提额消费-轻资产重构流程更新缓存失败,message:{}", JSON.toJSONString(creditLimitExchangeMessage), e);
            throw e;
        }

    }

}
