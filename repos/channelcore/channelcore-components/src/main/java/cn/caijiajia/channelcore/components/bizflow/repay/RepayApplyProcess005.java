package cn.caijiajia.channelcore.components.bizflow.repay;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.components.service.repay.RepayService;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：还款-还款提交
 * 异常处理策略：忽略
 */
@Service
@Slf4j
public class RepayApplyProcess005 extends BaseProcess<RepayApplyContext> {

    @Autowired
    private RepayService repayService;

    @Autowired
    private RepayDbService repayDbService;

    @Override
    public String getName() {
        return "还款-还款申请";
    }

    @Override
    public ProcessResult process(ProcessContext<RepayApplyContext> processContext, RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();

        // 1.还款状态更新为处理中，RepayOrderStatusEnum.CREATED --> RepayOrderStatusEnum.PROCESSING
        if (repayDbService.repayApply(repayApplyBo) <= 0) {
            return createSuccessProcessResult();
        }

        // 2.还款提交
        RepayTrialBo repayTrialBo = repayApplyContext.getRepayTrialBo();
        RepayResultBo repayResultBo = repayService.repayApply(repayApplyBo, repayTrialBo);
        repayApplyContext.fullParamRepayResultBo(repayResultBo);

        // 3.还款结果持久化
        repayDbService.repayResult(repayResultBo);
        return createSuccessProcessResult();
    }

    @Override
    protected void handCjjServerExceptionBizStatus(RepayApplyContext bizData, CjjServerException exception) {
        RepayApplyBo repayApplyBo = bizData.getRepayApplyBo();
        repayApplyBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        repayApplyBo.setErrorMessage(exception.getMessage());
        repayDbService.repaySubmitFailed(repayApplyBo);
    }

    @Override
    protected void handExceptionBizStatus(RepayApplyContext context, Exception exception) {
        RepayApplyBo repayApplyBo = context.getRepayApplyBo();
        repayApplyBo.setErrorEnum(ChannelBusinessErrorEnum.REPAY_FAIL);
        repayApplyBo.setErrorMessage(exception.getMessage());
        repayDbService.repaySubmitFailed(repayApplyBo);
    }

}
