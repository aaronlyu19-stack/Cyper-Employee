package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.BindCardTransBO;
import cn.caijiajia.channelcoreapi.processor.bindcard.BindCardContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.card.BindCardService;
import cn.caijiajia.channelcoreapi.service.card.CheckBindCardService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 绑卡申请
 *
 * @author 黄士民
 * @date 2025/1/21 16:18
 */
@Service
public class BindCardApiHandlerImpl implements IApiHandler<BindCardReq, BindCardResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private BindCardService bindCardService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    protected UserService userService;
    @Autowired
    private CheckBindCardService checkBindCardService;

    @Autowired
    private LendRecordService lendRecordService;

    @Override
    public String method() {
        return Method.BIND_CARD.getMethod();
    }

    @Override
    public BindCardResp handle(BindCardReq bindCardReq) {
        final String channel = bindCardReq.getChannel();
        String cuid = bindCardReq.getCuid();
        final String channelCreditSerial = bindCardReq.getChannelCreditSerial();
        if (StringUtils.isAllBlank(cuid, channelCreditSerial) && StringUtils.isNotBlank(bindCardReq.getChannelLendSerial()) && Indicator.isTrue(bindCardReq.getFindUserByChannelLendSerial())) {
            LendRecord lendRecordBO = lendRecordService.queryByChannelParam(channel, bindCardReq.getChannelLendSerial(), null);
            cuid = Optional.ofNullable(lendRecordBO).map(LendRecord::getCuid).orElse(null);
        }
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(cuid, channelCreditSerial), "用户id和授信流水号不能同时为空");
        // 设置用户id
        final UserMapping userMapping = userService.getUserMapping(channel, cuid, channelCreditSerial);
        if (userMapping != null) {
            bindCardReq.setUid(userMapping.getUid());
            bindCardReq.setCuid(userMapping.getCuid());
        }

        if(Objects.isNull(bindCardReq.getBindScene())){
            // 绑卡场景为传值的场景,判断卡是否绑过payment,绑过则为借款绑卡
            List<BindCardTransBO> bindCardTransBOS = checkBindCardService.queryBindCardSuccessTrans(bindCardReq.getChannel(), bindCardReq.getBankCardNo(), bindCardReq.getUid(), null, null);
            bindCardReq.setBindScene(CollectionUtils.isEmpty(bindCardTransBOS) ? BindCardScene.BIND_CARD : BindCardScene.LEND);
        }
        ValidateUtil.checkArgument(Objects.nonNull(bindCardReq.getBindScene()), ResponseEnum.PARAM_ERROR, "绑卡场景不能为空");

        // 并发控制
        final String bindSerial = bindCardReq.getChannelBindCardSerial();
        final String lockKey = String.format(LockKey.BIND_CARD_LOCK_KEY, bindSerial, channel);
        return lockService.lock(lockKey, () -> {
            BindCardApiHandlerImpl proxy = (BindCardApiHandlerImpl) AopContext.currentProxy();
            return proxy.bindCard(bindCardReq);
        });
    }

    /**
     * 执行绑卡流程
     *
     * @param bindCardReq 绑卡请求
     * @return BindCardResp
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_CARD, respFunction = "fillTrackingByBindCardResp")
    public BindCardResp bindCard(@TrackingParam(method = "fillTrackingByBindCardReq") BindCardReq bindCardReq) {
        String bindSerial = bindCardReq.getChannelBindCardSerial();
        // 幂等检查
        BindCardResp bindCardResp = bindCardService.checkBindCardIdempotent(bindCardReq.getChannel(), bindCardReq.getCuid(), bindSerial);
        if (bindCardResp != null) {
            return bindCardResp;
        }
        // 构建业务流上下文
        BindCardContext bindCardContext = BindCardMapping.INSTANCE.convertBindCardContext(bindCardReq);
        ValidateUtil.validate(bindCardContext);
        final BindCardBO bindCardBO = bindCardContext.getBindCardBO();
        // 执行业务流
        String bindCardFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(method());
        BizflowResp<BindCardContext> bindCardFlowResp = bizFlowService.runBizFlowV5(bindCardFlowKey, bindSerial, bindCardContext, null);
        return Optional.ofNullable(bindCardFlowResp)
                .map(resp -> BindCardMapping.INSTANCE.convertBindCardResp(bindCardBO))
                .orElseGet(() -> buildErrorBindCardResp(bindSerial));
    }

    /**
     * 构建异常绑卡响应
     *
     * @param bindSerial 绑卡流水
     * @return BindCardResp
     */
    private BindCardResp buildErrorBindCardResp(String bindSerial) {
        return (BindCardResp) new BindCardResp()
                .setChannelBindCardSerial(bindSerial)
                .setBindStatus(BindCardStatus.F)
                .setCode(ResponseEnum.SYS_ERROR.getCode())
                .setMsg(ResponseEnum.SYS_ERROR.getMsg());
    }

    @Override
    public Class<BindCardReq> requestClass() {
        return BindCardReq.class;
    }
}
