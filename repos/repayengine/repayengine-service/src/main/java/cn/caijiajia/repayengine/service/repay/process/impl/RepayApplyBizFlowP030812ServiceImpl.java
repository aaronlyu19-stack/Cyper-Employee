package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.accountingconfig.AccountingConfigProvider;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feeclearing.rpc.feign.SettleCalculateFeignClient;
import cn.caijiajia.feeclearing.rpc.feign.SplitProfitsTrialFeignClient;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 轻资产拆分扣款单信息准备
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030812ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Autowired
    private SplitProfitsTrialFeignClient splitProfitsTrialFeignClient;

    @Autowired
    private SettleCalculateFeignClient settleCalculateFeignClient;

    @Autowired
    private BankgatewayRpc bankgatewayRpc;

    @Autowired
    private AccountingConfigProvider accountingConfigProvider;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030812;

    }

    @Override
    public void destroy() {

    }

    /**
     * 本息费信息初始化
     */
    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getBo();

        try {
            List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();

            List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(payToolItemList, PayType.DEBIT_CARD);

            // 如果没有银行卡支付，直接返回，待后续拆单处理
            if (CollectionUtils.isEmpty(reservedPayToolList)) {
                return createSuccessProcessResult();
            }

            // 有银行卡的情况下，需调用docking获取支付渠道以及是否可拆单，提前结清，三方分账等信息
            PayToolItem debitCardPay = reservedPayToolList.get(0);

            List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();

            repaymentBillList.forEach(item -> {

                ByStagePlanRepaymentBill byStagePlanRepaymentBill = new ByStagePlanRepaymentBill();
                if (item instanceof ByStagePlanRepaymentBill) {
                    byStagePlanRepaymentBill = (ByStagePlanRepaymentBill) item;
                }

                List<StagePlanItem> stagePlanItemList = byStagePlanRepaymentBill.getStageOrderItemMap().values().stream().flatMap(Collection::stream).collect(Collectors.toList());

                PreRepayResp preRepayResp = getPreRepayResp(byStagePlanRepaymentBill, debitCardPay, stagePlanItemList, byStagePlanRepaymentBill.getRepayAmount(),repayApplyBo.getRepayWay());

                if (preRepayResp.getChannel() == null) {
                    throw REExceptionUtils.newClientException(ErrorCode.REPAYCAHNNEL_NOT_NULL, byStagePlanRepaymentBill.getAssetBank());
                }

                refreshRepaymentBillExtInfo(byStagePlanRepaymentBill, preRepayResp);

            });
        } catch (Exception e) {
            return createPausedProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }



    private void refreshRepaymentBillExtInfo(ByStagePlanRepaymentBill byStagePlanRepaymentBill, PreRepayResp preRepayResp) {

        // docking 返回扣款渠道
        byStagePlanRepaymentBill.fetchExtInfo().setRepayChannel(preRepayResp.getChannel().name());
        byStagePlanRepaymentBill.fetchExtInfo().setCanSplit(BooleanUtils.isTrue(preRepayResp.getCanSplit()));
    }

    private PreRepayResp getPreRepayResp(ByStagePlanRepaymentBill repaymentBill, PayToolItem debitCardPay, List<StagePlanItem> stagePlanItemList, int remainAmount, RepayWay repayWay) {
        List<String> stagePlanNoList = stagePlanItemList.stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
        PreRepayReq preRepayReq = repaymentBillSplitter.buildPreRepayReq(repaymentBill.getUid(), debitCardPay.getPayInstrumentNo(), stagePlanNoList, repaymentBill.getAssetBank(), remainAmount, repaymentBill.getStageOrderItemMap(), repaymentBill.getDeductBillExtInfo(),repayWay);
        return bankGateWayClient.preRepay(preRepayReq);
    }

}
