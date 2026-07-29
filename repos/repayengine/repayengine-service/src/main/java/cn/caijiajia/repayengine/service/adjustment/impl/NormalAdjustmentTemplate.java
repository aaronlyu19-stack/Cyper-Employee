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
public class NormalAdjustmentTemplate extends AdjustmentHanderTemplate {

    @Override
    public void adjustmentHandler(List<HeavyAssetAdjustmentBo> adjustmentBoList, String repayApplyNo, String uid, String businessType) {
        adjustmentBoList.stream()
                .collect(Collectors.groupingBy(HeavyAssetAdjustmentBo::getAccountNo))
                .forEach((accountNo, adjustmentBos) -> {
                    Integer amount = adjustmentBos.stream().mapToInt(item -> ObjectUtils.defaultIfNull(item.getAmount(), 0)).sum();
                    String deductBillNo = adjustmentBos.stream().findFirst().get().getDeductBillNo();
                    UpdateAvailableLimitReq req = UpdateAvailableLimitReq.builder()
                            .uid(uid)
                            .businessType(businessType)
                            .amount(amount)
                            .transSerial(accountNo + "-" + deductBillNo)
                            .event(AccountOperationTypeEnum.REPAY)
                            .extraBizNo(repayApplyNo)
                            .build();

                    doAdjustment(req);
                });
    }
}
