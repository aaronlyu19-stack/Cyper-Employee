package cn.caijiajia.channelcoreapi.processor.credit.supplement;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 补件基础流程
 *
 * @author liuchenglong
 * @date 2025-04-29 14:00
 */
@Slf4j
@Service
public abstract class BaseCreditSupplementProcess extends BaseProcess<CreditApplyContext> {
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private ChannelConfigService channelConfigService;

    @Override
    protected void handException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        if (this.retryOnException(processContext, creditApplyContext, exception)) {
            return;
        }
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        this.loadCheck(creditApplyContext);
        final CreditApplyRecord creditApplyRecord = creditQueryService.findApplyRecord(creditApplyContext.getChannel(), creditApplyContext.getApplySerial());
        // 进件最多重试3天
        return creditApplyRecord != null
                && LocalDateTime.now().isBefore(DateUtil.plus(creditApplyRecord.getCreatedAt(), 3, ChronoUnit.DAYS));
    }

    /**
     * 上下文加载检查
     * 异步任务提交或节点重启场景下重新执行processor前置检查
     *
     * @param creditApplyContext 进件上下文业务对象
     */
    protected void loadCheck(CreditApplyContext creditApplyContext) {
        if (creditApplyContext == null) {
            throw new IllegalArgumentException("creditApplyContext cannot be null");
        }
        // 加载进件业务对象
        CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        if (creditApplyBO == null) {
            creditApplyBO = creditApplyService.loadCreditApplyBO(creditApplyContext.getChannel(), creditApplyContext.getApplySerial());
            creditApplyContext.setCreditApplyBO(creditApplyBO);
            creditApplyContext.setChannel(creditApplyBO.getChannel());
            creditApplyContext.setApplySerial(creditApplyBO.getApplySerial());
        }
        // 加载进件配置
        CreditConfig creditConfig = creditApplyContext.getCreditConfig();
        if (creditConfig == null) {
            creditConfig = channelConfigService.getCreditConfig(creditApplyContext.getChannel());
            creditApplyContext.setCreditConfig(creditConfig);
        }
    }
}
