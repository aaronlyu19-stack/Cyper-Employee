package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardConfirmReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardConfirmResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.constants.*;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardConfirmBO;
import cn.caijiajia.channelcoreapi.service.card.BindCardService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 绑卡确认接口
 *
 * @author 黄士民
 * @date 2025/1/21 16:23
 */
@Service
public class ConfirmCardApiHandlerImpl implements IApiHandler<BindCardConfirmReq, BindCardConfirmResp> {


    @Autowired
    private LockService lockService;
    @Autowired
    private BindCardService bindCardService;
    @Autowired
    private BizFlowService bizFlowService;

    @Override
    public String method() {
        return Method.CONFIRM_CARD.getMethod();
    }

    @Override
    public BindCardConfirmResp handle(BindCardConfirmReq bindCardConfirmReq) {
        String lockKey = String.format(LockKey.CONFIRM_BIND_CARD_LOCK_KEY, bindCardConfirmReq.getChannel(), StringUtils.defaultIfBlank(bindCardConfirmReq.getTransSerial(), bindCardConfirmReq.getChannelBindCardSerial()));
        return lockService.lock(lockKey, () -> {
            ConfirmCardApiHandlerImpl proxy = (ConfirmCardApiHandlerImpl) AopContext.currentProxy();
            return proxy.confirmCard(bindCardConfirmReq);
        });
    }

    /**
     * 确认绑卡
     *
     * @param bindCardConfirmReq 绑卡确认请求
     * @return BindCardConfirmResp
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_CARD_SIGN, respFunction = "fillTrackingByBindCardConfirmResp")
    public BindCardConfirmResp confirmCard(@TrackingParam(method = "fillTrackingByBindCardConfirmReq") BindCardConfirmReq bindCardConfirmReq) {
        final String channel = bindCardConfirmReq.getChannel();
        final String bindSerial = bindCardConfirmReq.getChannelBindCardSerial();
        final String transSerial = bindCardConfirmReq.getTransSerial();
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(transSerial, bindSerial), "绑卡流水号和验证流水号不能同时为空");

        // 查询绑卡记录
        BindCardConfirmResp confirmResp = bindCardService.queryBindCardConfirmResult(channel, bindSerial, transSerial);
        if (confirmResp == null) {
            // 无绑卡记录
            return (BindCardConfirmResp) new BindCardConfirmResp()
                    .setChannelBindCardSerial(bindSerial)
                    .setSignStatus(SignStatus.F)
                    .setCode(ResponseEnum.BIND_CARD_RECORD_NOT_EXIST.getCode())
                    .setMsg(ResponseEnum.BIND_CARD_RECORD_NOT_EXIST.getMsg());
        }
        // 绑卡已签约-幂等
        if (confirmResp.getSignStatus() != null && confirmResp.getSignStatus().isFinalStatus()) {
            return confirmResp;
        }
        // 回调bizflow
        BindCardConfirmBO bindCardConfirmBO = BindCardMapping.INSTANCE.convertConfirmBindCardBO(bindCardConfirmReq);
        bindCardConfirmBO.setChannelBindCardSerial(confirmResp.getChannelBindCardSerial());
        bindCardConfirmBO.setTransSerial(confirmResp.getTransSerial());
        ValidateUtil.validate(bindCardConfirmBO);
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFactConstant.BIND_CARD_CONFIRM.getCode(), Indicator.Y.name());
        facts.put(BizFactConstant.BIND_CARD_CONFIRM_IN_BO.getCode(), bindCardConfirmBO);
        bizFlowService.callBackBizFlowV2(bindCardConfirmBO.getChannelBindCardSerial(), facts);
        // 查询绑卡结果
        return bindCardService.queryBindCardConfirmResult(channel, bindSerial, transSerial);
    }

    @Override
    public Class<BindCardConfirmReq> requestClass() {
        return BindCardConfirmReq.class;
    }
}
