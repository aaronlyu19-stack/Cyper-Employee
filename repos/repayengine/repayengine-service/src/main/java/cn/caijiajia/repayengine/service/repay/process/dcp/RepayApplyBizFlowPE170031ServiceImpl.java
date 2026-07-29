package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillSplitter;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.impl.RepayDeductFailMsgService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @description: 生成兜底扣款单
 * @author: wuqingwu
 * @create: 2024/04/09 16:05
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170031)
public class RepayApplyBizFlowPE170031ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private DeductBillSplitter deductBillSplitter;

    @Autowired
    private RepayDeductFailMsgService repayDeductFailMsgService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    /**
     * 初始化流程控制参数
     * @param processContext 流程参数对象
     */
    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        repayDeductFailMsgService.checkGrayHengine(processContext);
    }



    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170031;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        String currentDeductBillNo = repayApplyBo.getCurrentDeductBillNo();
        DeductBill sourceDeductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        if (!needDeduct(sourceDeductBill)) {
            return createSuccessProcessResult();
        }

        Optional<PayToolItem> payToolItemOpt = repayContext.getBo().getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::getRepayTrialPlanListComponent)
                .map(RepayTrialPlanListComponent::getPaymentTypeList)
                .flatMap(Collection::stream)
                .filter(payToolItem -> payToolItem.getPayType() == PayType.DEBIT_CARD)
                .findFirst();

        if (!payToolItemOpt.isPresent()) {
            return createSuccessProcessResult();
        }
        DeductBill deductBill = createDeductBillForPaymentBk(sourceDeductBill);
        List<DeductBill> deductBillList = deductBillSplitter.splitAmountForPaymentLimit(deductBill, payToolItemOpt.get());
        deductBillService.saveDeductBillForBk(sourceDeductBill.getDeductBillNo(), deductBillList);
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
        if (currentDeductBill.fetchExtInfo().getPaymentDeductForFailed() == null
                || !currentDeductBill.fetchExtInfo().getPaymentDeductForFailed()) {
            return false;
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
        targetDeductBill.setCreateAt(DateUtil.getNowDate());

        DeductBillExtInfo deductBillExtInfo = targetDeductBill.fetchExtInfo();
        deductBillExtInfo.setRepayChannel(PayChannel.PAYMENT.name());
        deductBillExtInfo.setBizCode(StringUtils.isNotBlank(deductBillExtInfo.getDdkBizCode()) ? deductBillExtInfo.getDdkBizCode() : REUtils.calcBkBizCode(fundConfig.getCompensator(targetDeductBill.getAssetBank().name(),deductBillExtInfo.getAssetId())));
        deductBillExtInfo.setMultiShare(Boolean.FALSE);
        deductBillExtInfo.setPaymentDeductForFailed(Boolean.FALSE);
        deductBillExtInfo.setPaymentDeductFlag(Boolean.TRUE);
        deductBillExtInfo.setOriginDeductBillNo(sourceDeductBill.getDeductBillNo());
        deductBillExtInfo.setNeedFundCheckDeduct(Boolean.FALSE);
        deductBillExtInfo.setCanSplit(BooleanUtils.isNotFalse(deductBillExtInfo.getBottomCanSplit()));
        deductBillExtInfo.setSplitFinishedByAmountLimit(Boolean.FALSE);
        deductBillExtInfo.setSplitProfitsType(null);
        deductBillExtInfo.setShareAmount(null);
        deductBillExtInfo.setShuheAmount(null);
        deductBillExtInfo.setStandardCode(null);
        deductBillExtInfo.setMessage(null);
        deductBillExtInfo.setThirdPartySerial(null);
        deductBillExtInfo.setDeductStartedAt(null);
        deductBillExtInfo.setDeductEndedAt(null);
        return targetDeductBill;
    }
}
