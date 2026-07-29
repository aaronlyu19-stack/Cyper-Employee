package cn.caijiajia.channelcore.components.bizflow.repay;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.components.service.repay.RepayService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：还款-绑卡
 */
@Service
@Slf4j
public class RepayBindCardProcess004 extends BaseProcess<RepayApplyContext> {

    private static final String PROCESS_NAME = "还款-绑卡";

    @Autowired
    private RepayService repayService;

    @Autowired
    private RepayDbService repayDbService;

    @Override
    public String getName() {
        return PROCESS_NAME;
    }

    @Override
    public ProcessResult process(ProcessContext<RepayApplyContext> processContext, RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();

        repayService.repayBindCard(repayApplyBo);

        return createSuccessProcessResult();
    }

    @Override
    protected void handCjjServerExceptionBizStatus(RepayApplyContext repayApplyContext, CjjServerException exception) {
        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();
        repayApplyBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        repayApplyBo.setErrorMessage(exception.getMessage());
        repaySubmitFailed(repayApplyContext);
    }

    @Override
    protected void handExceptionBizStatus(RepayApplyContext repayApplyContext, Exception exception) {
        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();
        repayApplyBo.setErrorEnum(ChannelBusinessErrorEnum.REPAY_SUBMIT_ERROR);
        repayApplyBo.setErrorMessage(String.format(ChannelBusinessErrorEnum.REPAY_SUBMIT_ERROR.getMsg(), PROCESS_NAME));
        repaySubmitFailed(repayApplyContext);
    }

    private int repaySubmitFailed(RepayApplyContext repayApplyContext) {
        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();
        return repayDbService.repaySubmitFailed(repayApplyBo);
    }
}
