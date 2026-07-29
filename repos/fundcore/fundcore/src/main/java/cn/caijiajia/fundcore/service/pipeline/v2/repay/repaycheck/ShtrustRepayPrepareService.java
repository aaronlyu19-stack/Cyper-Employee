package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CheckTrustEndCommonService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.shtrust.ShtrustRepaySuccessService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;


/**
 * 上海信托还款预处理
 * <p>
 * Created by hubiao
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SHTRUST)
public class ShtrustRepayPrepareService extends AbstractRepayPrepareService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private Configs configs;


    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private ShtrustRepaySuccessService shtrustRepaySuccessService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CheckTrustEndCommonService checkTrustEndCommonService;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {


        List<Integer> stageNoList = repayTransBo.getRepayReq().getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);

        try {
            checkTrustEndCommonService.checkRepay(repayTransBo.getBank(), null, stagePlans, repayTransBo.getRepayReq().getStagePlans(), null,null);
        } catch (CjjClientException e) {
            log.warn("还款校验不通过", e);
            if (ErrorResponse.PROJECT_ALREADY_END_ERROR_CODE == e.getCode()) {
                RepayResult result = RepayResult.builder().status(StatusEnum.SUCCESS)
                        .retMsg( e.getMessage())
                        .build();
                repayTransBo.setRepayResult(result);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
        }


        boolean onlineRepay = !RepayTypeEnum.OFFLINE.equals(repayTransBo.getRepayReq().getRepayTypeEnum());
        repayTransBo.setOnLineRepay(onlineRepay);
        //是否提前结清
        boolean settle = stagePlanService.settleAdvance(stagePlans, repayTransBo.getBank());
        StagePlan stagePlan = stagePlans.get(0);
        Date now = new Date();

        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(repayTransBo.getOrderNo());
        JSONObject dataJson = repayTransBo.getDataJson();
        dataJson.putAll(buildRepayComponents(stagePlan.getStageOrderNo(), stageNoList, repayTransBo.getRepayReq(), onlineRepay, settle));
        dataJson.put("orgBizNo", order.getTransSerial());
        dataJson.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));
        //提前结清需要等之前期数清分
        List<StagePlan> stagePlanLessStageNo = stagePlanService.getStagePlanLessStageNo(repayTransBo.getOrderNo(), Collections.min(stageNoList));
        if (!CollectionUtils.isEmpty(stagePlanLessStageNo) && stagePlanLessStageNo.stream().anyMatch(plan -> !StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus()))) {
            return AbstractBizFlowProcess.createPausedProcessResult("存在结清之前没有清分的期数，先hold住");
        }
        if (settle) {
            //结清订单包含正常还款或逾期还款期数，无法进行结清
            if (stagePlan.getRepayDate().before(now)) {
                if (onlineRepay) {
                    repayTransBo.setRepayResult(RepayResult.builder().status(StatusEnum.FAIL).retMsg("本地校验:结清包含正常或逾期期数").build());
                    processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                    return createSuccessProcessResult();
                }

                //线下结清
                repayTransBo.getRepayReq().getStagePlans().remove(repayTransBo.getRepayReq().getStagePlans().stream().filter(stagePlanBo -> stagePlanBo.getStage().equals(stagePlan.getStageNo())).findFirst().get());
                //单期单独还款
                RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
                repaySuccessInfo.setBank(BankEnum.valueOf(repayTransBo.getBank()));
                repaySuccessInfo.setOrderNo(repayTransBo.getOrderNo());
                repaySuccessInfo.setRepayTime(repayTransBo.getRepayDate());
                shtrustRepaySuccessService.createRepayBizFlowTask(repaySuccessInfo, Collections.singletonList(stagePlan));
                return createPausedProcessResult("存在正常或逾期分期");
            }
            repayTransBo.setSettle(true);
            repayTransBo.setAmount(dataJson.getInteger("totalAmount"));
            repayTransBo.setStageNoList(stageNoList);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        }


        if (now.before(stagePlan.getRepayDate())) {
            repayTransBo.setRepayResult(RepayResult.builder().status(StatusEnum.FAIL).retMsg("本地校验:单期提前还款").build());
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }


        repayTransBo.setSettle(false);
        repayTransBo.setStageNoList(Collections.singletonList(stagePlan.getStageNo()));
        repayTransBo.setAmount(dataJson.getInteger("totalAmount"));
        //宽限期
        Integer integer = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(repayTransBo.getBank())).orElse(0);
        repayTransBo.setOverDue(now.after(DateUtils.addDay(stagePlan.getRepayDate(), integer + 1)));
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        return createSuccessProcessResult();

    }

    private Map<String, Integer> buildRepayComponents(String orderNo, List<Integer> stageNoList, RepayReq repayReq, boolean onlineRepay, boolean settle) {
        if (onlineRepay) {
            return buildRepayComponents(repayReq, settle);
        }
        return buildRepayComponents(orderNo, stageNoList);
    }


    private Map<String, Integer> buildRepayComponents(String orderNo, List<Integer> stageNoList) {
        Map<String, Integer> repayAmountMap = new HashMap<>();
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetails(orderNo, stageNoList);
        List<Integer> collect = repayDetailLogs.stream().map(RepayDetailLog::getStageNo).collect(Collectors.toList());

        //存在分期没有还款明细，无法获取还款金额
        if (!collect.containsAll(stageNoList)) {
            throw new CjjServerException(1001, "存在分期没有还款明细，无法获取还款金额");
        }
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNoList);
        repayAmountMap.put("adjustAmount", (repayDetailLogs.stream().filter(s -> s.getInterest() != null).mapToInt(s -> s.getInterest()).sum() + repayDetailLogs.stream().filter(s -> s.getPrinciple() != null).mapToInt(s -> s.getPrinciple()).sum()) - stagePlans.stream().mapToInt(s -> s.getTotalAmount()).sum());
        repayAmountMap.put("principal", stagePlans.stream().mapToInt(s -> s.getPrincipal()).sum());
        repayAmountMap.put("interest", stagePlans.stream().mapToInt(s -> s.getInterest()).sum());
        repayAmountMap.put("fee", repayDetailLogs.stream().filter(s -> s.getFee() != null).mapToInt(s -> s.getFee()).sum());
        repayAmountMap.put("merchantFee", repayDetailLogs.stream().filter(s -> s.getPrepaymentFee() != null).mapToInt(s -> s.getPrepaymentFee()).sum());
        repayAmountMap.put("totalAmount", repayDetailLogs.stream().filter(s -> s.getRealRepayAmount() != null).mapToInt(s -> s.getRealRepayAmount()).sum());
        return repayAmountMap;
    }

    private Map<String, Integer> buildRepayComponents(RepayReq repayReq, boolean settle) {
        Map<String, Integer> repayAmountMap = new HashMap<>();
        repayAmountMap.put("principal", 0);
        repayAmountMap.put("interest", 0);
        repayAmountMap.put("fee", 0);
        repayAmountMap.put("merchantFee", 0);
        repayAmountMap.put("adjustAmount", 0);
        repayAmountMap.put("totalAmount", repayReq.getRepayTotal());
        List<RepayReq.StagePlanBo> stagePlans = repayReq.getStagePlans();

        for (RepayReq.StagePlanBo stagePlanBo : stagePlans) {
            repayAmountMap.put("principal", repayAmountMap.get("principal") + getInt(stagePlanBo.getPrincipal()));
            repayAmountMap.put("interest", repayAmountMap.get("interest") + getInt(stagePlanBo.getFee()) + getInt(stagePlanBo.getInterestFree()));
            repayAmountMap.put("fee", repayAmountMap.get("fee") + getInt(stagePlanBo.getInterest()) + getInt(stagePlanBo.getDefaultInterestFree()));
            repayAmountMap.put("merchantFee", repayAmountMap.get("merchantFee") + getInt(stagePlanBo.getMerchantFee()) + getInt(stagePlanBo.getPrePaymentFee()));
        }
        if (settle) {
            int totalInterest = stagePlans.stream().mapToInt(stagePlanBo -> getInt(stagePlanBo.getInterestFree())).sum();
            repayAmountMap.put("interest", getInt(repayReq.getEarlySettleInterest()) + totalInterest);
            repayAmountMap.put("fee", 0);
            repayAmountMap.put("merchantFee", getInt(repayReq.getEarlySettleDamages()));
        }
        repayAmountMap.put("adjustAmount", 0 - stagePlans.stream().mapToInt(stagePlanBo -> getInt(stagePlanBo.getInterestFree()) + getInt(stagePlanBo.getDefaultInterestFree())).sum());

        return repayAmountMap;
    }

    private Integer getInt(Integer value) {
        if (value == null) {
            return 0;
        }
        return value;
    }
}

