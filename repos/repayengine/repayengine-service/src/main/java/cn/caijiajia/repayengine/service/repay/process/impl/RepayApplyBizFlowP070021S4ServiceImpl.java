package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.REUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @desc：分期制 - NORMAL 类扣款单执行扣款发起
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070021S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private IClearingService iClearingService;

    @Autowired
    private ConfigFunctions configFunction;

    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070021S4;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        BaseDeductBill currentDeductBill = deductBillService.getDeductBillByDeductBillNo(currentDeductBillNo);
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        //检查扣款调减
        for (DeductBill deductBill : deductBillList) {
            //检查当前还款记录下是否有本息单尚且没有扣款

            if (deductBill.getDeductBillNo().equals(currentDeductBillNo)) {
                continue;
            }
            //只有与其处于同一个还款单维度下的扣款单进行判断
            if (!deductBill.getRepaymentBillNo().equals(currentDeductBill.getRepaymentBillNo())) {
                continue;
            }
            if (DeductBillType.PRINCIPAL_INTEREST.equals(deductBill.getDeductBillType()) && !deductBill.getDeductStatus().isDeductFinished()) {
                return createPausedProcessResult(String.format(ErrorCode.DEDUCT_BILL_SEQUENCES_EXCEPTION.getMsg(), deductBill.getDeductBillNo()));
            }
            //如果还款单类型有与其类型相同的，则序号比其小的必须先扣款结束(Normal单),如果前序扣款单失败，则当前扣款单也必须置为废弃
            if (deductBill.getDeductSeqNo() < currentDeductBill.getDeductSeqNo() && !DeductStatus.DEDUCT_SUCCESS.equals(deductBill.getDeductStatus())) {
                deductBillService.updateFailureAmountAndStatusAndExtInfo(currentDeductBill.getDeductBillNo(), DeductStatus.ABORTED, deductBill.fetchExtInfo());
                //return createPausedProcessResult(String.format(ErrorCode.DEDUCT_BILL_SEQUENCES_EXCEPTION.getMsg(), deductBill.getDeductBillNo()));
                return createSuccessProcessResult();
            }
        }
        //三方分账时调用分账试算接口计算金额 大地和福琪华夏排除掉
        if (checkNeedShare(currentDeductBill)) {

            //添加还款视图埋点
            repayFlowTraceProxy.deductSplitTrial(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

            RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(currentDeductBill.getRepaymentBillNo());
            List<StagePlanItem> stagePlanItemList = repayContext.getBo().getStagePlanItemList();
            DeductBill deductBill = new DeductBill();
            modelMapper.map(currentDeductBill, deductBill);
            boolean success = iClearingService.calcShareInfoV3ForVh300(repayTrialBill, deductBill, stagePlanItemList);
            if (!success) {
                throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
            }
            dealDeductShareAmount(currentDeductBill,deductBill);

        }
        //扣款流程
        if(PayChannel.PAYMENT == (currentDeductBill.getPayChannel()) && PayType.DEBIT_CARD == currentDeductBill.getPayType()){
            Optional<PayToolItem> cardPayToolItem = repayContext.getBo().getPayToolItemList().stream().filter(payToolItem -> payToolItem.getPayType() == PayType.DEBIT_CARD).findFirst();
            if(cardPayToolItem.isPresent() && StringUtils.isNotBlank(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE))){
                currentDeductBill.fetchExtInfo().setAuthCode(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE));
            }
        }
        currentDeductBill.fetchExtInfo().setBizSerial(repayContext.getBizSerial());
        deductService.doDeducting(currentDeductBill);

        return createSuccessProcessResult();
    }

    private boolean checkNeedShare(BaseDeductBill currentDeductBill) {
//        if(!BankEnum.CCICBANK.equals(currentDeductBill.getAssetBank()) && !BankEnum.FUQIHXB.equals(currentDeductBill.getAssetBank())
//                && BooleanUtils.isTrue(currentDeductBill.fetchExtInfo().getMultiShare()) && PayChannel.PAYMENT.name().equals(currentDeductBill.getPayChannel().name())
//                && PayType.DEBIT_CARD == currentDeductBill.getPayType()){
//            return true;
//        }
        if(!BooleanUtils.isTrue(currentDeductBill.fetchExtInfo().getMultiShare())){
            return false;
        }
        if(BankEnum.CCICBANK.name().equals(currentDeductBill.getAssetBank().name()) || BankEnum.FUQIHXB.name().equals(currentDeductBill.getAssetBank().name())){
            return false;
        }
        if(!PayType.DEBIT_CARD.name().equals(currentDeductBill.getPayType().name()) && !PayType.ALIPAY_API.name().equals(currentDeductBill.getPayType().name())){
            return false;
        }
        return PayChannel.PAYMENT.name().equals(currentDeductBill.getPayChannel().name());
    }

    private void dealDeductShareAmount(BaseDeductBill currentDeductBill, DeductBill deductBill) {
        //扣款金额小于资方应分金额,走兜底扣款
        if(deductBill.getDeductAmount() < deductBill.fetchExtInfo().getDueShareAmount() && configFunction.needCheckBankShareAmt(currentDeductBill.getAssetBank(),currentDeductBill.fetchExtInfo().getAssetId())){
            currentDeductBill.fetchExtInfo().setBizCode(REUtils.calcBkBizCode(fundConfig.getCompensator(currentDeductBill.getAssetBank().name(),currentDeductBill.fetchExtInfo().getAssetId())));
            currentDeductBill.fetchExtInfo().setMultiShare(Boolean.FALSE);
            currentDeductBill.fetchExtInfo().setShareAmount(null);
            currentDeductBill.fetchExtInfo().setShuheAmount(null);
            currentDeductBill.fetchExtInfo().setPaymentDeductForFailed(Boolean.FALSE);
            currentDeductBill.fetchExtInfo().setRepayChannel(PayChannel.PAYMENT.name());
            deductBillService.updateExtInfo(currentDeductBill.getRepayApplyNo(), currentDeductBill.getDeductBillNo(), currentDeductBill.fetchExtInfo(), CommonConst.REPAY_ENGINE);
            return;
        }

        currentDeductBill.fetchExtInfo().setDueShareAmount(deductBill.fetchExtInfo().getDueShareAmount());
        saveExtendForDeprecatedShareAmount(currentDeductBill);
//        currentDeductBill.fetchExtInfo().setShareAmount(deductBill.fetchExtInfo().getShareAmount());
//        currentDeductBill.fetchExtInfo().setShuheAmount(deductBill.fetchExtInfo().getShuheAmount());
    }

    /**
     * 应要求，需要做此兼容逻辑，具体用途不详
     * 注意：仅为临时兼容逻辑，分账信息repayengine本不需要关心，具体计算结果随时间增加，错误率也会增加
     */
    private void saveExtendForDeprecatedShareAmount(BaseDeductBill deductBill) {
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
