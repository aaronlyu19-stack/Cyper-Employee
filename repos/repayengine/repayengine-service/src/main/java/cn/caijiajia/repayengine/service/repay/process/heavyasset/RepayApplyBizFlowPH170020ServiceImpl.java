package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * @description: 清分试算
 * @author: wuqingwu
 * @create: 2023/09/11 10:29
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170020)
public class RepayApplyBizFlowPH170020ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private IClearingService iClearingService;

    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170020;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        DeductBill currentDeductBill = deductBillService.getByDeductBillNo(repayApplyBo.getCurrentDeductBillNo());

        //校验是否分账
        if(!checkNeedShare(currentDeductBill)){
            return createSuccessProcessResult();
        }

        //添加还款视图埋点
        repayFlowTraceProxy.deductSplitTrial(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(currentDeductBill.getRepaymentBillNo());
        boolean success = iClearingService.calcShareInfoV4(repayTrialBill, currentDeductBill);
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
        return PayChannel.PAYMENT.name().equals(currentDeductBill.getPayChannel().name());
    }

    /**
     * 注意：仅为本次分账明细，分账信息repayengine本不需要关心，具体计算结果随时间增加，金额也不断变化
     */
    private void saveExtendForDeprecatedShareAmount(DeductBill deductBill) {
        List<ClearingBill> clearingBillList = iClearingService.selectByRepaymentBill(deductBill.getRepaymentBillNo());
        if (CollectionUtils.isEmpty(clearingBillList)) {
            return;
        }
        Map<String, Integer> shareMap = clearingBillList.get(0).getClearingAmountResult();
        if (MapUtils.isEmpty(shareMap)) {
            return;
        }
        Integer bankShareAmount = shareMap.get("BANK");
        if (bankShareAmount == null) {
            return;
        }
        deductBill.fetchExtInfo().setShareAmount(bankShareAmount);
        deductBill.fetchExtInfo().setShuheAmount(deductBill.getDeductAmount() - bankShareAmount);
        deductBillService.updateExtInfo(deductBill.getRepayApplyNo(), deductBill.getDeductBillNo(), deductBill.fetchExtInfo(), CommonConst.REPAY_ENGINE);
    }
}
