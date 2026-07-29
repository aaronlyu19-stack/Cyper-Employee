package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

/**
 * @description: 生成兜底扣款单节点
 * @author: wuqingwu
 * @create: 2022/08/05 10:31
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070028)
public class RepayApplyBizFlowPR070028ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private ConfigFunctions configFunctions;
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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070028;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        String currentDeductBillNo = repayApplyBo.getCurrentDeductBillNo();
        DeductBill sourceDeductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        if (!needDeduct(sourceDeductBill)) {
            return createSuccessProcessResult();
        }
        Optional<PayToolItem> payToolItemOpt = calcDebitCardItem(repayApplyBo.getPayToolItemList());
        if (!payToolItemOpt.isPresent()) {
            return createSuccessProcessResult();
        }
        DeductBill deductBill = createDeductBillForPaymentBk(sourceDeductBill);
        deductBillService.saveDeductBillForBk(sourceDeductBill.getDeductBillNo(), Lists.newArrayList(deductBill));
        //添加还款视图埋点
        repayFlowTraceProxy.deductBottomBill(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        return createSuccessProcessResult();
    }

    private boolean needDeduct(DeductBill currentDeductBill) {
        if (!DeductStatus.DEDUCT_FAILED.equals(currentDeductBill.getDeductStatus())) {
            return false;
        }

        // 只兜底银行卡还款的订单
        if (!PayType.DEBIT_CARD.name().equals(currentDeductBill.getPayType().name())) {
            return false;
        }

        if (currentDeductBill.fetchExtInfo().getPaymentDeductForFailed() == null || !currentDeductBill.fetchExtInfo().getPaymentDeductForFailed()) {
            return false;
        }

        // 如果当前扣款单已经是兜底的bizCode进行扣款的，则不在进行兜底扣。（重复）,富民拆单扣款需求新增。
        if(PayChannel.PAYMENT == currentDeductBill.getPayChannel()){
            String bizCode = REUtils.calcBkBizCode(fundConfig.getCompensator(currentDeductBill.getAssetBank().name(), currentDeductBill.fetchExtInfo().getAssetId()));
            if(StringUtils.isNotBlank(bizCode) && bizCode.equals(currentDeductBill.fetchExtInfo().getBizCode())){
                return false;
            }
        }

        // 此条应该不会击中
        if (currentDeductBill.getAssetBank() == BankEnum.SELF) {
            RE_LOG.warn(null, LogPayLoad.of("扣款单的资方已被抹除，不应该走到该节点", currentDeductBill.getDeductBillNo()));
            return false;
        }

        return configFunctions.failedReasonNeedDeductAgain(currentDeductBill.fetchExtInfo().getMessage());
    }

    private DeductBill createDeductBillForPaymentBk(DeductBill sourceDeductBill) {
        DeductBill targetDeductBill = JSON.parseObject(JSON.toJSONString(sourceDeductBill), DeductBill.class);
        targetDeductBill.setDeductBillNo(IDUtils.genUUID());
        targetDeductBill.setIncomeSerialNo(targetDeductBill.getDeductBillNo());
        targetDeductBill.setDeductStatus(DeductStatus.INIT);
        targetDeductBill.setPayChannel(PayChannel.PAYMENT);
        targetDeductBill.setRealDeductAmount(0);
        targetDeductBill.setDeductDesc("兜底补扣生成扣款单");

        DeductBillExtInfo deductBillExtInfo = targetDeductBill.fetchExtInfo();
        deductBillExtInfo.setRepayChannel(PayChannel.PAYMENT.name());
        deductBillExtInfo.setBizCode(StringUtils.isNotBlank(deductBillExtInfo.getDdkBizCode()) ? deductBillExtInfo.getDdkBizCode() : REUtils.calcBkBizCode(fundConfig.getCompensator(targetDeductBill.getAssetBank().name(),deductBillExtInfo.getAssetId())));
        deductBillExtInfo.setMultiShare(Boolean.FALSE);
        deductBillExtInfo.setPaymentDeductForFailed(Boolean.FALSE);
        deductBillExtInfo.setNeedFundCheckDeduct(Boolean.FALSE);
        deductBillExtInfo.setPaymentDeductFlag(Boolean.TRUE);
        deductBillExtInfo.setOriginDeductBillNo(sourceDeductBill.getDeductBillNo());
        deductBillExtInfo.setCanSplit(Boolean.TRUE);
        deductBillExtInfo.setSplitFinishedByAmountLimit(Boolean.FALSE);
        deductBillExtInfo.setShareAmount(null);
        deductBillExtInfo.setShuheAmount(null);
        deductBillExtInfo.setStandardCode(null);
        deductBillExtInfo.setMessage(null);
        return targetDeductBill;
    }

    private Optional<PayToolItem> calcDebitCardItem(List<PayToolItem> payToolItemList) {
        return payToolItemList.stream().filter(payToolItem -> payToolItem.getPayType() == PayType.DEBIT_CARD).findFirst();
    }
}
