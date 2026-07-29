package cn.caijiajia.channelcoreapi.processor.repay.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.repay.GuaranteeDeductStatus;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.repay.GuaranteeDeductApplyGwResult;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 融担渠道代扣申请
 *
 * @author liuchenglong
 * @date 2025-10-10 16:42
 */
@Service
public class GuaranteeDeductApplyProcess extends BaseGuaranteeDeductProcess {

    @Autowired
    private ChannelGwService channelGwService;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        super.loadCheck(bizData);
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        final RepayConfig repayConfig = bizData.getRepayConfig();
        String channel = repaySubmitBO.getChannel();
        String guaranteeDeductApplyUrl = repayConfig.getGuaranteeDeductApplyUrl();

        if (RepayStatusEnum.SUBMIT_SUCCESS.equals(repaySubmitBO.getRepayStatus())) {
            // 提交成功，不继续执行
            return createSuccessProcessResult();
        }

        GuaranteeDeductApplyGwResult deductApplyGwResult = channelGwService.sendMsg(channel, guaranteeDeductApplyUrl, repaySubmitBO, GuaranteeDeductApplyGwResult.class);

        if (deductApplyGwResult == null
                || ChannelGwStatus.FAIL.equals(deductApplyGwResult.getStatus())
                || GuaranteeDeductStatus.FAIL.equals(deductApplyGwResult.getDeductStatus())) {
            String msg = deductApplyGwResult != null && deductApplyGwResult.getRetMsg() != null ? deductApplyGwResult.getRetMsg() : "代扣申请失败";
            throw new ApiBizException(ResponseEnum.REPAY_SUBMIT_ERROR, msg);
        }

        repaySubmitBO.setCode(ResponseEnum.SUCCESS);
        repaySubmitBO.setMsg("代扣申请提交成功");
        repaySubmitBO.setRepayStatus(RepayStatusEnum.SUBMIT_SUCCESS);
        super.repayUpdate(repaySubmitBO);

        return createCallbackProcessResult("代扣申请提交成功，等待异步查询");
    }

    @Override
    public String getName() {
        return "融担渠道代扣申请";
    }
}
