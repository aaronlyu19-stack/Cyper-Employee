package cn.caijiajia.channelcoreapi.processor.repay.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.repay.GuaranteeDeductStatus;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.repay.GuaranteeDeductQueryGwResult;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 融担渠道代扣查询
 *
 * @author liuchenglong
 * @date 2025-10-10 17:06
 */
@Slf4j
@Service
public class GuaranteeDeductQueryProcess extends BaseGuaranteeDeductProcess {

    @Autowired
    private ChannelGwService channelGwService;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        super.loadCheck(bizData);
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        final RepayConfig repayConfig = bizData.getRepayConfig();
        String channel = repaySubmitBO.getChannel();
        String guaranteeDeductQueryUrl = repayConfig.getGuaranteeDeductQueryUrl();

        if (StringUtils.isBlank(guaranteeDeductQueryUrl)) {
            log.info("渠道代扣查询地址未做配置，默认无需查询，channel:{}", channel);
            return createSuccessProcessResult();
        }

        GuaranteeDeductQueryGwResult deductQueryGwResult = channelGwService.sendMsg(
                channel,
                guaranteeDeductQueryUrl,
                repaySubmitBO,
                GuaranteeDeductQueryGwResult.class
        );

        if (deductQueryGwResult == null
                || !ChannelGwStatus.SUCCESS.equals(deductQueryGwResult.getStatus())
                || !GuaranteeDeductStatus.isTerminalStatus(deductQueryGwResult.getDeductStatus())) {
            return createPausedProcessResult("融担渠道代扣查询结果未明");
        }

        if (GuaranteeDeductStatus.SUCCESS.equals(deductQueryGwResult.getDeductStatus())) {
            int deductSuccessAmount = Optional.ofNullable(deductQueryGwResult.getDeductSuccessAmount())
                    .orElse(repaySubmitBO.getRepayAmount());
            repaySubmitBO.setRepayStatus(RepayStatusEnum.SUCCESS);
            repaySubmitBO.setIncomeAmount(deductSuccessAmount);
            repaySubmitBO.setMsg("成功");
        } else if (GuaranteeDeductStatus.FAIL.equals(deductQueryGwResult.getDeductStatus())) {
            repaySubmitBO.setRepayStatus(RepayStatusEnum.FAILED);
            String msg = StringUtils.isNotBlank(deductQueryGwResult.getRetMsg()) ? deductQueryGwResult.getRetMsg() : "代扣失败";
            repaySubmitBO.setMsg(msg);
        }

        super.repayUpdate(repaySubmitBO);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "融担渠道代扣查询";
    }

    @Override
    protected boolean retryOnException(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData, Exception exception) {
        return true;
    }
}
