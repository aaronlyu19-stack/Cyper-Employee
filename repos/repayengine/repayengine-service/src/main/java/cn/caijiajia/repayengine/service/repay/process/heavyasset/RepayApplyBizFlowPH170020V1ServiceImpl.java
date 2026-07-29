package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.IClearingBillRepository;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.strategy.AbstractClearingTrialStrategy;
import cn.caijiajia.repayengine.service.clearing.strategy.ClearingTrialStrategyFactory;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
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
 * @create: 2024/04/18 17:01
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170020V1)
public class RepayApplyBizFlowPH170020V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private IClearingService iClearingService;

    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Autowired
    private ClearingTrialStrategyFactory clearingTrialStrategyFactory;

    @Autowired
    private IClearingBillRepository clearingBillRepository;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170020V1;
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

        RepayTrialBill repayTrialBill = repayTrialService.filterCurrRepatTrialBill(repayTrialService.safetyGetOneByTrialBillNo(repayApplyBo.getCurrentRepaymentBaseBillNo()),repayApplyBo.getCurrentRepaymentBillNo());

        //获取分账业务类型
        SplitBizType splitBizType = currentDeductBill.fetchExtInfo().getSplitBizType();

        // 如果有分账业务类型,使用新的策略模式
        if (splitBizType != null) {
            processWithStrategy(currentDeductBill, repayTrialBill, splitBizType);
            saveExtendForDeprecatedShareAmount(currentDeductBill);
            return createSuccessProcessResult();
        }

        //合作方扣款分账特殊逻辑
        if(PayChannel.PARTNER.name().equals(currentDeductBill.getPayChannel().name())){
            iClearingService.calcPartnerShareAmount(currentDeductBill,repayTrialBill);
            saveExtendForDeprecatedShareAmount(currentDeductBill);
            return createSuccessProcessResult();
        }
        //通用分账逻辑
        boolean success = iClearingService.calcShareAmount(repayTrialBill, currentDeductBill);
        if (!success) {
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
        saveExtendForDeprecatedShareAmount(currentDeductBill);
        return createSuccessProcessResult();
    }

    /**
     * 使用策略模式处理清分试算
     *
     * @param currentDeductBill 扣款单
     * @param repayTrialBill 试算单
     * @param splitBizType 分账业务类型
     */
    private void processWithStrategy(DeductBill currentDeductBill, RepayTrialBill repayTrialBill, SplitBizType splitBizType) {
        // 获取订单号
        String stageOrderNo = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList().get(0).getStageOrderNo();

        // 获取策略
        AbstractClearingTrialStrategy strategy = clearingTrialStrategyFactory.getStrategy(splitBizType);

        // 执行清分计算
        ClearingBill clearingBill = strategy.calculateClearing(currentDeductBill, repayTrialBill, stageOrderNo);

        // 保存清分单
        clearingBillRepository.insertBatch(java.util.Collections.singletonList(clearingBill));
    }


    private boolean checkNeedShare(DeductBill currentDeductBill) {
        if(!BooleanUtils.isTrue(currentDeductBill.fetchExtInfo().getMultiShare())){
            return false;
        }
        if(!PayType.DEBIT_CARD.name().equals(currentDeductBill.getPayType().name()) && !PayType.ALIPAY_API.name().equals(currentDeductBill.getPayType().name())){
            return false;
        }
        return PayChannel.PAYMENT.name().equals(currentDeductBill.getPayChannel().name())
                || PayChannel.PARTNER.name().equals(currentDeductBill.getPayChannel().name());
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
