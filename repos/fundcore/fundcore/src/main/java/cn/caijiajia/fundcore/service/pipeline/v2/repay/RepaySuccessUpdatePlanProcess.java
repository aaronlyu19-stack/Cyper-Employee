package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2019-07-30.
 */
@Slf4j
@Service
public class RepaySuccessUpdatePlanProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private RepayLogService repayLogService;

    /**
     * 还款成功流程处理
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult successResult = repayTransBo.getRepayResult();
            if (successResult == null || repayTransBo.getRepayTrialResp() == null) {
                log.warn("还款成功结果为空");
                return createPausedProcessResult("请求参数为空");
            }

            // 执行还款资方结果处理
            StatusEnum handleResult = repayLogService.updateStagePlanFundStatusToSuc(successResult, repayTransBo);
            if (handleResult == StatusEnum.SUCCESS) {
                return createSuccessProcessResult();
            } else {
                return createPausedProcessResult("还款资方结果处理失败");
            }
        } catch (Exception e) {
            log.warn("还款结果处理异常", e);
            return createPausedProcessResult("还款结果处理异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
