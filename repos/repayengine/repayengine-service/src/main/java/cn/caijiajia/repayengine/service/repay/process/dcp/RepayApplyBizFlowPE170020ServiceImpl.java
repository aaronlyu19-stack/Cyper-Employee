package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.performer.util.PaymentPerformerUtils;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

/**
 * @description: 清分试算
 * @author: wuqingwu
 * @create: 2024/04/09 14:38
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170020)
public class RepayApplyBizFlowPE170020ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IClearingService iClearingService;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170020;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillHandleForDcpList());
        DeductBill currentDeductBill = deductBillService.getByDeductBillNo(repayApplyBo.getCurrentDeductBillNo());

        //校验是否分账
        if(!checkNeedShare(currentDeductBill)){
            return createSuccessProcessResult();
        }

        boolean success = iClearingService.calcShareInfoByMultiOrder(repaymentBillHandleForDcp, repayContext.getStageOrderContextMap(), currentDeductBill, DateUtil.toDate(repayApplyBo.getRepayApplyDate()));
        if (!success) {
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
        saveExtendForDeprecatedShareAmount(currentDeductBill);
        return createSuccessProcessResult();

    }


    private boolean checkNeedShare(DeductBill currentDeductBill) {
        if(!BooleanUtils.isTrue(currentDeductBill.fetchExtInfo().getMultiShare())){
            return false;
        }
        if(!PayType.DEBIT_CARD.name().equals(currentDeductBill.getPayType().name()) && !PayType.ALIPAY_API.name().equals(currentDeductBill.getPayType().name())){
            return false;
        }
        return true;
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
