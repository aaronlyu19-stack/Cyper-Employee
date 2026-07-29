package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.DebitCardPayTool;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.factory.HeavyRepayRunnableFactory;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.standingbook.common.utils.CollectUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @description: preRepay校验
 * @author: wuqingwu
 * @create: 2023/09/04 10:56
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140010)
public class RepayApplyBizFlowPH140010ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;
    @Autowired
    private HeavyRepayRunnableFactory heavyRepayRunnableFactory;
    @Autowired
    private ThreadPoolTaskExecutor heavyAssetSyncExecutor;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140010;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(payToolItemList, PayType.DEBIT_CARD);
        List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();
        String cardNo = calcCardNo(reservedPayToolList);
        try {
            //只有单还款单
            if(repaymentBillList.size() == 1){
                BaseRepaymentBill repaymentBillItem = repaymentBillList.get(0);
                if(CollectionUtils.isEmpty(reservedPayToolList)
                        && !configFunctions.needPreRepayCheck(repaymentBillItem.getAssetBank(),repaymentBillItem.fetchExtInfo().getAssetId(),payToolItemList.stream().map(PayToolItem::getPayType).distinct().collect(Collectors.toList()))) {
                    return createSuccessProcessResult();
                }
                repayRouteByPreRepay(cardNo,repaymentBillItem,repayApplyBo.getRepayWay(),repayContext.getBizSerial());
                return createSuccessProcessResult();
            }
            //多还款单并行执行
            CopyOnWriteArrayList<BaseRepaymentBill> baseRepaymentBillList = new CopyOnWriteArrayList<>(repaymentBillList);
            CopyOnWriteArrayList<String> errorMsgList = new CopyOnWriteArrayList<>();
            CountDownLatch countDownLatch = new CountDownLatch(repaymentBillList.size());
            baseRepaymentBillList.stream().forEach(item -> {
                heavyAssetSyncExecutor.execute(heavyRepayRunnableFactory.getCheckPreRepayTask(item, cardNo, errorMsgList, countDownLatch,repayApplyBo.getRepayWay(),repayApplyBo.getBizSerial()));
            });
            boolean await = countDownLatch.await(configs.getHeavyRepaySynWaitMilliSeconds(), TimeUnit.MILLISECONDS);
            if (countDownLatch.getCount() > 0) {
                return createErrorProcessResult(String.format(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR.getMsg(),"资方preRepay校验超时"));
            }
            if(CollectUtils.isNotEmpty(baseRepaymentBillList.stream().filter(BaseRepaymentBill::getHeavyAssetFailedflag).collect(Collectors.toList()))){
                return createErrorProcessResult(buildMsg(errorMsgList));
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            RE_LOG.suppressWarn(e, LogPayLoad.of("preRepay校验发生异常", null));
            return createErrorProcessResult(e.getMessage());
        }
    }

    private String calcCardNo(List<PayToolItem> reservedPayToolList) {
        if(CollectionUtils.isEmpty(reservedPayToolList)){
            return null;
        }
        String cardNo = null;
        PayToolItem debitCardPay = reservedPayToolList.get(0);
        if (debitCardPay instanceof DebitCardPayTool) {
            DebitCardPayTool debitCardPayTool = (DebitCardPayTool) debitCardPay;
            cardNo = debitCardPayTool.getPayToolNo();
        }
        return TradeUtils.nvl(cardNo, debitCardPay.getPayInstrumentNo());
    }


    private PreRepayResp repayRouteByPreRepay(String payInstrumentNo, BaseRepaymentBill repaymentBillItem, RepayWay repayWay, String bizSerial) {
        if(!configFunctions.preRepayCheckGray(repayWay,repaymentBillItem.getAssetBank().name(),repaymentBillItem.getAssetId(),repaymentBillItem.getUid())){
            return null;
        }
        List<StagePlanItem> stagePlanItemList = repaymentBillItem.getStageOrderItemList().stream().map(StageOrderItem::getStagePlanItemList).flatMap(Collection::stream).collect(Collectors.toList());
        //协商还款订单不进行preRepay校验
        if(stagePlanItemList.stream().anyMatch(item -> BooleanUtils.isTrue(item.getNegotiateOrder()))){
            return null;
        }
        return getPreRepayResp(repaymentBillItem, payInstrumentNo, stagePlanItemList, repaymentBillItem.getRepayAmount(), repayWay, bizSerial);
    }


    private PreRepayResp getPreRepayResp(BaseRepaymentBill repaymentBill, String payInstrumentNo, List<StagePlanItem> stagePlanItemList, int remainAmount,RepayWay repayWay,String bizSerial) {
        List<String> stagePlanNoList = stagePlanItemList.stream().filter(item -> item.getAmount() != null && item.getAmount() > 0).map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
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


    private String buildMsg(CopyOnWriteArrayList<String> errorMsgList) {
        if(CollectionUtils.isEmpty(errorMsgList)){
            return "资方preRepay校验异常";
        }
        return String.join(",", errorMsgList);
    }
}
