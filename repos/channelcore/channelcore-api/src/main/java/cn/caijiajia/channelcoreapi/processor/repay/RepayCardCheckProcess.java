package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.ReBindCardCheckBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.service.card.CheckBindCardService;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款卡校验处理
 * 校验是否需要二次绑卡
 *
 * @author: wuqingwu
 * @create: 2025/02/13 19:21
 */
@Service
public class RepayCardCheckProcess extends BaseRepaySubmitProcess {

    @Autowired
    private CheckBindCardService checkBindCardService;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        RepayConfig repayConfig = bizData.getRepayConfig();
        BindCardBO repayCardBo = bizData.getRepayCardBo();
        //校验是否需要绑卡
        RepayCardCheckProcess proxy = (RepayCardCheckProcess) AopContext.currentProxy();
        final boolean needReBindCard = proxy.needReBindCard(repaySubmitBO, repayCardBo, repayConfig);
        if (!needReBindCard) {
            return resultDeal(processContext, false, RepayStatusEnum.PROCESSING, repaySubmitBO);
        }
        return resultDeal(processContext, true, RepayStatusEnum.PRE_PROCESSING, repaySubmitBO);
    }

    /**
     * 判断是否需要还款二次绑卡
     *
     * @param repaySubmitBO 还款请求
     * @param repayConfig   还款配置
     * @param repayCardBo   还款卡
     * @return boolean
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_CARD_BIND_CHECK)
    public boolean needReBindCard(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepaySubmitBO repaySubmitBO, BindCardBO repayCardBo, RepayConfig repayConfig) {
        if (repayCardBo != null && Indicator.isTrue(repayCardBo.getCardDataSync())) {
            // 绑卡协议同步场景，不需要二次绑卡
            return false;
        }
        ReBindCardCheckBO reBindCardCheckBO = RepayMapping.INSTANCE.convertReBindCardCheckBO(repaySubmitBO, repayConfig.getRepaySecondBindCardMode());
        return checkBindCardService.needReBindCard(reBindCardCheckBO);
    }

    private ProcessResult resultDeal(ProcessContext<RepaySubmitContext> processContext, boolean result, RepayStatusEnum repayStatusEnum, RepaySubmitBO repaySubmitBO) {
        processContext.getFacts().put(BizFactConstant.NEED_RE_BIND_CARD.getCode(), result);
        repaySubmitBO.setRepayStatus(repayStatusEnum);
        repaySubmitService.repayStatusUpdate(repaySubmitBO.getChannel(), repaySubmitBO.getRepaySerial(), repayStatusEnum);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "还款卡校验处理";
    }
}
