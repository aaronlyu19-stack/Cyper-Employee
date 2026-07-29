package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.factory.RepayResultHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.result.IRepayResultService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款成功
 *
 * @author liuchenglong
 * @date 2021/12/29 下午5:43
 */
@Slf4j
@Service
public class FundStandardRepaySuccessProcess extends AbstractStandardFundFlowControlProcess<RepayTransBo> {

    @Autowired
    private RepayResultHandlerFactory repayResultHandlerFactory;

    private static final String PARTNER_BANK_HANDLE_FAIL = "还款资方结果处理失败";

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.REPAY, FundTransFLowStatusEnum.DONE);
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult successResult = repayTransBo.getRepayResult();
            if (successResult == null) {
                log.warn("还款成功结果为空,bizSerial={}", repayTransBo.getBizSerial());
                return createPausedProcessResult("还款成功结果为空");
            }

            IRepayResultService repayResultService = repayResultHandlerFactory.getRepayResultService(repayTransBo);
            // 执行还款资方结果处理
            if (StatusEnum.SUCCESS.equals(repayResultService.fundStandardHandleFundSuccess(successResult, repayTransBo))) {
                // 纪录还款日志
                repayResultService.recordRepayLog(processContext, repayTransBo);
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn(PARTNER_BANK_HANDLE_FAIL, e);
        }
        return createPausedProcessResult(PARTNER_BANK_HANDLE_FAIL);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
