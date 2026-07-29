package cn.caijiajia.channelcoreapi.service.tracking;

import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingBizCode;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.domain.tracking.TrackingBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 撞库埋点服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/26
 */
@Slf4j
@Service
public class AccessTrackingService implements InitializingBean {

    @Autowired
    private TrackingService trackingService;

    @Override
    public void afterPropertiesSet() throws Exception {
        trackingService.FUNCTION_MAP.put("fillTrackingByAccessBO", (trackingBO, accessBo) -> this.fillTrackingByAccessBO(trackingBO, (AccessBO) accessBo));
        trackingService.FUNCTION_MAP.put("fillTrackingByAccessReq", (trackingBO, accessReq) -> this.fillTrackingByAccessReq(trackingBO, (AccessReq) accessReq));
        trackingService.FUNCTION_MAP.put("fillTrackingByAccessResp", (trackingBO, accessResp) -> this.fillTrackingByAccessResp(trackingBO, (AccessResp) accessResp));
        trackingService.FUNCTION_MAP.put("fillTrackingByRiskAccessBO", (trackingBO, riskAccessBO) -> this.fillTrackingByRiskAccessBO(trackingBO, (RiskAccessBO) riskAccessBO));
    }

    /**
     * 填充埋点对象by AccessResp
     *
     * @param trackingBO 埋点对象
     * @param accessResp 撞库结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByAccessResp(TrackingBO trackingBO, AccessResp accessResp) {
        trackingBO.setCode(ResponseEnum.getErrorResponseEnum(accessResp.getCode()));
        trackingBO.setMsg(accessResp.getMsg());
        Optional.ofNullable(accessResp.getAccessStatus()).map(AccessStatus::name).ifPresent(trackingBO::setStatus);
        return trackingBO;
    }

    /**
     * 填充埋点对象by RiskAccessBO
     *
     * @param trackingBO   埋点对象
     * @param riskAccessBO 风险撞库结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByRiskAccessBO(TrackingBO trackingBO, RiskAccessBO riskAccessBO) {
        if (riskAccessBO == null || !AccessStatus.ACCEPTED.equals(riskAccessBO.getAccessStatus())) {
            trackingBO.setCode(ResponseEnum.ACCESS_RISK_CHECK_REJECT);
            trackingBO.setMsg(ResponseEnum.ACCESS_RISK_CHECK_REJECT.getMsg());
            trackingBO.setStatus(AccessStatus.REJECT.name());
        }
        return trackingBO;
    }

    /**
     * 填充埋点对象by AccessBO
     *
     * @param trackingBO 埋点对象
     * @param accessBo   撞库对象
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByAccessBO(TrackingBO trackingBO, AccessBO accessBo) {
        trackingBO.setChannel(accessBo.getChannel());
        trackingBO.setBizSerial(accessBo.getChannelAccessSerial());
        trackingBO.setUid(accessBo.getUid());
        trackingBO.setIdNoMd5(accessBo.getIdNoMd5());
        trackingBO.setMobileMd5(accessBo.getMobileMd5());
        Optional.ofNullable(accessBo.getAccessScene()).map(AccessScene::getInputStep).ifPresent(trackingBO::setType);
        // 进件撞库,需要更新业务码
        if (AccessScene.CREDIT_APPLY.equals(accessBo.getAccessScene())) {
            trackingBO.setBizCode(TrackingBizCode.CREDIT_APPLY);
        }
        return trackingBO;
    }

    /**
     * 填充埋点对象by AccessReq
     *
     * @param trackingBO 埋点对象
     * @param accessReq  撞库请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByAccessReq(TrackingBO trackingBO, AccessReq accessReq) {
        trackingBO.setChannel(accessReq.getChannel());
        trackingBO.setBizSerial(accessReq.getChannelAccessSerial());
        trackingBO.setUid(accessReq.getUid());
        trackingBO.setIdNoMd5(accessReq.getIdNoMd5());
        trackingBO.setMobileMd5(accessReq.getMobileMd5());
        trackingBO.setType(AccessScene.ACCESS.getInputStep());
        return trackingBO;
    }

}
