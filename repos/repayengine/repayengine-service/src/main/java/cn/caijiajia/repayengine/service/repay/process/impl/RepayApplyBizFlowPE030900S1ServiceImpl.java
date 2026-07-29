package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.handler.BaseDeductBillHandler;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 还享花拆扣款单初始化
 * @author: wuqingwu
 * @create: 2023/05/11 15:12
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030900S1)
public class RepayApplyBizFlowPE030900S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private BaseDeductBillHandler baseDeductBillHandler;
    @Autowired
    private RepayEngineFunctions functions;
    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030900S1;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "拆分扣款单「PE030900S1」异常");
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        Map<String, RepaymentBillHandleForDcp> map = repayApplyBo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        ByAmountRepaymentBill repaymentBill= (ByAmountRepaymentBill) RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = map.get(repaymentBill.getRepaymentBillNo());
        // 根据还款单拆分扣款单，拆分结果与还款单挂钩，按金额拆单的逻辑在这里
        baseDeductBillHandler.createByPayToolsV2(Lists.newArrayList(repaymentBill), repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList());
        repaymentBill.getDeductBillList().forEach(deductBill -> {
                    DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(repaymentBill.fetchExtInfo());
                    deductBill.setDeductBillExtInfo(deductBillExtInfo);

                    deductBill.fetchExtInfo().setRepayWay(repayContext.getBo().getRepayWay());
                    deductBill.fetchExtInfo().setRequestSource(repayContext.getBo().getRequestSource());

                    deductBill.setUid(repaymentBill.getUid());
                    deductBill.setAssetBank(repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getAssetBank());
                    deductBill.setDeductStatus(DeductStatus.INIT);
                    deductBill.setRealDeductAmount(0);
                    deductBill.setRepayApplyNo(repaymentBill.getRepayApplyNo());
                    deductBill.setPayType(deductBill.getPayToolItem().getPayType());
                    deductBill.setRepaymentBillNo(repaymentBill.getRepaymentBillNo());
                    deductBill.setDeductBillNo(getDeductBillNoByPayType(deductBill));
                    deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
                    deductBill.setPayChannel(getPayChannelByPayType(deductBill.getPayToolItem().getPayType()));
                    deductBill.fetchExtInfo().setBizCode(fetchAliPayBizCode(deductBill.getPayType(),deductBill.getAssetBank(),deductBillExtInfo));
                    initExtForDeductBill(deductBill);
                }
        );

    }

    /**
     * aliPaybizCode特殊赋值处理。
     * @return
     */
    private String fetchAliPayBizCode(PayType payType, BankEnum assetBank, DeductBillExtInfo deductBillExtInfo) {
        if(PayType.ALIPAY_SDK == payType || PayType.ALIPAY_API == payType){
            return functions.findAliPayBizCode(deductBillExtInfo,assetBank);
        }
        return null;
    }



    private void initExtForDeductBill(BaseDeductBill deductBill) {
        if (deductBill.getPayType() == PayType.DEBIT_CARD) {
            deductBill.fetchExtInfo().setCanSplit(true);
        }
    }


    private String getDeductBillNoByPayType(BaseDeductBill deductBill) {
        if (deductBill.getPayType() == PayType.WECHAT_PAY) {
            return deductBill.getPayToolItem().getPayInstrumentNo();
        } else if (deductBill.getPayType() == PayType.AO_OFFLINE_PAY) {
            return deductBill.getPayToolItem().getPayInstrumentNo();
        } else {
            return UUID.randomUUID().toString();
        }
    }

    public PayChannel getPayChannelByPayType(PayType payType) {
        switch (payType) {
            case DEBIT_CARD:
            case WECHAT_PAY:
            case ALIPAY_SDK:
            case ALIPAY_API:
            case AO_OFFLINE_PAY:
                return PayChannel.PAYMENT;
            case OVER_PAY:
                return PayChannel.ACCOUNT_BALANCE;
            case COUPON_PAY:
            case DEDUCT_PAY:
                return PayChannel.COUPON;
            case TOUTIAO_PAY:
                return PayChannel.TOUTIAO;
            case SYSTEM_PAY:
                return PayChannel.SYSTEM;
            default:
                return PayChannel.SYSTEM;
        }
    }
}