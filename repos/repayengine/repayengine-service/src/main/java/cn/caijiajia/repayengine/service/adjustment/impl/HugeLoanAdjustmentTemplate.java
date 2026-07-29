package cn.caijiajia.repayengine.service.adjustment.impl;

import cn.caijiajia.repayengine.domain.bo.adjustment.HeavyAssetAdjustmentBo;
import cn.caijiajia.repayengine.service.adjustment.AdjustmentHanderTemplate;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class HugeLoanAdjustmentTemplate extends AdjustmentHanderTemplate {

    /**
     * 大额贷每个订单要单独调接口
     */
    @Override
    public void adjustmentHandler(List<HeavyAssetAdjustmentBo> adjustmentBoList, String repayApplyNo, String uid, String businessType) {
        adjustmentBoList.stream()
                .collect(Collectors.groupingBy(HeavyAssetAdjustmentBo::getOrderNo))
                .forEach((orderNo, adjustmentBos) -> {
                    Integer amount = adjustmentBos.stream().mapToInt(item -> ObjectUtils.defaultIfNull(item.getAmount(), 0)).sum();
                    String deductBillNo = adjustmentBos.stream().findFirst().get().getDeductBillNo();
                    UpdateAvailableLimitReq req = UpdateAvailableLimitReq.builder()
                            .uid(uid)
                            .businessType(businessType)
                            .amount(amount)
                            .transSerial(orderNo + "-" + deductBillNo)
                            .event(AccountOperationTypeEnum.REPAY)
                            .limitLockedId(orderNo)
                            .extraBizNo(repayApplyNo)
                            .build();
                    // 循环调用
                    doAdjustment(req);
                });
    }
}
