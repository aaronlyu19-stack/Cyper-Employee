package cn.caijiajia.channelcoreapi.service.tracking;

import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardConfirmReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardConfirmResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.constants.card.PaymentBindCardCode;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.BindCardSubmitBO;
import cn.caijiajia.channelcoreapi.domain.tracking.TrackingBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 绑卡埋点服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/26
 */
@Slf4j
@Service
public class BindCardTrackingService implements InitializingBean {

    @Autowired
    private TrackingService trackingService;

    @Override
    public void afterPropertiesSet() throws Exception {
        trackingService.FUNCTION_MAP.put("fillTrackingByBindCardReq", (trackingBO, bindCardReq) -> this.fillTrackingByBindCardReq(trackingBO, (BindCardReq) bindCardReq));
        trackingService.FUNCTION_MAP.put("fillTrackingByBindCardResp", (trackingBO, bindCardResp) -> this.fillTrackingByBindCardResp(trackingBO, (BindCardResp) bindCardResp));
        trackingService.FUNCTION_MAP.put("fillTrackingByBindCardBO", (trackingBO, bindCardBO) -> this.fillTrackingByBindCardBO(trackingBO, (BindCardBO) bindCardBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByBindCardSubmitBO", (trackingBO, bindCardSubmitBO) -> this.fillTrackingByBindCardSubmitBO(trackingBO, (BindCardSubmitBO) bindCardSubmitBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByBindCardConfirmReq", (trackingBO, bindCardConfirmReq) -> this.fillTrackingByBindCardConfirmReq(trackingBO, (BindCardConfirmReq) bindCardConfirmReq));
        trackingService.FUNCTION_MAP.put("fillTrackingByBindCardConfirmResp", (trackingBO, bindCardConfirmResp) -> this.fillTrackingByBindCardConfirmResp(trackingBO, (BindCardConfirmResp) bindCardConfirmResp));
    }

    /**
     * 填充埋点对象by bindCardConfirmResp
     *
     * @param trackingBO          埋点对象
     * @param bindCardConfirmResp 绑卡确认结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByBindCardConfirmResp(TrackingBO trackingBO, BindCardConfirmResp bindCardConfirmResp) {
        trackingBO.setBizSerial(bindCardConfirmResp.getChannelBindCardSerial());
        trackingBO.setUid(bindCardConfirmResp.getUid());
        trackingBO.setCode(ResponseEnum.getErrorResponseEnum(bindCardConfirmResp.getCode()));
        trackingBO.setMsg(bindCardConfirmResp.getMsg());
        Optional.ofNullable(bindCardConfirmResp.getBindCardScene()).map(BindCardScene::name).ifPresent(trackingBO::setType);
        Optional.ofNullable(bindCardConfirmResp.getSignStatus()).map(SignStatus::name).ifPresent(trackingBO::setStatus);
        return trackingBO;
    }

    /**
     * 填充埋点对象by BindCardConfirmReq
     *
     * @param trackingBO         埋点对象
     * @param bindCardConfirmReq 绑卡确认请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByBindCardConfirmReq(TrackingBO trackingBO, BindCardConfirmReq bindCardConfirmReq) {
        trackingBO.setChannel(bindCardConfirmReq.getChannel());
        return trackingBO;
    }

    /**
     * 填充埋点对象by BindCardSubmitBO
     *
     * @param trackingBO       埋点对象
     * @param bindCardSubmitBO 绑卡提交结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByBindCardSubmitBO(TrackingBO trackingBO, BindCardSubmitBO bindCardSubmitBO) {
        if (PaymentBindCardCode.paymentBindCardSuccess(bindCardSubmitBO.getHbCode())) {
            trackingBO.setStatus(BindCardStatus.S.name());
            trackingBO.setCode(ResponseEnum.SUCCESS);
            trackingBO.setMsg(BindCardStatus.S.getDesc());
        } else {
            trackingBO.setStatus(BindCardStatus.F.name());
            trackingBO.setCode(ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
            trackingBO.setMsg(StringUtils.defaultIfBlank(bindCardSubmitBO.getMessage(), ResponseEnum.BIND_CARD_SMS_SEND_ERROR.getMsg()));
        }
        return trackingBO;
    }

    /**
     * 填充埋点对象by bindCardBO
     *
     * @param trackingBO 埋点对象
     * @param bindCardBO 绑卡对象
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByBindCardBO(TrackingBO trackingBO, BindCardBO bindCardBO) {
        trackingBO.setChannel(bindCardBO.getChannel());
        trackingBO.setBizSerial(bindCardBO.getChannelBindCardSerial());
        trackingBO.setUid(bindCardBO.getUid());
        trackingBO.setCode(bindCardBO.getCode());
        trackingBO.setMsg(bindCardBO.getMsg());
        Optional.ofNullable(bindCardBO.getBindScene()).map(BindCardScene::name).ifPresent(trackingBO::setType);
        Optional.ofNullable(bindCardBO.getBindStatus()).map(BindCardStatus::name).ifPresent(trackingBO::setStatus);
        return trackingBO;
    }

    /**
     * 填充埋点对象by AccessResp
     *
     * @param trackingBO   埋点对象
     * @param bindCardResp 绑卡结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByBindCardResp(TrackingBO trackingBO, BindCardResp bindCardResp) {
        trackingBO.setCode(ResponseEnum.getErrorResponseEnum(bindCardResp.getCode()));
        trackingBO.setMsg(bindCardResp.getMsg());
        Optional.ofNullable(bindCardResp.getBindStatus()).map(BindCardStatus::name).ifPresent(trackingBO::setStatus);
        return trackingBO;
    }

    /**
     * 填充埋点对象by BindCardReq
     *
     * @param trackingBO  埋点对象
     * @param bindCardReq 绑卡请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByBindCardReq(TrackingBO trackingBO, BindCardReq bindCardReq) {
        trackingBO.setChannel(bindCardReq.getChannel());
        trackingBO.setBizSerial(bindCardReq.getChannelBindCardSerial());
        trackingBO.setUid(bindCardReq.getUid());
        Optional.ofNullable(bindCardReq.getBindScene()).map(BindCardScene::name).ifPresent(trackingBO::setType);
        return trackingBO;
    }

}
