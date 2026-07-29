package cn.caijiajia.fundcore.service.standard.repay.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

/**
 * 联合贷入账通知资方查询process
 *
 * @author huchen
 * @date 2025/07/29
 */
@Component
@Slf4j
public class FundStandardJointLoanFundIncomeQueryProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private IRepayService repayService;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult result = redisSerivce.getResultByCache(repayTransBo.getBank(), BizSupportEnum.REPAY_NOTIFY,
                repayTransBo.getBizSerial(), RepayResult.class);
        if (result == null && StringUtils.isNotBlank(redisSerivce.get(repayTransBo.getRepayPausedRedisKey()))) {
            //减轻资方系统压力，给他们一点反应时间，先等待
            return createPausedProcessResult("Please wait a moment and repay check again");
        }
        try {
            if (result == null) {
                result = repayService.jointLoanFundIncomeQuery(repayTransBo);
            }
            // NOT_EXIST 重试指定时间失败
            if (Objects.equals(result.getStatus(), StatusEnum.NOT_EXIST)) {
                handleNotExists(processContext, repayTransBo, result);
            }
            // 未到终态，等待
            if (!Objects.equals(result.getStatus(), StatusEnum.SUCCESS)
                    && !Objects.equals(result.getStatus(), StatusEnum.FAIL)) {
                return createPausedProcessResult("No repayment result was found");
            }
            if (result.getStatus() == StatusEnum.FAIL) {
                repayTransBo.setRejectPhase(RejectPhaseEnum.REPAY_FAILED_OUT.name());
            }
            repayTransBo.setRepayResult(result);
            Optional.ofNullable(result).map(RepayResult::getRepayAmount).map(Long::intValue).ifPresent(repayTransBo::setAmount);
            Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> repayTransBo.getRepayResult().setRetMsg(retMsg));
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, result.getStatus());
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款结果查询异常,bizSerial={}", repayTransBo.getBizSerial(), e);
        }
        return createPausedProcessResult("Failed to check repayment result");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 处理不存在状态
     *
     * @param processContext 进程上下文
     * @param repayTransBo 偿还trans bo
     * @param result 结果
     */
    private void handleNotExists(ProcessContext<RepayTransBo> processContext,
                                 RepayTransBo repayTransBo,
                                 RepayResult result) {
        RepayResult repayResult = repayTransBo.getRepayResult() != null ? repayTransBo.getRepayResult() : new RepayResult();
        String repayRetCode = repayResult.getRetCode();
        String repayRetMsg = repayResult.getRetMsg();
        // 为了记录支用时返回的错误信息
        result.setRetCode(Strings.isNullOrEmpty(repayRetCode) ? result.getRetCode() : repayRetCode);
        result.setRetMsg(Strings.isNullOrEmpty(repayRetMsg) ? result.getRetMsg() : repayRetMsg);

        final boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(repayTransBo.getBizSerial(), getName(), processContext.getFacts(), null);
        if (isOverTimeLimit) {
            log.info("用户还款订单多次查询仍未查询到，设置为失败,bizSerial={}", repayTransBo.getBizSerial());
            result.setStatus(StatusEnum.FAIL);
        }
    }
}
