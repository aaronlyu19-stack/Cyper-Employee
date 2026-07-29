package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeBO;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepayPlanService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 借款还款计划通知
 *
 * @author liuchenglong
 * @date 2025-04-17 10:40
 */
@Slf4j
@Service
public class LendRepayPlanNoticeProcess extends BaseLendSubmitProcess {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private LendRecordService lendRecordService;
    
    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        loadIfAbsent(lendSubmitContext);
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        LendConfig lendConfig = lendSubmitContext.getLendConfig();
        // 借款不成功，不推送；未配置还款计划回调地址的，不推送；还款计划已推送过，不再推送
        if (!Objects.equals(lendSubmitBO.getLendStatus(), LendStatus.SUCCESS)
                || StringUtils.isBlank(lendConfig.getRepayPlanNotify())
                || Indicator.isTrue(lendSubmitBO.getRepayPlanNotice())) {
            log.info("无需执行借款还款计划通知，lendSerial:{},lendStatus:{},repayPlanNotice:{},repayPlanNotify:{}",
                    lendSubmitBO.getLendSerial(), lendSubmitBO.getLendStatus(),
                    lendSubmitBO.getRepayPlanNotice(), lendConfig.getRepayPlanNotify());
            return createSuccessProcessResult();
        }

        RepayPlanNoticeBO repayPlanNoticeBO = LendMapping.INSTANCE.convertToRepayPlanNoticeSendBO(lendSubmitBO);
        BaseChannelGwResult baseChannelGwResult = repayPlanService.repayPlanNotice(lendConfig.getRepayPlanNotify(), repayPlanNoticeBO);
        if (baseChannelGwResult != null && ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus())) {
            lendSubmitBO.setRepayPlanNotice(Indicator.Y);
            lendRecordService.updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
            return createSuccessProcessResult();

        }
        return createPausedProcessResult("借款还款计划推送未成功，等待重试");
    }

    @Override
    protected boolean retryOnException(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext, Exception exception) {
        return true;
    }

    @Override
    public String getName() {
        return "借款还款计划通知";
    }
}
