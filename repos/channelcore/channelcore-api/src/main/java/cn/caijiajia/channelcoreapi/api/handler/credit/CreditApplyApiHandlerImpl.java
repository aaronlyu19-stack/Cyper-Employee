package cn.caijiajia.channelcoreapi.api.handler.credit;

import java.time.LocalDateTime;

import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyBusinessType;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.CreditApplyMapping;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.hutool.core.util.ObjectUtil;

/**
 * <pre>
 * 进件接口服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
@Service
public class CreditApplyApiHandlerImpl implements IApiHandler<CreditApplyReq, CreditApplyResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    @Qualifier("creditApplySubmitExecutor")
    private ThreadPoolTaskExecutor creditApplySubmitExecutor;

    @Value("${channel.system.org:HB}")
    private String systemOrg;

    @Override
    public String method() {
        return Method.CREDIT_APPLY.getMethod();
    }

    @Override
    public CreditApplyResp handle(CreditApplyReq creditApplyReq) {
        // 构建上下文对象
        CreditApplyContext creditApplyContext = CreditApplyMapping.INSTANCE.convertCreditApplyContext(creditApplyReq);
        CreditApplyApiHandlerImpl proxy = (CreditApplyApiHandlerImpl) AopContext.currentProxy();
        final CreditApplyBO creditApplyBO = proxy.doCreditApply(creditApplyContext.getCreditApplyBO(), creditApplyContext);
        return CreditApplyMapping.INSTANCE.convertCreditApplyResponse(creditApplyBO);
    }

    /**
     * 进件申请
     *
     * @param creditApplyBO      进件请求
     * @param creditApplyContext 进件请求上下文
     * @return CreditApplyResp
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY, respFunction = "fillTrackingByCreditApplyBO")
    public CreditApplyBO doCreditApply(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO, CreditApplyContext creditApplyContext) {
        creditApplyContext.setChannelAccessSerial(creditApplyBO.getLawId());
        creditApplyBO.setCreditSubmitTime(ObjectUtil.defaultIfNull(creditApplyBO.getCreditSubmitTime(), LocalDateTime.now()));
        ValidateUtil.validate(creditApplyContext);
        final String channel = creditApplyContext.getChannel();
        final String applySerial = creditApplyContext.getApplySerial();
        // 并发控制
        return lockService.lock(String.format(LockKey.CREDIT_APPLY_LOCK_KEY, channel, applySerial), () -> {
            //  幂等检查
            final CreditApplyRecord creditApplyRecord = creditApplyService.checkCreditApplyIdempotent(channel, applySerial);
            if (creditApplyRecord != null) {
                creditApplyBO.setCreditApplyStatus(creditApplyRecord.getCreditStatus());
                creditApplyBO.setCode(creditApplyRecord.getCode());
                creditApplyBO.setMsg(creditApplyRecord.getMessage());
                return creditApplyBO;
            }
            // 执行bizFlow
            String bizKeyFlow = channelConfigService.getBizFlowKeyMapping().get(this.method());
            final BizflowResp<CreditApplyContext> bizFlowResp = bizFlowService.runBizFlowV5(bizKeyFlow, creditApplyBO.getLawId(), creditApplyContext, null);
            if (bizFlowResp == null) {
                creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
                creditApplyBO.setCode(ResponseEnum.SYS_ERROR);
                creditApplyBO.setMsg(ResponseEnum.SYS_ERROR.getMsg());
            } else {
                // 融担业务 增加进件撞库流程
                if (CreditApplyBusinessType.GUARANTEE_RISK_AUDIT.equals(creditApplyBO.getCreditApplyBusinessType())) {
                    if (CreditApplyStatus.PROCESSING.equals(creditApplyContext.getCreditApplyBO().getCreditApplyStatus())) {
                        ThreadUtil.execute(creditApplySubmitExecutor,
                                () -> bizFlowService.callBackBizFlowV2(creditApplyBO.getLawId(), bizKeyFlow, bizFlowResp.getFacts()),
                                bizKeyFlow);
                    }
                }
            }
            return creditApplyBO;
        });
    }


    @Override
    public Class<CreditApplyReq> requestClass() {
        return CreditApplyReq.class;
    }

}
