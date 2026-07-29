package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 还款划扣  部分资金方(如分期乐)，发起还款申请之后，还需要再次发起划扣才能完成还款
 *
 * @author wangyue
 */
@Slf4j
@Service
public class RepayDeductionHandleProcess extends AutoNameProcess<RepayTransBo> {

    @Resource
    private CommonRepayService commonRepayService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (repayTransBo.getDataJson() == null) {
                JSONObject dataJson = new JSONObject();
                dataJson.put("RepayDeductionHandleProcess", true);
                repayTransBo.setDataJson(dataJson);
            } else {
                repayTransBo.getDataJson().put("RepayDeductionHandleProcess", true);
            }
            RepayResult repayResult = commonRepayService.confirmRepayDeduction(repayTransBo);
            // 埋点，便于测试人员修改脚本测试
            boolean testEnv = repayResult != null && MapUtils.isNotEmpty(repayResult.getRepayExts()) && Boolean.TRUE.toString().equals(repayResult.getRepayExts().get("testEnv"));
            if (repayResult == null || Boolean.TRUE.equals(testEnv)) {
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
                return createSuccessProcessResult();
            }
            repayTransBo.setRepayResult(repayResult);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult.getStatus());
            return createSuccessProcessResult();
        } catch (Exception ex) {
            log.warn("执行还款划扣RepayDeductionHandleProcess发生异常", ex);
        }
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
