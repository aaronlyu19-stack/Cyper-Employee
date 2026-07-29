package cn.caijiajia.fundcore.service.individuation.repay.dxalbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.mapper.datahub.DefaultDatahubMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 大兴安岭的个性化还款检查
 * <p>
 * Created by huangshimin on 2022-02-10.
 */
@Slf4j
@Service
public class DxalBankRepayCheckProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;


    // 结清
    private static final String REPAY_SETTLE = "REPAY_SETTLE";
    // 正常单期还款
    private static final String REPAY_SINGLE_NORMAL = "REPAY_SINGLE_NORMAL";
    // 逾期单期还款
    private static final String REPAY_SINGLE_OVERDUE = "REPAY_SINGLE_OVERDUE";
    // 逾期多期还款
    private static final String REPAY_MULTI_OVERDUE = "REPAY_MULTI_OVERDUE";
    // 结清包含逾期
    private static final String SETTLE_MIX_OVER_DUE = "SETTLE_MIX_OVER_DUE";
    // 还款类型
    private static final String REPAY_TYPE = "repayType";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo context) {
        RepayReq repayReq = context.getRepayReq();

        TransLog transLog = transLogService.selectTransLogByOrderNoAndTransType(repayReq.getOrderNo(), TransCodeEnum.REFUND.name());
        if (transLog != null) {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL.name());
            TransLog log = new TransLog();
            log.setResult(TransResultStatus.FAILED.name());
            log.setMessage("退单数据，无需推送");
            transLogService.updateTransLogByBizSerial(log, context.getBizSerial());
            return createSuccessProcessResult();
        }

        // 是否三方分账订单
        boolean multiShare = context.isOnline();

        // 扩展字段，存放还款类型，是否代偿等信息，
        JSONObject dataJson = context.getDataJson();

        // 本次入账的分期
        List<Integer> stageNoList = context.getStageNoList();

        List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(stageNoList, repayReq.getOrderNo());

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());

        String repayType = opinionRepayType(order, stagePlans, stageNoList, multiShare);
        dataJson.put(REPAY_TYPE, repayType);

        if (REPAY_SETTLE.equals(repayType)) {
            List<StagePlan> settlePlans = stagePlanService.getPlansByOrderNoAndFundStatus(order.getStageOrderNo(), StagePlanStatusEnum.LENDING.name());
            context.setStageNoList(Lists.transform(settlePlans, StagePlan::getStageNo));

            if (DateUtils.compareDate(new Date(), settlePlans.get(0).getRepayDate()) == 0) {
                return createPausedProcessResult(repayReq.getOrderNo() + "属于还款日结清，hold住。");
            }
        }

        // 如果是多期逾期还款，将上下文的分期集合替换为第一个订单的分期
        if (Lists.newArrayList(REPAY_MULTI_OVERDUE, SETTLE_MIX_OVER_DUE).contains(repayType)) {
            context.setStageNoList(Lists.newArrayList(Collections.min(stageNoList)));
        }

        List<Integer> unPayOffPlan = stagePlans.stream().filter(plan -> StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus())).map(StagePlan::getId).collect(Collectors.toList());


        if (CollectionUtils.isNotEmpty(unPayOffPlan)) {
            StagePlan stagePlan = new StagePlan();
            stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            stagePlan.setExtraParam(JSONObject.toJSONString(new JSONObject()));
            unPayOffPlan.forEach(id -> {
                stagePlan.setId(id);
                stagePlanService.updateByPrimaryKeySelective(stagePlan);
            });
        }

        return createSuccessProcessResult();
    }




    /**
     * 分三种情况
     * 1:还款单期，判断是否分账
     * 分账正常还款：分账
     * 逾期还款：信息流推送
     * 2:逾期还款多期未结清
     * 分批一期一期推送资方
     * 3:逾期还款多期结清结清
     * 优先将逾期的分期，推送资方，再推送最后正常结清的期次
     * 4:结清
     * 直接推送结清
     *
     * @param order
     * @param stagePlans
     * @param stageNoList
     * @param multiShare
     * @return
     */
    public String opinionRepayType(StageOrder order, List<StagePlan> stagePlans, List<Integer> stageNoList, boolean multiShare) {
        String repayType;
        // 如果入账的最大其次等于总其次，并且当前时间大于首期还款日，算结清
        if (Collections.max(stageNoList).equals(order.getTotalStage())
                && DateUtils.compareDate(new Date(), stagePlans.get(0).getRepayDate()) < 0) {
            repayType = REPAY_SETTLE;

//        } else if (stageNoList.size() == 1 && (stagePlans.stream().allMatch(plan -> DateUtils.compareDate(plan.getHbRepaidTime(), plan.getRepayDate()) >= 0) && !multiShare)) {
//            repayType = REPAY_SINGLE_OVERDUE;
            // 如果入账多期，并且还款时间都在还款日之后，为逾期多期还款
        } else if (stageNoList.size() > 1 && stagePlans.stream().allMatch(plan -> DateUtils.compareDate(plan.getHbRepaidTime(), plan.getRepayDate()) > 0)) {
            repayType = REPAY_MULTI_OVERDUE;
            // 如果多期入账，并且是结清，并且订单属于逾期多期后提前结清，就先推送逾期的流水，再推送结清的信息流
        } else if (stageNoList.size() > 1 && Collections.max(stageNoList).equals(order.getTotalStage())
                && DateUtils.compareDate(new Date(), stagePlans.get(stagePlans.size() - 1).getRepayDate()) <= 0 && DateUtils.compareDate(new Date(), stagePlans.get(0).getRepayDate()) > 0) {
            repayType = SETTLE_MIX_OVER_DUE;
            // 最后默认为单期正常还款
        } else {
            // 如果入账单期，并且还款时间在还款日后（包含还款日），并且未走分账，为逾期还单期
            repayType = multiShare ? REPAY_SINGLE_NORMAL : REPAY_SINGLE_OVERDUE;
        }

        return repayType;


    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
