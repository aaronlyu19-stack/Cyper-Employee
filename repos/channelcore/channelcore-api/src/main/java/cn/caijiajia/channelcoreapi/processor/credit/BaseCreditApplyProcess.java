package cn.caijiajia.channelcoreapi.processor.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 进件统一异常处理
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Slf4j
@Component
public abstract class BaseCreditApplyProcess extends BaseProcess<CreditApplyContext> {

    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private ChannelConfigService channelConfigService;

    @Override
    protected void handException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        // 组装授信结果
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
        super.setResultWithException(creditApplyBO, exception);
        // 更新授信记录
        creditApplyService.updateApplyRecord(creditApplyBO);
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
