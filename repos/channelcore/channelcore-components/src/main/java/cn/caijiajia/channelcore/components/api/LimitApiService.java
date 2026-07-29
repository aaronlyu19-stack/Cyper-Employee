package cn.caijiajia.channelcore.components.api;


import cn.caijiajia.channelcore.components.common.LockUtil;
import cn.caijiajia.channelcore.components.domain.limit.AdjustCreditLimitsBO;
import cn.caijiajia.channelcore.components.domain.limit.CreditLimitBO;
import cn.caijiajia.channelcore.components.domain.limit.LimitInfoBO;
import cn.caijiajia.channelcore.components.service.limit.LimitIntegrationService;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户操作组件服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Slf4j
@Service
public class LimitApiService {

    @Autowired
    private LimitIntegrationService limitIntegrationService;

    /**
     * 账户调整提交
     *
     * @param adjustCreditLimitsBO 额度调整提交请求对象
     * @return BaseResp
     */
    public AdjustCreditLimitsBO accountAdjustSubmit(AdjustCreditLimitsBO adjustCreditLimitsBO) {
        String lockKey = LockUtil.getLockKey(BizSceneEnum.ADJUSTMENT_EVENT, adjustCreditLimitsBO.getBizSerial());
        return LockUtil.lock(lockKey, () -> limitIntegrationService.accountAdjustSubmit(adjustCreditLimitsBO));

    }

    /**
     * queryAccountLimit
     *
     * @param limitInfoBO limitInfoBO
     * @return LimitInfoBO
     */
    public LimitInfoBO queryAccountLimit(LimitInfoBO limitInfoBO) {
        List<CreditLimitBO> creditLimitList = limitIntegrationService.getCreditLimitList(limitInfoBO.getUid(), limitInfoBO.getProductList());
        limitInfoBO.setCreditLimitList(creditLimitList);
        return limitInfoBO;
    }
}
