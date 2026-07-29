package cn.caijiajia.channelcoreapi.processor.repay.multiple;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepaySubmitBusinessType;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;

/**
 * 还款提交
 * 还款试算、还款提交、启动异步流程
 * @author: wuqingwu
 * @create: 2025/02/13 19:25
 */
@Service
public class SyncRepayResultProcess extends BaseRepayMultipleSubmitProcess{
    @Autowired
    @Qualifier("repayApplySubmitExecutor")
    private ThreadPoolTaskExecutor repayApplySubmitExecutor;

    @Override
    public ProcessResult process(ProcessContext<RepayMultipleSubmitContext> processContext, RepayMultipleSubmitContext bizData) {
        super.loadCheck(bizData);
        final RepayMultipleSubmitBO repayMultipleSubmitBO = bizData.getRepayMultipleSubmitBO();
        // 账务回灌模式直接调用RE同步提交还款
        if (repayMultipleSubmitBO.getRepaySubmitBusinessType() == RepaySubmitBusinessType.REPAT_PLAN_PULLED) {
            String channelRepayResult = repayMultipleSubmitBO.getChannelRepayResult();
            // 渠道放款失败直接落表返回成功
            if (StringUtils.equalsAny(channelRepayResult, RepayStatusEnum.FAILED.name())) {
                repayMultipleSubmitBO.setRepayStatus(RepayStatusEnum.FAILED);
                repaySubmitService.repayUpRepayStatus(repayMultipleSubmitBO);
            }
            // 渠道放款成功,调用还款额度恢复接口
            if (StringUtils.equalsAny(channelRepayResult, RepayStatusEnum.SUCCESS.name()
                    ,RepayStatusEnum.PART_SUCCESS.name())) {
                boolean isSuccess = repaySubmitService.repayLimitRecover(repayMultipleSubmitBO);
                repaySubmitService.repayUpRepayStatus(repayMultipleSubmitBO);
                if (!isSuccess) {
                    return createPausedProcessResult("渠道放款成功,通知RE额度恢复失败需要重试");
                }
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "还款提交";
    }
}
