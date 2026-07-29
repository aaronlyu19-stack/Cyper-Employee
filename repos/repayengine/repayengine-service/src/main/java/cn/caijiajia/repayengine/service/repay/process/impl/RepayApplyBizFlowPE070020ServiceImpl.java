package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.performer.util.PaymentPerformerUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

/**
 * @description: 还享花分账试算
 * @author: wuqingwu
 * @create: 2021/08/16 18:07
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE070020ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IClearingService iClearingService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070020;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        DeductBill deductBill = deductBillService.getByDeductBillNo(repayApplyBo.getCurrentDeductBillNo());
        if(PayType.ALIPAY_SDK == deductBill.getPayType()){
            return createSuccessProcessResult();
        }
        List<DeductBillStageOrderComponent> stageOrderComponentList = deductBill.fetchExtInfo().getRepayStagePlanInfo();
        boolean success = iClearingService.calcShareInfoV3MultiOrder(repayContext.getStageOrderWrapperList(), repayContext.getStageOrderContextMap(), deductBill, stageOrderComponentList);
        if (!success) {
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }

        saveExtendForDeprecatedShareAmount(deductBill);
        return createSuccessProcessResult();
    }

    /**
     * 应要求，需要做此兼容逻辑，具体用途不详
     * 注意：仅为临时兼容逻辑，分账信息repayengine本不需要关心，具体计算结果随时间增加，错误率也会增加
     */
    private void saveExtendForDeprecatedShareAmount(DeductBill deductBill) {
        List<ClearingBill> clearingBillList = iClearingService.selectByRepaymentBill(deductBill.getRepaymentBillNo());
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return;
        }
        Optional<MulShareInfo> bankShareAmountOpt = PaymentPerformerUtils.buildMulShareInfoList(clearingBillList).stream()
                .filter(item -> StringUtils.equals("BANK", item.getShareCode()))
                .findAny();
        if (!bankShareAmountOpt.isPresent()) {
            return;
        }
        int bankShareAmount = bankShareAmountOpt.get().getShareAmount();
        deductBill.fetchExtInfo().setShareAmount(bankShareAmount);
        deductBill.fetchExtInfo().setShuheAmount(deductBill.getDeductAmount() - bankShareAmount);
        deductBillService.updateExtInfo(deductBill.getRepayApplyNo(), deductBill.getDeductBillNo(), deductBill.fetchExtInfo(), CommonConst.REPAY_ENGINE);
    }
}
