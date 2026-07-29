package cn.caijiajia.channelcoreapi.api.handler.credit;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.convertor.CreditApplyMapping;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 单笔单批进件服务
 * </pre>
 *
 * @author liuchenglong
 * @date 2025-04-25 14:42
 */
@Service
public class SingleBatchCreditApplyApiHandlerImpl implements IApiHandler<CreditApplyReq, CreditApplyResp> {
    @Autowired
    private LockService lockService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private UserService userService;
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;

    @Override
    public String method() {
        return Method.SINGLE_CREDIT_APPLY.getMethod();
    }

    @Override
    public CreditApplyResp handle(CreditApplyReq creditApplyReq) {
        // 构建上下文对象
        CreditApplyContext creditApplyContext = CreditApplyMapping.INSTANCE.convertCreditApplyContext(creditApplyReq);
        SingleBatchCreditApplyApiHandlerImpl proxy = (SingleBatchCreditApplyApiHandlerImpl) AopContext.currentProxy();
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
            String uid = userService.getUid(channel, creditApplyBO.getCuid()).orElse(null);
            if (StringUtils.isBlank(uid)) {
                // 用户不存在，发起正常授信流程
                return runNormalCreditProcess(creditApplyBO, creditApplyContext);
            }
            creditApplyBO.setUid(uid);
            // =============== 账户状态 ===============
            UserBO userBO = userService.getUserInfoUidAndChannel(uid, creditApplyBO.getChannel());
            UserStatus userStatus = Optional.ofNullable(userBO).map(UserBO::getStatus).orElse(null);
            if (userStatus != null && userService.isUserUnavailable(userBO)) {
                // 用户状态注销,发起正常授信流程
                return runNormalCreditProcess(creditApplyBO, creditApplyContext);
            }
            // =============== 检查额度 ===============
            RiskAccountLimitBO riskAccountLimit = riskAccountService.queryRiskAccountLimit(channel, uid);
            AccountStatus accountStatus = Optional.ofNullable(riskAccountLimit).map(RiskAccountLimitBO::getAccountStatus).orElse(null);
            // 账户无效
            boolean inactive = accountStatus != null && Objects.equals(accountStatus, AccountStatus.INACTIVE);
            if (riskAccountLimit == null || inactive || riskAccountLimit.getRiskAvailableAcl() == null || riskAccountLimit.getRiskAvailableAcl() == 0) {
                // 没有拍拍渠道的额度账户 or 账户无效 or 无可用额度,发起正常授信流程
                return runNormalCreditProcess(creditApplyBO, creditApplyContext);
            }
            // 授信申请金额为空
            if (creditApplyBO.getAmount() == null) {
                creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
                creditApplyBO.setCode(ResponseEnum.PARAM_ERROR);
                creditApplyBO.setMsg("授信申请金额为空");
                return creditApplyBO;
            }
            // 执行单笔单批授信业务流
            String bizKeyFlow = channelApiConfigs.getBizFlowKeyMapping().get(method());
            final BizflowResp<CreditApplyContext> bizFlowResp = bizFlowService.runBizFlowV5(bizKeyFlow, creditApplyBO.getLawId(), creditApplyContext, null);
            if (bizFlowResp == null) {
                creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL)
                        .setCode(ResponseEnum.SYS_ERROR)
                        .setMsg(ResponseEnum.SYS_ERROR.getMsg());
            }
            return creditApplyBO;
        });
    }

    /**
     * 正常授信流程
     *
     * @param creditApplyBO      进件请求
     * @param creditApplyContext 进件请求上下文
     * @return CreditApplyBO
     */
    private CreditApplyBO runNormalCreditProcess(CreditApplyBO creditApplyBO, CreditApplyContext creditApplyContext) {
        // 执行bizFlow
        String bizKeyFlow = channelApiConfigs.getBizFlowKeyMapping().get(Method.CREDIT_APPLY.getMethod());
        final BizflowResp<CreditApplyContext> bizFlowResp = bizFlowService.runBizFlowV5(bizKeyFlow, creditApplyBO.getLawId(), creditApplyContext, null);
        if (bizFlowResp == null) {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL)
                    .setCode(ResponseEnum.SYS_ERROR)
                    .setMsg(ResponseEnum.SYS_ERROR.getMsg());
        }
        return creditApplyBO;
    }

    @Override
    public Class<CreditApplyReq> requestClass() {
        return CreditApplyReq.class;
    }
}
