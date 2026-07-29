package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 还款处理Process
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 15:31
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayHandleV3Process extends AutoNameProcess<RepayTransBo> {
    private static final String REPAY_APPLY_RESULT = "repayApplyResult";

    @Resource
    private IRepayService repayService;

    /**
     * 执行还款申请处理，只是用来发起还款申请，后续还要执行还款划扣process，比如资方分期乐就是这种流程
     *
     * @param context
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        try {
            RepayResult repayResult = repayService.repayApply(repayTransBo);
            Optional.ofNullable(repayTransBo.getDataJson()).map(dataJson -> dataJson.put(REPAY_APPLY_RESULT, repayResult));
            log.info("放款申请结果RepayHandleV2Process#repayResult=[{}]", JSONObject.toJSONString(repayResult));
            if (repayResult == null || StatusEnum.PROCESS.equals(repayResult.getStatus())) {
                return createPausedProcessResult("资金方放款申请异常，执行重试");
            }
            if(StatusEnum.FAIL.equals(repayResult.getStatus())){
                RepayResult result = RepayResult.builder().status(StatusEnum.FAIL).retMsg(repayResult.getRetMsg()).retCode(repayResult.getRetCode()).build();
                repayTransBo.setRepayResult(result);
            }
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult.getStatus());
            return createSuccessProcessResult();
        } catch (Exception ex) {
            log.warn("资方bank=[{}]执行还款申请RepayHandleV3Process发生异常", repayTransBo.getBank(), ex);
        }
        context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        return createPausedProcessResult("执行还款申请发生异常，直接失败");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
