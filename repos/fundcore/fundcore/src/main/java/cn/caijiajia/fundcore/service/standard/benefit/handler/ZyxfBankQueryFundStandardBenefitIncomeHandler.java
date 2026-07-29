package cn.caijiajia.fundcore.service.standard.benefit.handler;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;


@Slf4j
@Service
public class ZyxfBankQueryFundStandardBenefitIncomeHandler extends BaseFundStandardBenefitIncomeHandler {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;

    @Autowired
    private Configs configs;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 最初设计：处理分润类还款业务
     * 1. 本次为主动还款
     * 2. 本次还款结果中 未存在 本次交易明细
     * 3. 本次交易类型 PAYMENT_QUERY, 交易明细，如果存在REPAY_CHARGE_QUERY 会查询具体的期次明细
     * 4. 调用资方交易明细查询接口，或许明细 组装RepayResult 落表 transLog
     *
     * @param repayTransBo
     */
    @Override
    public void recordRepayDetail(RepayTransBo repayTransBo) {
        TransLog transLog = transLogService.selectTransLogByBizSerial(repayTransBo.getBizSerial());

        if (transLog == null || !TransType.REPAY.name().equals(transLog.getTransType())) {
            return;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        RepayResult repayResult = JSONObject.parseObject(transLog.getRespInfo(), RepayResult.class);
        //实还成分
        List<RepayResult.RepayStagePlan> repayStagePlanList = repayResult.getRepayStagePlanList();
        if (CollectionUtils.isNotEmpty(repayStagePlanList)) {
            return;
        }
        RepayResult repayDetailResult = getRepayResult(repayTransBo, transLog, stageOrder);
        TransLog updateLog = new TransLog();
        repayResult.setRepayAmount(repayDetailResult.getRepayAmount());
        repayResult.setRepaymentNo(repayDetailResult.getRepaymentNo());
        repayResult.setRepayStagePlanList(repayDetailResult.getRepayStagePlanList());
        updateLog.setRespInfo(JSONObject.toJSONString(repayResult));

        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

    private RepayResult getRepayResult(RepayTransBo repayTransBo, TransLog transLog, StageOrder stageOrder) {

        RepayResult repayInfoResult = getRepayInfoResult(transLog.getSerialNo(), stageOrder, repayTransBo.getStageNoList());

        //还款计划查询
        RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);

        if (transLog.getBeginStage() != transLog.getEndStage() && !checkIsShrink(repayTransBo, repayPlanStoreResult.getPlans())) {
            return getRepayInfoResult(stageOrder, repayInfoResult.getRepaymentNo());
        }
        if (transLog.getBeginStage() == transLog.getEndStage() && checkIsOverDay(transLog)) {
            return getRepayInfoResult(stageOrder, repayInfoResult.getRepaymentNo());
        }
        List<RepayResult.RepayStagePlan> repayStagePlanList = repayInfoResult.getRepayStagePlanList();
        if (CollectionUtils.isNotEmpty(repayStagePlanList) && repayStagePlanList.size() == 1) {
            RepayResult.RepayStagePlan repayStagePlan = repayStagePlanList.get(0);
            repayStagePlan.setStageNo(transLog.getBeginStage());
        }
        return repayInfoResult;
    }


    private boolean checkIsShrink(RepayTransBo repayTransBo, List<RepayPlanStoreResult.RepayPlan> plans) {
        for (RepayPlanStoreResult.RepayPlan plan : plans) {
            //资方缩期标识 hkTyp:Y
            if (repayTransBo.getStageNoList().contains(plan.getStageNo()) && plan.getExtParam().getString("hkTyp").equals("Y")) {
                return true;
            }
        }
        return false;
    }

    private boolean checkIsOverDay(TransLog transLog) {
        StagePlan stagePlan = stagePlanService.getStagePlan(transLog.getStageOrderNo(), transLog.getBeginStage());
        Map<String, Object> bankMap = configs.getBankProperties().get(transLog.getBank());
        Integer overdueDay = bankMap.get("overdueDay") == null ? 90 : (Integer) bankMap.get("overdueDay");
        Date repayDateTime = new DateTime(transLog.getCreatedAt()).minusDays(overdueDay).withTimeAtStartOfDay().toDate();
        if (DateUtils.compareDate(repayDateTime, stagePlan.getRepayDate()) > 0) {
            return true;
        }
        return false;
    }

    /**
     * 最初设计： 中原分润的所有相关资方调用本接口 获取本次交易明细
     *
     * @param repayApplyNo
     * @param stageOrder
     * @param stageNoList
     * @return
     */
    private RepayResult getRepayInfoResult(String repayApplyNo, StageOrder stageOrder, List<Integer> stageNoList) {
        try {
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.REPAY_NO, repayApplyNo);
            reqJson.put("stageNos", stageNoList);
            reqJson.put(GwParamKeyConstant.DATA_JSON, getDataJson(stageOrder));
            RepayResult repayResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.PAYMENT_QUERY, JSONObject.toJSONString(reqJson), RepayResult.class);
            if (repayResult.getStatus() == StatusEnum.SUCCESS && org.apache.commons.collections4.CollectionUtils.isNotEmpty(repayResult.getRepayStagePlanList())) {
                return repayResult;
            }
            log.warn("bank={}, 还款交易明细返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款交易明细返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }


    /**
     * 最初设计： 中原分润的所有相关资方调用本接口 获取本次交易具体期次明细
     *
     * @param stageOrder
     * @param repayApplyNo
     * @return
     */
    public RepayResult getRepayInfoResult(StageOrder stageOrder, String repayApplyNo) {
        try {
            JSONObject reqJson = new JSONObject();
            JSONObject dataJsonResp = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            if (dataJsonResp == null) {
                dataJsonResp = new JSONObject();
            }
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.DATA, dataJsonResp);
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.REPAY_NO, repayApplyNo);
            reqJson.put(GwParamKeyConstant.DATA_JSON, dataJsonResp);
            RepayResult repayResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_CHARGE_QUERY,
                    JSONObject.toJSONString(reqJson), RepayResult.class);
            if (repayResult.getStatus() == StatusEnum.SUCCESS && org.apache.commons.collections4.CollectionUtils.isNotEmpty(repayResult.getRepayStagePlanList())) {
                return repayResult;
            }
            log.warn("bank={}, 还款明细返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款明细返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

    private JSONObject getDataJson(StageOrder stageOrder) {
        JSONObject dataJsonResp = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
        if (dataJsonResp != null && dataJsonResp.containsKey(GwParamKeyConstant.DATA_JSON)) {
            return dataJsonResp.getJSONObject(GwParamKeyConstant.DATA_JSON);
        }
        return null;
    }


    @Override
    public boolean support(String bank) {
        return Arrays.asList(BankEnum.ZYXFBANK.name(), BankEnum.ZYXFBANKV4.name(), BankEnum.ZYXJBANK.name()).contains(bank);
    }
}
