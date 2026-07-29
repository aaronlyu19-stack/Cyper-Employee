package cn.caijiajia.channelcoreapi.processor.repay.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 渠道代扣基础处理
 *
 * @author liuchenglong
 * @date 2025-10-10 16:36
 */
@Component
public abstract class BaseGuaranteeDeductProcess extends BaseProcess<RepaySubmitContext> {

    @Autowired
    protected RepaySubmitService repaySubmitService;
    @Autowired
    protected ChannelConfigService channelConfigService;
    @Autowired
    protected RepayPlanQueryService repayPlanQueryService;

    /**
     * 异常处理
     * 通用异常处理，更新数据库为失败，记录code及msg
     * 特殊节点自行处理。
     *
     * @param processContext 流程对象
     * @param bizData        业务数据
     * @param exception      异常
     */
    @Override
    protected void handException(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData, Exception exception) {
        // 业务流结束
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        repaySubmitBO.setCode(ResponseEnum.REPAY_SUBMIT_ERROR);
        repaySubmitBO.setMsg(StringUtils.isNotBlank(exception.getMessage()) ? exception.getMessage() : RepayStatusEnum.SUBMIT_FAILED.getMessage());
        repaySubmitBO.setRepayStatus(RepayStatusEnum.SUBMIT_FAILED);

        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;
            repaySubmitBO.setCode(ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode()));
            repaySubmitBO.setMsg(StringUtils.isNotBlank(apiBizException.getErrorMsg()) ? repaySubmitBO.getCode().getMsg() + "-" + apiBizException.getErrorMsg() : repaySubmitBO.getCode().getMsg());
        }
        repaySubmitService.repayUpdate(repaySubmitBO);
    }

    /**
     * 上下文加载检查
     * 异步任务提交或节点重启场景下重新执行processor前置检查
     *
     * @param repaySubmitContext 上下文对象
     */
    protected void loadCheck(RepaySubmitContext repaySubmitContext) {
        if (repaySubmitContext.getRepaySubmitBO() == null) {
            RepayRecordBO repayRecordBO = repaySubmitService.queryByChannelRepaySerial(repaySubmitContext.getChannel(), repaySubmitContext.getChannelRepaySerial());
            repaySubmitContext.setRepaySubmitBO(RepayMapping.INSTANCE.convertRepaySubmitBO(repayRecordBO));
        }
        if (repaySubmitContext.getRepayConfig() == null) {
            repaySubmitContext.setRepayConfig(channelConfigService.getRepayConfig(repaySubmitContext.getChannel()));
        }
    }

    /**
     * 根据还款流水号更新还款记录
     *
     * @param repaySubmitBO 还款记录更新对象
     */
    protected void repayUpdate(RepaySubmitBO repaySubmitBO) {
        repaySubmitService.repayUpdate(repaySubmitBO);
    }
}
