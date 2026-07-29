package cn.caijiajia.channelcore.components.bizflow.repay;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.service.repay.RepayCheckService;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 功能描述：还款-还款请求受理
 * @author xiayu
 */
@Service
@Slf4j
public class RepaySubmitAcceptProcess002 extends BaseProcess<RepayApplyContext> {

    private static final String PROCESS_NAME = "还款-受理";

    @Autowired
    private RepayCheckService repayCheckService;

    @Autowired
    private RepayDbService repayDbService;

    @Override
    public String getName() {
        return PROCESS_NAME;
    }

    @Override
    public ProcessResult process(ProcessContext<RepayApplyContext> processContext, RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();

        // 幂等
        repayCheckService.repaySubmitIdempotent(repayApplyBo);

        // 落申请还款申请记录
        repayDbService.repaySubmit(repayApplyBo);

        return createSuccessProcessResult();
    }

    @Override
    protected void handCjjServerExceptionBizStatus(RepayApplyContext repayApplyContext, CjjServerException exception) {
        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();
        repayApplyBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        repayApplyBo.setErrorMessage(exception.getMessage());
    }

    @Override
    protected void handExceptionBizStatus(RepayApplyContext repayApplyContext, Exception exception) {
        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();
        repayApplyBo.setErrorEnum(ChannelBusinessErrorEnum.REPAY_SUBMIT_ERROR);
        repayApplyBo.setErrorMessage(String.format(ChannelBusinessErrorEnum.REPAY_SUBMIT_ERROR.getMsg(), PROCESS_NAME));
    }
}
