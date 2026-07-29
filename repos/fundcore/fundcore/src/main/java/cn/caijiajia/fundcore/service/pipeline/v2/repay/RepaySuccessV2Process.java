package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.factory.RepayResultHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.result.IRepayResultService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款成功Process
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 15:28
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepaySuccessV2Process extends AutoNameProcess<RepayTransBo> {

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
            //秦农逾期还款通知资方成功之后，不做后续逻辑变更
            if (BankEnum.QINNOBANK.name().equals(repayTransBo.getBank()) && repayTransBo.isOverDue()) {
                return createSuccessProcessResult();
            }

            IRepayResultService repayResultService = repayResultHandlerFactory.getRepayResultService(repayTransBo);

            // 执行还款资方结果处理
            StatusEnum handleResult = repayResultService.handleFundSuccess(successResult, repayTransBo);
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
