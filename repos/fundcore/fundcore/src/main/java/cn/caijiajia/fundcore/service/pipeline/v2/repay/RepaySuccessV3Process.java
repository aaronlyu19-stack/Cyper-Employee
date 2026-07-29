package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.factory.RepayResultHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.result.IRepayResultService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 根据bank寻找service，一个service可以多个bank共用
 * <p>
 * Created by huangshimin on 2020-02-18.
 */
@Slf4j
@Service
public class RepaySuccessV3Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private RepayResultHandlerFactory repayResultHandlerFactory;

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
            if (successResult == null) {
                log.warn("还款成功结果为空");
                return createPausedProcessResult("请求参数为空");
            }

            IRepayResultService repayResultService = repayResultHandlerFactory.getRepayResultService(repayTransBo);

            // 执行还款资方结果处理
            StatusEnum handleResult = repayResultService.handleFundSuccessV3(successResult, repayTransBo);
            if (handleResult == StatusEnum.SUCCESS) {
                return createSuccessProcessResult();
            } else {
                return createPausedProcessResult("还款资方结果处理失败");
            }
        } catch (Exception e) {
            log.warn("还款资方结果处理失败", e);
            return createPausedProcessResult("还款资方结果处理失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
