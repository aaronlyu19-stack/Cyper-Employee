package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogUtil;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2021-03-11 10:22
 */
@Slf4j
public class AsyncBillRepayTrialService implements Runnable{

    private final Logger logger = LoggerFactory.getLogger(AsyncBillRepayTrialService.class);

    private final RepaymentTrialReqV3 repaymentTrialReqV3;

    private RepaymentTrialRespV3 standResp;

    private RepaymentTrialRespV3 bizFlowResp;

    private RepayTrialBizFlowService repayTrialBizFlowService;

    private BillRepaymentTrialReq billRepaymentTrialReq;

    private final BillRepaymentTrialResp billStandResp;
    private BillRepaymentTrialResp billBizFlowResp;

    private boolean ignoreLog;

    private final Configs configs;

    private String bizSerial = "";

    private List<String> needCheckOrderNos;

    public AsyncBillRepayTrialService(BillRepaymentTrialReq billRepaymentTrialReq, BillRepaymentTrialResp billStandResp
            , RepayTrialBizFlowService repayTrialBizFlowService, Configs configs) {
        this.billRepaymentTrialReq = billRepaymentTrialReq;
        this.billStandResp = billStandResp;
        this.repayTrialBizFlowService = repayTrialBizFlowService;
        this.configs = configs;
        this.repaymentTrialReqV3 = null;
    }

    public AsyncBillRepayTrialService(RepaymentTrialReqV3 req, BillRepaymentTrialResp billStandResp, BillRepaymentTrialResp billBizFlowResp,
                                      Configs configs, String bizSerial) {
        this.repaymentTrialReqV3 = req;
        this.billStandResp = billStandResp;
        this.billBizFlowResp = billBizFlowResp;
        this.configs = configs;
        this.bizSerial = bizSerial;
    }

    @Override
    public void run() {
        billBizFlow();
    }

    private void diffLog(String errMsg) {
        log.warn("bizSerial:{},billBizFlowFail:{},ignoreLog:{}", bizSerial, errMsg, ignoreLog);
        LogUtil.logBase64(logger, true, LogUtil.logKey("billBizFlowFail reqV3", bizSerial), repaymentTrialReqV3);
        LogUtil.logBase64(logger, true, LogUtil.logKey("billBizFlowFail standResp", bizSerial), standResp);
        LogUtil.logBase64(logger, true, LogUtil.logKey("billBizFlowFail bizResp", bizSerial), bizFlowResp);
    }

    private void billDiffLog(String errMsg) {
        log.warn("bizSerial:{},billBizFlowFail:{},ignoreLog:{}", bizSerial, errMsg, ignoreLog);
        LogUtil.logBase64(logger, true, LogUtil.logKey("billBizFlowFail reqV3", bizSerial), billRepaymentTrialReq);
        LogUtil.logBase64(logger, true, LogUtil.logKey("billBizFlowFail standResp", bizSerial), billStandResp);
        LogUtil.logBase64(logger, true, LogUtil.logKey("billBizFlowFail bizResp", bizSerial), billBizFlowResp);
    }

    private void billBizFlow() {
        try {
            BillRepayBizFlowContext context = repayTrialBizFlowService.billRepayTrialContext(billRepaymentTrialReq);
            bizSerial = context.getLogId();
            billBizFlowResp = context.getBillRepaymentTrialResp();
            validBillBizFlowResp(billBizFlowResp, billStandResp);
            logger.info("billBizFlowPass {},  ", bizSerial);
        }catch (Exception e) {
            billDiffLog(e.getMessage());
            logger.warn(e.getMessage(), e);
        }
    }

    public void validBillBizFlowResp(BillRepaymentTrialResp bizFlowResp, BillRepaymentTrialResp standResp) {
        if (standResp.getCouponRepaymentTrialResps().size() != bizFlowResp.getCouponRepaymentTrialResps().size()) {
            billDiffLog(ErrorCode.BIZFLOW_COUPON_DEDUCT_RESP_ERR.getValue());
        }

        for (int i = 0; i < standResp.getCouponRepaymentTrialResps().size(); i++) {
            valid(bizFlowResp.getCouponRepaymentTrialResps().get(i), standResp.getCouponRepaymentTrialResps().get(i), standResp.getCouponRepaymentTrialResps().size());
        }
    }

    private void valid(CouponRepaymentTrialResp bizflow, CouponRepaymentTrialResp stand, int coupSize) {
        if(coupSize >= 2){
            // 由于计算公式修改，用券且存在提前结清订单时，不校验
            boolean containEarlySettle = isContainEarlySettle(stand.getRepaymentTrialRespV3());
            if (containEarlySettle) {
                throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_COUP_SETTLE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_COUP_SETTLE_ERR.getValue());
            }
            //账单制入账试算，如果传两个优惠券，默认排除couponType为NONE的结果，不做对账
            if(Objects.equals(billRepaymentTrialReq.getTrialType(), TrialTypeEnum.BY_AMOUNT) &&
                    Objects.equals(stand.getCoupon().getCouponType(), CouponTypeEnum.NONE)) {
                return;
            }
        }
        this.standResp = stand.getRepaymentTrialRespV3();
        this.bizFlowResp = bizflow.getRepaymentTrialRespV3();
        validBizFlowResp(standResp, bizFlowResp);
    }

    private boolean isContainEarlySettle(RepaymentTrialRespV3 repaymentTrialRespV3) {
        boolean containEarlySettle = false;
        for (Map.Entry<String, RepaymentOrderResult> entry : repaymentTrialRespV3.getOrderResultMap().entrySet()) {
            RepaymentOrderResult repaymentOrderResult = entry.getValue();
            if (EarlySettleTypeEnum.NOT_EARLY_SETTLE != repaymentOrderResult.getEarlySettleType()) {
                containEarlySettle = true;
                break;
            }
        }
        return containEarlySettle;
    }

    public void validBizFlowResp(RepaymentTrialRespV3 oldResp, RepaymentTrialRespV3 bizFlowResp) {
        // 若还款是否已入账，则直接终止退出
        int oldAmt = AsyncOrderRepayTrialService.getPreLeftAmtByResp(oldResp);
        int bizAmt = AsyncOrderRepayTrialService.getPreLeftAmtByResp(bizFlowResp);
        if (oldAmt != bizAmt) {
            ignoreLog = true;
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_PLAN_PRINCAL_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_PLAN_PRINCAL_ERR.getValue());
        }
        // 已排除用券提前结清场景和已入账场景

        // 多订单且包含提前结清还款时，由于入账顺序不同，只校验odsResp和bizFlowResp中都结清都订单明细
        boolean checkAllDetail = !(oldResp.getOrderResultMap().size() > 1 && isContainEarlySettle(oldResp));
        // 需要check明细的订单列表
        needCheckOrderNos = getCheckOrderNos(oldResp, bizFlowResp, checkAllDetail);

        if (checkAllDetail) {
            if(oldResp.getOrderResultMap().size() != bizFlowResp.getOrderResultMap().size()){
                diffLog(ErrorCode.BIZFLOW_ORDER_RESP_SIZE_ERR.getValue());
            }
        }

        if (oldResp.getRepaymentDetailByDeducts().size() != bizFlowResp.getRepaymentDetailByDeducts().size()) {
            diffLog(ErrorCode.BIZFLOW_DEDUCT_RESP_ERR.getValue());
        }

        //扣款单总入账金额验证
        Integer oldDeductRepayAmount = oldResp.getRepaymentDetailByDeducts().stream()
                .map(RepaymentDetailByDeduct::getRepaymentOrderInfos)
                .flatMap(Collection::stream)
                .map(IncomeOrderTrialFeign::getRepayAmount)
                .reduce(0,Integer::sum);
        Integer bizDeductRepayAmount = bizFlowResp.getRepaymentDetailByDeducts().stream()
                .map(RepaymentDetailByDeduct::getRepaymentOrderInfos)
                .flatMap(Collection::stream)
                .map(IncomeOrderTrialFeign::getRepayAmount)
                .reduce(0,Integer::sum);
        if(amountError(oldDeductRepayAmount, bizDeductRepayAmount)) {
            diffLog( ErrorCode.BIZFLOW_DEDUCT_SUM_REPAY_AMOUNR_ERR.getValue());
        }

        //订单结果总入账金额验证
        Integer oldOrderRepayAmount = oldResp.getOrderResultMap().values().stream().map(RepaymentOrderResult::getRepayAmount).reduce(0,Integer::sum);
        Integer bizOrderRepayAmount = bizFlowResp.getOrderResultMap().values().stream().map(RepaymentOrderResult::getRepayAmount).reduce(0,Integer::sum);
        if(amountError(oldOrderRepayAmount, bizOrderRepayAmount)) {
            diffLog( ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNR_ERR.getValue());
        }

        for (int i = 0; i < oldResp.getRepaymentDetailByDeducts().size(); i ++) {
            boolean single = oldResp.getRepaymentDetailByDeducts().size() == 1;
            boolean flag = ignoreLog;
            if (!single) {
                ignoreLog = true;
            }
            validDeductDetail(bizFlowResp.getRepaymentDetailByDeducts().get(i), oldResp.getRepaymentDetailByDeducts().get(i), single, checkAllDetail);
            validSumDeductDetail(bizFlowResp.getRepaymentDetailByDeducts().get(i), oldResp.getRepaymentDetailByDeducts().get(i), single);
            ignoreLog = flag;
        }

        oldResp.getOrderResultMap().forEach((key, standOrderResult) -> {
            RepaymentOrderResult bizFlowOrderResult = bizFlowResp.getOrderResultMap().get(key);
            if(bizFlowOrderResult == null) {
                return;
            }
            if (needCheckOrderNos.contains(key)) {
                //明细结果校验
                validOrderResult(standOrderResult, bizFlowOrderResult, this.standResp);
                //汇总结果校验
                validSumOrderResult(standOrderResult, bizFlowOrderResult);
            }
        });
    }

    private List<String> getCheckOrderNos(RepaymentTrialRespV3 oldResp, RepaymentTrialRespV3 bizFlowResp, boolean checkAllDetail) {
        List<String> needCheckOrderNos = Lists.newArrayList();

        if (checkAllDetail) {
            needCheckOrderNos.addAll(new ArrayList<>(oldResp.getOrderResultMap().keySet()));
        } else {
            for (Map.Entry<String, RepaymentOrderResult> entry : oldResp.getOrderResultMap().entrySet()) {
                String orderNo = entry.getKey();
                RepaymentOrderResult oldOrderResult = entry.getValue();
                RepaymentOrderResult bizOrderFlowResult = bizFlowResp.getOrderResultMap().get(orderNo);
                boolean standAllPlanPayOff = isAllPlanPayOff(oldOrderResult);
                boolean bizFlowAllPlanPayOff = isAllPlanPayOff(bizOrderFlowResult);
                if (standAllPlanPayOff && bizFlowAllPlanPayOff) {
                    needCheckOrderNos.add(orderNo);
                }
            }
        }
        return needCheckOrderNos;
    }

    private boolean isAllPlanPayOff(RepaymentOrderResult oldOrderResult) {
        boolean allPlanPayOff = false;

        for (RepaymentPlanResult repaymentPlanResult : oldOrderResult.getRepaymentPlanResults()) {
            allPlanPayOff = repaymentPlanResult.getLeftAmount() != 0;
        }
        return allPlanPayOff;
    }

    private void validOrderResult(RepaymentOrderResult standOrderResult, RepaymentOrderResult bizFlowOrderResult,RepaymentTrialRespV3 oldResp) {

        //订单汇总结清类型校验
        if(!standOrderResult.getEarlySettleType().equals(bizFlowOrderResult.getEarlySettleType())) {
            LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:orderNo:"+standOrderResult.getOrderNo(), bizSerial), standOrderResult, bizFlowOrderResult);
            mulitEpOrderEarlySettleError(this.standResp);
            diffLog(ErrorCode.BIZFLOW_ORDER_SETTLE_TYPE_ERR.getValue());
        }

        //订单汇总优惠券金额校验
        if(amountError(standOrderResult.getCouponReduceValue(),bizFlowOrderResult.getCouponReduceValue())) {
            LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:orderNo:"+standOrderResult.getOrderNo(), bizSerial), standOrderResult, bizFlowOrderResult);
            diffLog(ErrorCode.BIZFLOW_ORDER_COUPON_AMT_ERR.getValue());
        }

        //订单汇总信息校验
        if(amountError(standOrderResult.getRepayAmount(),bizFlowOrderResult.getRepayAmount())
                || standOrderResult.getRepaymentPlanResults().size() != bizFlowOrderResult.getRepaymentPlanResults().size()) {

            LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:orderNo:"+standOrderResult.getOrderNo(), bizSerial), standOrderResult, bizFlowOrderResult);
            diffLog(ErrorCode.BIZFLOW_ORDER_RESP_ERR.getValue());
        }

        for(int i = 0; i < standOrderResult.getRepaymentPlanResults().size(); i ++) {
            RepaymentPlanResult standPlanResult = standOrderResult.getRepaymentPlanResults().get(i);
            RepaymentPlanResult bizFlowPlanResult = bizFlowOrderResult.getRepaymentPlanResults().get(i);

            //排除sparkling获取已入账之后的订单信息
            AdjustAmountInfoBo standPrinAmount = standPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL);
            AdjustAmountInfoBo bizFlowPrinAmount = bizFlowPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL);
            if(standPrinAmount !=null && bizFlowPrinAmount !=null
                    && (amountError(standPrinAmount.getPreLeftValue() ,bizFlowPrinAmount.getPreLeftValue())
                    || amountError(standPrinAmount.getPostLeftValue() ,bizFlowPrinAmount.getPostLeftValue())
                    || amountError(standPrinAmount.getChangeValue() ,bizFlowPrinAmount.getChangeValue())
                    || amountError(standPrinAmount.getChangeLeftValue() ,bizFlowPrinAmount.getChangeLeftValue())
                    || amountError(standPrinAmount.getRepayCouponDownValue() ,bizFlowPrinAmount.getRepayCouponDownValue())
                    || amountError(standPrinAmount.getReduceValue(),bizFlowPrinAmount.getReduceValue())
                    || amountError(standPrinAmount.getRepayValue() ,bizFlowPrinAmount.getRepayValue()))) {

                int difValue = Math.abs(bizFlowPrinAmount.getPreLeftValue() - standPrinAmount.getPreLeftValue());
                if(difValue == standPrinAmount.getRepayValue()){
                    diffLog(ErrorCode.BIZFLOW_ORDER_PLAN_PRINCAL_ERR.getValue());
                }
                mulitEpOrderEarlySettleError(oldResp);
                diffLog(ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getValue());
            }

            AdjustAmountInfoBo standSettleAmount = standPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.EARLY_SETTLE_FEE);
            AdjustAmountInfoBo bizFlowSettleAmount = bizFlowPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.EARLY_SETTLE_FEE);
            if(standSettleAmount !=null && bizFlowSettleAmount !=null
                    && (amountError(standSettleAmount.getChangeValue() ,bizFlowSettleAmount.getChangeValue())
                    || amountError(standSettleAmount.getChangeLeftValue() ,bizFlowSettleAmount.getChangeLeftValue())
                    || amountError(standSettleAmount.getRepayCouponDownValue() ,bizFlowSettleAmount.getRepayCouponDownValue())
                    || amountError(standSettleAmount.getReduceValue(),bizFlowSettleAmount.getReduceValue())
                    || amountError(standSettleAmount.getRepayValue() ,bizFlowSettleAmount.getRepayValue()))) {

                int difValue = Math.abs(standSettleAmount.getRepayValue() - bizFlowSettleAmount.getRepayValue());
                if(difValue > configs.getSparklingConfigs().getRepayGap()){
                    LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:RepaymentPlanResults:EARLY_SETTLE_FEE:difValue:"+difValue+",stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standPlanResult, bizFlowPlanResult);
                } else {
                    LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:RepaymentPlanResults:Component:EARLY_SETTLE_FEE,stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
                }

//                coupEarlySettleError(standOrderResult);
                mulitEpOrderEarlySettleError(oldResp);
                diffLog(ErrorCode.BIZFLOW_ORDER_PLAN_SETTLE_ERR.getValue());
            }

            if(!standPlanResult.getStagePlanNo().equals(bizFlowPlanResult.getStagePlanNo())
                    || amountError(standPlanResult.getRepayAmount(),bizFlowPlanResult.getRepayAmount())
                    || !standPlanResult.getPlanStatus().equals(bizFlowPlanResult.getPlanStatus())
                    || standPlanResult.getAdjustAmountInfoBo().size() != bizFlowPlanResult.getAdjustAmountInfoBo().size()) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:RepaymentPlanResults:stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);

//                coupEarlySettleError(standOrderResult);
                mulitEpOrderEarlySettleError(oldResp);
                diffLog(ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getValue());
            }

            //校验具体的成分
            for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : standPlanResult.getAdjustAmountInfoBo().entrySet()) {
                ComponentsEnum component = entry.getKey();
                if (!component.equals(ComponentsEnum.AMOUNT)) {
                    AdjustAmountInfoBo standComponent = standPlanResult.getAdjustAmountInfoBo().get(component);
                    AdjustAmountInfoBo bizFlowComponent = bizFlowPlanResult.getAdjustAmountInfoBo().get(component);

                    if(standComponent == null || bizFlowComponent == null){
                        LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:RepaymentPlanResults:Component:"+component+",stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
//                        coupEarlySettleError(standOrderResult);
                        mulitEpOrderEarlySettleError(oldResp);
                        diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_DEDACT_ERR.getValue());
                    }
                    if(amountError(standComponent.getChangeValue(),bizFlowComponent.getChangeValue())
                            || amountError(standComponent.getChangeLeftValue(),bizFlowComponent.getChangeLeftValue())
                            || amountError(standComponent.getChangeLeftValue(),bizFlowComponent.getChangeLeftValue())
                            || amountError(standComponent.getRepayCouponDownValue(),bizFlowComponent.getRepayCouponDownValue())
                            || amountError(standComponent.getReduceValue(),bizFlowComponent.getReduceValue())
                            || amountError(standComponent.getRepayValue(),bizFlowComponent.getRepayValue())) {

                        LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:RepaymentPlanResults:Component:"+component+",stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
//                        coupEarlySettleError(standOrderResult);
                        mulitEpOrderEarlySettleError(oldResp);
                        diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getValue());
                    }
                }
            }

        }
    }

    private void validDeductDetail(RepaymentDetailByDeduct bizFlowDetail, RepaymentDetailByDeduct standDetail, boolean single, boolean checkAllDetail) {
        if (amountError(standDetail.getCouponUseAmount(), bizFlowDetail.getCouponUseAmount())) {
            diffLog(ErrorCode.BIZFLOW_DEDUCT_DETAIL_COUPON_AMT_ERR.getValue());
        }

        //扣款单类型校验
        if ((standDetail.getType() != null && !standDetail.getType().equals(bizFlowDetail.getType()))) {
            diffLog(ErrorCode.BIZFLOW_DEDUCT_DETAIL_TYPE_ERR.getValue());
        }

        //试算订单量校验
        if (checkAllDetail && standDetail.getRepaymentOrderInfos().size() != bizFlowDetail.getRepaymentOrderInfos().size()) {
            diffLog(ErrorCode.BIZFLOW_DEDUCT_DETAIL_ORDER_COUNT_ERR.getValue());
        }

        Map<String, IncomeOrderTrialFeign> orderMap = bizFlowDetail.getRepaymentOrderInfos()
                .stream()
                .collect(Collectors.toMap(IncomeOrderTrialFeign::getBillNo, Function.identity()));

        for (int i = 0; i < standDetail.getRepaymentOrderInfos().size(); i++) {
            IncomeOrderTrialFeign standOrder = standDetail.getRepaymentOrderInfos().get(i);
            validDeductOrder(orderMap.get(standOrder.getBillNo()), standOrder, single);
        }
    }


    /**
     * 订单结果汇总验证
     * @param standOrderResult
     * @param bizFlowOrderResult
     */
    private void validSumOrderResult(RepaymentOrderResult standOrderResult, RepaymentOrderResult bizFlowOrderResult) {

        for(int i = 0; i < standOrderResult.getRepaymentPlanResults().size(); i ++) {
            RepaymentPlanResult standPlanResult = standOrderResult.getRepaymentPlanResults().get(i);
            RepaymentPlanResult bizFlowPlanResult = bizFlowOrderResult.getRepaymentPlanResults().get(i);

            if(!standPlanResult.getStagePlanNo().equals(bizFlowPlanResult.getStagePlanNo())
                    || amountError(standPlanResult.getAmount(),bizFlowPlanResult.getAmount())
                    || amountError(standPlanResult.getLeftAmount(),bizFlowPlanResult.getLeftAmount())) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult.SUM:RepaymentPlanResults:stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
                diffLog(ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNT_ERR.getValue());
            }

            AdjustAmountInfoBo standAmount = standPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);
            AdjustAmountInfoBo bizFlowAmount = bizFlowPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);

            if(amountError(standAmount.getChangeValue() ,bizFlowAmount.getChangeValue())
                    || amountError(standAmount.getChangeLeftValue() ,bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getRepayCouponDownValue() ,bizFlowAmount.getRepayCouponDownValue())
                    || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
                    || amountError(standAmount.getRepayValue() ,bizFlowAmount.getRepayValue())) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult.SUM:RepaymentPlanResults:Component:AMOUNT,stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
                diffLog(ErrorCode.BIZFLOW_ORDER_SUM_PLAN_COMP_ERR.getValue());
            }
        }
    }

    /**
     * 扣款单明细汇总验证
     * @param bizFlowDetail
     * @param standDetail
     * @param single
     */
    private void validSumDeductDetail(RepaymentDetailByDeduct bizFlowDetail, RepaymentDetailByDeduct standDetail,boolean single) {
        Map<String, IncomeOrderTrialFeign> orderMap = bizFlowDetail.getRepaymentOrderInfos()
                .stream()
                .collect(Collectors.toMap(IncomeOrderTrialFeign::getBillNo, Function.identity()));

        for (int i = 0; i < standDetail.getRepaymentOrderInfos().size(); i ++) {
            IncomeOrderTrialFeign standOrder = standDetail.getRepaymentOrderInfos().get(i);
            validSumDeductOrder(orderMap.get(standOrder.getBillNo()), standOrder,single);
        }
    }

    private void validDeductOrder(IncomeOrderTrialFeign bizFlowOrder, IncomeOrderTrialFeign standOrder,boolean single) {
        if (!needCheckOrderNos.contains(standOrder.getBillNo())) {
            return;
        }
        if (!standOrder.getBillNo().equals(bizFlowOrder.getBillNo())
                || amountError(standOrder.getRepayAmount(),bizFlowOrder.getRepayAmount())) {

            LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder:orderNo:"+standOrder.getBillNo(), bizSerial), standOrder, bizFlowOrder);
            diffLog(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
        }
        if(single) {
            if(amountError(standOrder.getEarlySettleAmount(),bizFlowOrder.getEarlySettleAmount())) {
                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder:earlySettleAmount:orderNo:"+standOrder.getBillNo(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_ORDER_EARLY_SETTLE_ERR.getValue());
            }
        }

        for (int i = 0; i < standOrder.getIncomePlanTrialList().size(); i ++) {
            IncomePlanTrialFeign standPlan = standOrder.getIncomePlanTrialList().get(i);
            IncomePlanTrialFeign bizFlowPlan = bizFlowOrder.getIncomePlanTrialList().stream()
                    .filter(it->it.getTermId().equals(standPlan.getTermId())).findFirst().orElse(null);
            if(single && bizFlowPlan == null){
                diffLog(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
            }
            if(bizFlowPlan == null){
                continue;
            }

            if (!standPlan.getTermId().equals(bizFlowPlan.getTermId())
                    || amountError(standPlan.getRepayAmount(),bizFlowPlan.getRepayAmount())) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder:incomePlanTrialList:stagePlanNo:"+standPlan.getTermId(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_ERR.getValue());
            }

            if(single) {
                //校验具体的成分
                for (Map.Entry<String, AdjustAmountInfoBoFeign> entry : standPlan.getAdjustAmountInfoMap().entrySet()) {
                    String component = entry.getKey();
                    if (!component.equals(ComponentsEnum.AMOUNT.name())) {
                        AdjustAmountInfoBoFeign standAmount = standPlan.getAdjustAmountInfoMap().get(component);
                        if(standAmount != null) {
                            validateSingleComponent(standPlan.getAdjustAmountInfoMap().get(component),
                                    bizFlowPlan.getAdjustAmountInfoMap().get(component), standPlan.getTermId(), component, standOrder, bizFlowOrder);
                        }
                    }
                }
            }
        }
    }


    private void validSumDeductOrder(IncomeOrderTrialFeign bizFlowOrder, IncomeOrderTrialFeign standOrder,boolean single) {
        if (!needCheckOrderNos.contains(standOrder.getBillNo())) {
            return;
        }
        if(single) {
            if (!standOrder.getBillNo().equals(bizFlowOrder.getBillNo())
                || amountError(standOrder.getAmount(),bizFlowOrder.getAmount())
                || amountError(standOrder.getLeftAmount(),bizFlowOrder.getLeftAmount())) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder.SUM:orderNo:"+standOrder.getBillNo(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_SUM_ORDER_ERR.getValue());
            }
        }

        for (int i = 0; i < standOrder.getIncomePlanTrialList().size(); i ++) {
            IncomePlanTrialFeign standPlan = standOrder.getIncomePlanTrialList().get(i);
            IncomePlanTrialFeign bizFlowPlan = bizFlowOrder.getIncomePlanTrialList().stream()
                .filter(it->it.getTermId().equals(standPlan.getTermId())).findFirst().orElse(null);
            if(bizFlowPlan == null){
                continue;
            }

            if (!standPlan.getTermId().equals(bizFlowPlan.getTermId())
                    || amountError(standPlan.getAmount(),bizFlowPlan.getAmount())
                    || amountError(standPlan.getLeftAmount(),bizFlowPlan.getLeftAmount())) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder.SUM:incomePlanTrialList:stagePlanNo:"+standPlan.getTermId(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_ERR.getValue());
            }

            AdjustAmountInfoBoFeign standAmount = standPlan.getAdjustAmountInfoMap().get(ComponentsEnum.AMOUNT.name());
            AdjustAmountInfoBoFeign bizFlowAmount = bizFlowPlan.getAdjustAmountInfoMap().get(ComponentsEnum.AMOUNT.name());
            if(amountError(standAmount.getChangeValue(),bizFlowAmount.getChangeValue())
                    || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getRepayCouponDownValue(),bizFlowAmount.getRepayCouponDownValue())
                    || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
                    || amountError(standAmount.getRepayValue(),bizFlowAmount.getRepayValue())) {
                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder.SUM:incomePlanTrialList:stagePlanNo:"+standPlan.getTermId(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_COMP_ERR.getValue());
            }
        }
    }

    private void validateSingleComponent(AdjustAmountInfoBoFeign standAmount,AdjustAmountInfoBoFeign bizFlowAmount,String stagePlanNo,
                                         String component,IncomeOrderTrialFeign standOrder,IncomeOrderTrialFeign bizFlowOrder){

        if(amountError(standAmount.getChangeValue(),bizFlowAmount.getChangeValue())
            || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
            || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
            || amountError(standAmount.getRepayCouponDownValue(),bizFlowAmount.getRepayCouponDownValue())
            || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
            || amountError(standAmount.getRepayValue(),bizFlowAmount.getRepayValue())) {

            int difValue = Math.abs(standAmount.getRepayValue() - bizFlowAmount.getRepayValue());
            if(component.equals(ComponentsEnum.EARLY_SETTLE_FEE.name()) && difValue > configs.getSparklingConfigs().getRepayGap()){
                LogUtil.logBase64(logger, true, LogUtil.logKey("validateSingleComponent:EARLY_SETTLE_FEE:difValue:"+difValue+",stagePlanNo:"+stagePlanNo, bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_SETTLE_ERR.getValue());
            } else {
                LogUtil.logBase64(logger, true, LogUtil.logKey("validateSingleComponent:Component:"+component+",stagePlanNo:"+stagePlanNo, bizSerial), standOrder, bizFlowOrder);
            }
            diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getValue());
        }
    }

    private  boolean amountError(int left,int right){
        return Math.abs(left - right) > configs.getSparklingConfigs().getRepayGap();
    }

    /**
     * 优惠券提前结清场景
     * @param standOrderResult
     * @return
     */
    @Deprecated
    private void coupEarlySettleError(RepaymentOrderResult standOrderResult) {
        if(standOrderResult.getCouponReduceValue() > 0
                && Objects.equals(EarlySettleTypeEnum.ALL_EARLY_SETTLE,standOrderResult.getEarlySettleType())){
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_COUP_SETTLE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_COUP_SETTLE_ERR.getValue());
        }
    }

    /**
     * 多还享花提前结清场景
     * @param oldResp
     */
    private void mulitEpOrderEarlySettleError(RepaymentTrialRespV3 oldResp){
        long epSize = oldResp.getOrderResultMap().keySet().stream().filter(f->f.startsWith("EP") || f.startsWith("FP")).count();
        if(epSize > 1 ){
            // 非还享花入口
            // 订单个数不一致，且 EP、FP订单数量大于1
            // 走分期制接口还还享花，多订单提前结清，顺序不一致，导致还款订单个数不一致
            // 为啥要加 !isBill 判断
            // TODO
            diffLog(ErrorCode.BIZFLOW_ORDER_RESP_EP_SIZE_ERR.getValue());
        }
    }
}
