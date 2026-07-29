package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 还款入账-资方
 */
@Slf4j
@Service
public class RepayChargeProcess extends AutoNameProcess<RepayTransBo> {
    private static final String REPAY_CHARGE_APPLY_RESULT = "repayChargeApplyResult";
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        RepayResult repayResult = null;
        try {
            if (repayTransBo.getDataJson() == null) {
                repayTransBo.setDataJson(new JSONObject());
            }

            if (!bfFlowService.checkCurrentProcessExecuteTime(context.getBizSerial(), getName(), context.getFacts(), 1)) {
                return createPausedProcessResult("Please wait a moment...");
            }
            String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
            List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
            StagePlanExample planExample = new StagePlanExample();
            planExample.createCriteria().andStageOrderNoEqualTo(repayTransBo.getOrderNo())
                    .andStageNoIn(planNos).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByExample(planExample);
            repayTransBo.getDataJson().put("repayApplyNo", repayNo);
            repayTransBo.getDataJson().put("stagePlans", stagePlans);
            repayResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_CHARGE, JSONObject.toJSONString(repayTransBo), RepayResult.class);
            // 返回失败
            if (!StatusEnum.SUCCESS.name().equals(repayResult.getStatus().name())) {
                // 解决fastJson转换异常问题
                RepayResult tmpResult = RepayResult.builder().status(repayResult.getStatus())
                        .retCode(repayResult.getRetCode())
                        .retMsg(repayResult.getRetMsg())
                        .repayTime(repayResult.getRepayTime())
                        .repayAmount(Optional.ofNullable(repayResult.getRepayAmount()).orElse(null))
                        .build();
                repayTransBo.setRepayResult(tmpResult);
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult("还款资方入账处理中");
            } else {
                repayTransBo.setRepayResult(JSON.parseObject(JSON.toJSONString(repayResult), RepayResult.class));
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult.getStatus());
            }

            if (repayTransBo.getDataJson() != null) {
                repayTransBo.getDataJson().put(REPAY_CHARGE_APPLY_RESULT, repayResult);
            }
        } catch (Exception e) {
            log.warn(String.format("还款入账申请%s还款异常", repayTransBo.getRepayApplyNo()), e);
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("还款资方入账处理异常");
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
