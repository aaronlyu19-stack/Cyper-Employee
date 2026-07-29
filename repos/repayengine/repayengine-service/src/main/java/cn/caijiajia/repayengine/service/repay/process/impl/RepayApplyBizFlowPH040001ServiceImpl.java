package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.accountingconfig.AccountingConfigProvider;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feeclearing.common.req.settle.SettleTrialReq;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.SplitProfitsTrialReq;
import cn.caijiajia.feeclearing.common.resp.settle.SettleTrialResp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.SplitProfitsTrialResp;
import cn.caijiajia.feeclearing.rpc.feign.SettleCalculateFeignClient;
import cn.caijiajia.feeclearing.rpc.feign.SplitProfitsTrialFeignClient;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.DebitCardPayTool;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.dto.ClearingReqParam;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: preRepay校验
 * @author: wuqingwu
 * @create: 2021/10/18 14:32
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPH040001ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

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

    @Autowired
    private IClearingService clearingService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH040001;

    }

    @Override
    public void destroy() {

    }

    /**
     * preRepay校验
     */
    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getBo();

        try {
            repayApplyBo.getRepaymentBillList().forEach(repaymentBillItem -> {
                List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
                List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(payToolItemList, PayType.DEBIT_CARD);
                String payInstrumentNo = null;
                if(CollectionUtils.isNotEmpty(reservedPayToolList)){
                    payInstrumentNo = calcCardNo(reservedPayToolList.get(0));
                }
                if(CollectionUtils.isEmpty(reservedPayToolList)
                        && !configFunctions.needPreRepayCheck(repaymentBillItem.getAssetBank(),repaymentBillItem.fetchExtInfo().getAssetId(),payToolItemList.stream().map(PayToolItem::getPayType).distinct().collect(Collectors.toList()))) {
                    return;
                }
                if(configFunctions.preRepayChecked(repaymentBillItem.getAssetBank(), repaymentBillItem.fetchExtInfo().getAssetId())){
                    repayRouteByPreRepay(payInstrumentNo, repaymentBillItem,repayApplyBo.getRepayWay(),repayApplyContext.getBizSerial());
                }
            });
        } catch (Exception e) {
            RE_LOG.suppressWarn(e, LogPayLoad.of("preRepay校验发生异常", null));
            return createErrorProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }

    private PreRepayResp repayRouteByPreRepay(String payInstrumentNo, BaseRepaymentBill repaymentBillItem,RepayWay repayWay,String bizSerial) {
        List<StagePlanItem> stagePlanItemList = repaymentBillItem.getStageOrderItemList().stream().map(StageOrderItem::getStagePlanItemList).flatMap(Collection::stream).collect(Collectors.toList());
        return getPreRepayResp(repaymentBillItem, payInstrumentNo, stagePlanItemList, repaymentBillItem.getRepayAmount(), repayWay, bizSerial);
    }


    private PreRepayResp getPreRepayResp(BaseRepaymentBill repaymentBill, String payInstrumentNo, List<StagePlanItem> stagePlanItemList, int remainAmount,RepayWay repayWay,String bizSerial) {
        List<String> stagePlanNoList = stagePlanItemList.stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
        Map<String, List<StagePlanItem>> stageOrderItemMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        PreRepayReq preRepayReq = repaymentBillSplitter.buildPreRepayReq(repaymentBill.getUid(), payInstrumentNo, stagePlanNoList, repaymentBill.getAssetBank(), remainAmount, stageOrderItemMap, repaymentBill.getDeductBillExtInfo(),repayWay);
        //还款视图埋点
        preRepayReq.setRepayLiftToken(bizSerial);
        try {
            return bankGateWayClient.preRepay(preRepayReq);
        } catch (Exception e) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_SUBMIT_ERROR, REUtils.getErrorMsg(e.getMessage()));
        }
    }
    private String calcCardNo(PayToolItem debitCardPay) {
        String cardNo = null;
        if (debitCardPay instanceof DebitCardPayTool) {
            DebitCardPayTool debitCardPayTool = (DebitCardPayTool) debitCardPay;
            cardNo = debitCardPayTool.getPayToolNo();
        }
        return TradeUtils.nvl(cardNo, debitCardPay.getPayInstrumentNo());
    }

}
