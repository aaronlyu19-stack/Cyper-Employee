package cn.caijiajia.repayengine.service.repay.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.msg.PaymentDeductResultMsg;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.IRepayApplyBizFlowService;
import cn.caijiajia.repayengine.service.repay.IRepayApplySubmitService;
import cn.caijiajia.repayengine.service.repay.IRepayCompatibleService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitOutput;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @desc：TODO @date：2019-08-02 14:32
 * @author：lujie
 */
@Service("repayApplyBizFlowService")
@Slf4j
public class RepayApplyBizFlowServiceImpl implements IRepayApplyBizFlowService {

    @Autowired
    protected BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    protected BizFlowClient bizFlowClient;
    @Autowired
    private IRepayApplySubmitService repayApplySubmitService;
    @Autowired
    private IRepayCompatibleService repayCompatibleService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    /**
     * 还款申请提交，返回同步结果
     *
     * @param req
     */
    @Override
    public RepayApplySubmitResp repayApply(RepayApplySubmitReq req) {
        //添加还款视图埋点
        HashMap<String, String> bizDataMap = Maps.newHashMap();
        if(RepayType.isByAmount(req.getRepayType())){
            bizDataMap.put(Constant.ASSET_TYPE, Constant.ENJOY_PAY);
        } else {
            bizDataMap.put(Constant.ASSET_TYPE, req.getExtInfoMap().get(Constant.ASSET_TYPE));
        }
        repayFlowTraceProxy.dealRepayApply(FlowTraceBo.builder().uid(req.getUid()).repayLifeToken(req.getBizSerial()).bizDataMap(bizDataMap).build());
        // 请求对象-两者同一作用和意义，兼容需要
        RepayApplySubmitInput input = repayCompatibleService.buildRepayApplyInputFromReq(req);
        RepayApplyReq repayApplyReq = repayCompatibleService.buildRepayApplyReqFromReq(req);
        // 响应对象-两者同一作用和意义，兼容需要
        RepayApplyResp repayApplyResp;
        RepayApplySubmitOutput output;
        switch (input.getGrayVersion()) {
            case Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V4_0_0:
                output = repayApplySubmitService.heavyAssetV4RepayApplyBizFlow(BizFlowConstants.BIZFLOW_HEAVY_V4_0_0_APPLY ,req);
                return repayCompatibleService.buildRepayApplySubmitRespFromOut(output);
            case Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_ORDER_V3_0_0:
                output = repayApplySubmitService.heavyAssetOrderRepayApplyBizFlow(Constant.REPAYENGINE_REPAYAPPLY_HEAVY_ASSET_VR3_0_0, input, req);
                return repayCompatibleService.buildRepayApplySubmitRespFromOut(output);
            case Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V3_0_1:
                output = repayApplySubmitService.heavyAssetRepayApplyBizFlow(Constant.REPAYENGINE_REPAYAPPLY_HEAVY_ASSET_VH3_0_1, input, req);
                return repayCompatibleService.buildRepayApplySubmitRespFromOut(output);
            case Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V3_1_0:
                output = repayApplySubmitService.heavyAssetRepayApplyBizFlow310(input, req);
                return repayCompatibleService.buildRepayApplySubmitRespFromOut(output);
            case Constant.REPAYENGINE_APPLY_SUBMIT_LIGHTASSET_V3_1_0:
                output = repayApplySubmitService.lightAssetRepayApplyBizFlow(Constant.REPAYENGINE_REPAYAPPLY_LIGHT_ASSET_VL3_1_0, input, req);
                return repayCompatibleService.buildRepayApplySubmitRespFromOut(output);
            case Constant.REPAYENGINE_APPLY_SUBMIT_LIGHTASSET_V3_2_0:
                output = repayApplySubmitService.lightAssetSyncRepayBizFlow(input, req);
                return repayCompatibleService.buildRepayApplySubmitRespFromOut(output);
            case Constant.REPAYENGINE_APPLY_SUBMIT_ENJOYPAY_V3_3_0:
                repayApplyResp = repayApplySubmitService.repayApplyByBizFlow(Constant.REPAYENGINE_REPAYAPPLY_ENJOYPAY_VE3_3_0, repayApplyReq);
                return repayCompatibleService.buildResponseFromRepayApplyResp(repayApplyResp);
            default:
                throw REExceptionUtils.newServerException(ErrorCode.ERROR, "未找到还款流程,请联系客服");
        }
    }

    @Override
    public RepayTrialResp repayTrial(RepayTrialReq req) {

        RepayTrialContext repayTrialContext =
                RepayTrialContext.builder().req(req).bo(RepayTrialBo.builder().build()).uid(req.getUid()).bizSerial(req.getBizSerial()).build();

        Map<String, Object> facts = new HashMap<>();
        facts.put("apiName", "/repay_trial/v2.0.0");

        //新流程
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_REPAY_TRIAL_APPLY))
                .bizSerial(req.getBizSerial())
                .facts(facts)
                .build();
        BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
            return repayTrialContext;
        }).getBizflowResp();


        if (BizFlowStatus.ERROR.equals(bizflowResp.getResult())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_ERROR, repayApplyService.mappingRepayResultDesc(bizflowResp.getMessage()));
        }
        RepayTrialResp repayTrialResp = ((RepayTrialContext) bizflowResp.getRequestParam()).getResp();
        repayTrialResp.setRepayTrialPlanListComponentMap(null);
        refreshTotalAmt(repayTrialResp);
        return repayTrialResp;

    }

    private void refreshTotalAmt(RepayTrialResp repayTrialResp) {
        Map<String, List<RepayTrialResp.StageRepayTrial>> byOrderNoMap = repayTrialResp.getPlanRepayTrialList().stream()
                .filter(item -> StringUtils.isNotBlank(item.getStageOrderNo())).collect(Collectors.groupingBy(RepayTrialResp.StageRepayTrial::getStageOrderNo));
        repayTrialResp.getOrderRepayTrialList().stream().filter(item -> StringUtils.isNotBlank(item.getStageOrderNo()))
                .forEach(orderRepayTrial -> {
                    List<RepayTrialResp.StageRepayTrial> stageRepayTrialList = byOrderNoMap.get(orderRepayTrial.getStageOrderNo());
                    if(CollectionUtils.isNotEmpty(stageRepayTrialList)){
                        orderRepayTrial.setRealTotPrincipal(stageRepayTrialList.stream().filter(item -> item.getPrincipal() != null).mapToInt(RepayTrialResp.StageRepayTrial::getPrincipal).sum());
                        orderRepayTrial.setRealTotFee(stageRepayTrialList.stream().filter(item -> item.getFee() != null).mapToInt(RepayTrialResp.StageRepayTrial::getFee).sum());
                        orderRepayTrial.setRealTotWarrantyFee(stageRepayTrialList.stream().filter(item -> item.getWarrantyFee() != null).mapToInt(RepayTrialResp.StageRepayTrial::getWarrantyFee).sum());
                        orderRepayTrial.setRealTotLateFee(stageRepayTrialList.stream().filter(item -> item.getLateFee() != null).mapToInt(RepayTrialResp.StageRepayTrial::getLateFee).sum());
                        orderRepayTrial.setRealTotInterest(stageRepayTrialList.stream().filter(item -> item.getInterest() != null).mapToInt(RepayTrialResp.StageRepayTrial::getInterest).sum());
                        orderRepayTrial.setRealTotEarlySettleFee(stageRepayTrialList.stream().filter(item -> item.getEarlySettleFee() != null).mapToInt(RepayTrialResp.StageRepayTrial::getEarlySettleFee).sum());
                    }
                });
        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = repayTrialResp.getOrderRepayTrialList();

        repayTrialResp.setRepayTotPrincipal(orderRepayTrialList.stream().filter(item -> item.getRealTotPrincipal() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotPrincipal).sum());
        repayTrialResp.setRepayTotFee(orderRepayTrialList.stream().filter(item -> item.getRealTotFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotFee).sum());
        repayTrialResp.setRepayTotWarrantyFee(orderRepayTrialList.stream().filter(item -> item.getRealTotWarrantyFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotWarrantyFee).sum());
        repayTrialResp.setRepayTotEarlySettleFee(orderRepayTrialList.stream().filter(item -> item.getRealTotEarlySettleFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotEarlySettleFee).sum());
        repayTrialResp.setRepayTotLateFee(orderRepayTrialList.stream().filter(item -> item.getRealTotLateFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotLateFee).sum());
        repayTrialResp.setRepayTotInterest(orderRepayTrialList.stream().filter(item -> item.getRealTotInterest() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotInterest).sum());
    }

    @Override
    public void restoreBizFlow(PaymentDeductResultMsg paymentDeductResultMsg) {
        BizFlowReq executeReq = buildReq(paymentDeductResultMsg);
        if (executeReq == null || StringUtils.isBlank(executeReq.getBizSerial()) || StringUtils.isBlank(executeReq.getBizKey())){
            return;
        }
        try {
            executeReq.setIgnoreNextHandleTime(true);
            bizFlowClient.runBizFlow(executeReq);
        }catch (RuntimeException e){
            log.warn("结束扣款结果消息拉起流程异常:"+e.getMessage());
        }
    }

    /**
     * 决策出需要拉起的流程。忽略轻资产
     * @param paymentDeductResultMsg
     * @return
     */
    private BizFlowReq buildReq(PaymentDeductResultMsg paymentDeductResultMsg) {
        DeductBill deductBill = deductBillService.getByDeductBillNo(paymentDeductResultMsg.getBizSerial());
        if(deductBill == null || !DeductStatus.DEDUCTING.name().equals(deductBill.getDeductStatus().name())){
            return null;
        }
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(deductBill.getRepayApplyNo(), false);
        //还享花流程
        if(RepayType.isByAmount(repayApply.getRepayType())){
            if(configFunctions.checkNewHeavyRepayGray(RepayCategory.BILL.name(),repayApply.getUid())){
                return BizFlowReq.builder().bizSerial(repayApply.getBizSerial()).bizKey(BizFlowConstants.BIZFLOW_BIZ_KEY_ENJOYPAY_V4_0_0_HANDLE).build();
            }
            return BizFlowReq.builder().bizSerial(repayApply.getBizSerial()).bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_ENJOYPAY_V3_3_0_HANDLE)).build();
        }
        //小贷+担保特殊流程
        if(configFunctions.focusLoanCore(deductBill.getAssetBank(),deductBill.fetchExtInfo().getAssetId())){
            //重资产订单制流程
            if(CommonConst.FLAG_Y.equals(ConvertUtils.convertExtInfo(repayApply.getExtField()).get(CommonConst.FREE_REPAY))){
                return BizFlowReq.builder().bizSerial(repayApply.getBizSerial()).bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_ORDER_V3_0_0_HANDLE)).build();
            }
            return BizFlowReq.builder().bizSerial(repayApply.getBizSerial()).bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V3_1_0_HANDLE)).build();
        }
        //灵活还款流程
        if(CommonConst.FLAG_Y.equals(ConvertUtils.convertExtInfo(repayApply.getExtField()).get(CommonConst.FREE_REPAY))){
            return BizFlowReq.builder().bizSerial(deductBill.getRepaymentBillNo()).bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V4_0_0_INCOME)).build();
        }
        //普通助贷流程，灰度处理。
        if(!configFunctions.checkNewHeavyRepayGray(RepayCategory.STAGE.name(),repayApply.getUid())){
            return BizFlowReq.builder().bizSerial(deductBill.getRepaymentBillNo()).bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V4_0_0_INCOME)).build();
        }
        //灰度内，存在多模式还款
        if(deductBill.getRepaymentBillNo().contains(Constant.REPAYMENT_BILL_NO_MIDDLE_LINE_SPLIT_CHAR)){
            return BizFlowReq.builder().bizSerial(deductBill.getRepaymentBillNo().split(Constant.REPAYMENT_BILL_NO_MIDDLE_LINE_SPLIT_CHAR)[0]).bizKey(BizFlowConstants.BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_INCOME).build();
        }
        return BizFlowReq.builder().bizSerial(deductBill.getRepaymentBillNo()).bizKey(BizFlowConstants.BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_INCOME).build();

    }
}
