package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 还款总金额和还款金额校验
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030811ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    protected BizFlowStatelessClient bizFlowStatelessClient;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030811;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {


        AtomicReference<Integer> repayTrialAmount = new AtomicReference<>(0);

        try {
            repayContext.getBo().getRepaymentBillList().forEach(repaymentBill -> {

                //同步调用资方试算子流程
                RepayTrialResp repayTrialResp = syncRepayTrialFlow(repayContext, repaymentBill);

                //累加本次还款单的还款金额
                repayTrialAmount.updateAndGet(v -> v + repayTrialResp.getRepayAmount());
                repaymentBill.fetchExtInfo().setPlansAmount(repayTrialAmount.get());

                //根据还款试算结果更新还款单信息
                refreshRepaymentBillByTrial(repaymentBill, repayTrialResp);

            });


            // 还款金额和试算金额校验，不一致抛错,如果是资方线下扣款，仅入账还款，则不验证还款金额一致性
            if (repayTrialAmount.get().compareTo(repayContext.getReq().getRepayAmount()) != 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                        String.valueOf(repayContext.getReq().getRepayAmount()),
                        String.valueOf(repayTrialAmount.get()));
            }

        } catch (Exception e) {
            return createPausedProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }


    /**
     * 根据还款试算结果更新还款单信息
     */
    private void refreshRepaymentBillByTrial(BaseRepaymentBill repaymentBill, RepayTrialResp repayTrialResp) {
        Integer totalPrincipal = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getPrincipal).sum();
        Integer totalFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getFee).sum();
        Integer totalWarrantyFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(item -> IntegerUtil.valueof(item.getWarrantyFee())).sum();
        Integer totalInterest = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getInterest).sum();
        Integer totalLateFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getLateFee).sum();
        Integer totalEarlySettleFee = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(item -> IntegerUtil.valueof(item.getEarlySettleFee())).sum();

        repaymentBill.fetchExtInfo().setPrincipalAmount(IntegerUtil.valueof(totalPrincipal));
        repaymentBill.fetchExtInfo().setFeeAmount(IntegerUtil.valueof(totalFee));
        repaymentBill.fetchExtInfo().setWarrantyFeeAmount(IntegerUtil.valueof(totalWarrantyFee));
        repaymentBill.fetchExtInfo().setInterestAmount(IntegerUtil.valueof(totalInterest));
        repaymentBill.fetchExtInfo().setLateFeeAmount(IntegerUtil.valueof(totalLateFee));
        repaymentBill.fetchExtInfo().setEarlySettleFee(IntegerUtil.valueof(totalEarlySettleFee));
        repaymentBill.fetchExtInfo().setEarlySettle(repayTrialResp.getOrderRepayTrialList().get(0).getEarlySettle());

        //更新还款试算结果配置信息
        String repayTrialConfigs = fetchRepayTrialConfigs(repayTrialResp);
        if (StringUtils.isNotBlank(repayTrialConfigs)) {
            repaymentBill.fetchExtInfo().setRepayTrialConfigs(repayTrialConfigs);
        }
        repaymentBill.fetchExtInfo().setOrderRepayTrialList(repayTrialResp.getOrderRepayTrialList());
    }

    /**
     * 同步调用资方试算子流程
     */
    private RepayTrialResp syncRepayTrialFlow(RepayApplyContext repayContext, BaseRepaymentBill repaymentBill) {
        RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                .uid(repaymentBill.getUid())
                .bizSerial(repaymentBill.getRepaymentBillNo())
                .repayCategory(repayContext.getBo().getRepayCategory())
                .repayAmount(repaymentBill.getRepayAmount())
                .stageRepayTrialList(getStageRepayTrialList(repayContext.getReq()))
                .build();

        BizFlowReq<RepayTrialContext> executeReq = new BizFlowReq<RepayTrialContext>();
        RepayTrialContext repayTrialContext = RepayTrialContext.builder()
                .req(repayTrialReq)
                .uid(repayTrialReq.getUid())
                .bizSerial(repayTrialReq.getBizSerial())
                .repayWay(repayContext.getRepayWay())
                .repayType(repayContext.getRepayType())
                .build();


        executeReq.setBizKey("RepayEngine_RepayTrial_Prod");
        executeReq.setBizSerial(repayTrialReq.getBizSerial());
        Map<String, Object> facts = new HashMap<>();
        facts.put("apiName", "/repay_trial/v2.0.0");
        executeReq.setFacts(facts);
        executeReq.setRequestParam(repayTrialContext);
        BizflowResp bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);

        RepayTrialResp repayTrialResp = ((RepayTrialContext) bizflowResp.getRequestParam()).getResp();

        if (repayTrialResp == null) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_RESULT_NOT_NULL, bizflowResp.getMessage());
        }
        return repayTrialResp;
    }


    private List<RepayTrialReq.StageRepayTrial> getStageRepayTrialList(RepayApplyReq repayApplyReq) {
        List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = Lists.newArrayList();

        repayApplyReq.getStageRepayApplyList().forEach(item -> {
            RepayTrialReq.StageRepayTrial stageRepayTrial = RepayTrialReq.StageRepayTrial.builder()
                    .stageOrderNo(item.getStageOrderNo())
                    .stageNo(item.getStageNo())
                    .stagePlanNo(item.getStagePlanNo())
                    .build();

            stageRepayTrialList.add(stageRepayTrial);
        });
        return stageRepayTrialList;

    }

    private String fetchRepayTrialConfigs(RepayTrialResp repayTrialResp) {

        Map<String, Object> repayTrialConfigs = new HashMap<>();
        repayTrialResp.getOrderRepayTrialList().forEach(item -> {
            if (ObjectUtils.allNotNull(item, item.getStageOrderNo())) {
                repayTrialConfigs.put(item.getStageOrderNo(), item.getRepayTrialConfig());
            }
        });

        if (repayTrialConfigs.isEmpty()) {
            return null;
        }
        return JSONObject.toJSONString(repayTrialConfigs);
    }
}
