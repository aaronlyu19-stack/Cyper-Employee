package cn.caijiajia.repayengine.service.adjustment.impl;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bo.adjustment.HeavyAssetAdjustmentBo;
import cn.caijiajia.repayengine.service.adjustment.AdjustmentHanderTemplate;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class H5AdjustmentTemplate extends AdjustmentHanderTemplate {
    @Override
    public void adjustmentHandler(List<HeavyAssetAdjustmentBo> adjustmentBoList, String repayApplyNo, String uid, String businessType) {
        Integer amount = adjustmentBoList.stream().mapToInt(item -> ObjectUtils.defaultIfNull(item.getAmount(), 0)).sum();
        String deductBillNo = adjustmentBoList.stream().findFirst().get().getDeductBillNo();
        UpdateAvailableLimitReq req = UpdateAvailableLimitReq.builder()
                .uid(uid)
                .businessType(businessType)
                .amount(amount)
                .transSerial(CommonConst.H5_MICROCREDIT + "-" + deductBillNo)
                .event(AccountOperationTypeEnum.REPAY)
                .extraBizNo(repayApplyNo)
                .build();

        doAdjustment(req);
    }
}
