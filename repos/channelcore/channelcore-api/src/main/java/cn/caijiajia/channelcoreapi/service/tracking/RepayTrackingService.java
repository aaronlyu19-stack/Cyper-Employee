package cn.caijiajia.channelcoreapi.service.tracking;

import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayTrialResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.repay.*;
import cn.caijiajia.channelcoreapi.domain.tracking.TrackingBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 还款埋点服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/26
 */
@Slf4j
@Service("apiRepayTrackingService")
public class RepayTrackingService implements InitializingBean {

    @Autowired
    private TrackingService trackingService;

    @Override
    public void afterPropertiesSet() throws Exception {
        trackingService.FUNCTION_MAP.put("fillTrackingByRepayTrialResp", (trackingBO, repayTrialResp) -> this.fillTrackingByRepayTrialResp(trackingBO, (RepayTrialResp) repayTrialResp));
        trackingService.FUNCTION_MAP.put("fillTrackingByRepayTrialApplyBO", (trackingBO, repayTrialApplyBO) -> this.fillTrackingByRepayTrialApplyBO(trackingBO, (RepayTrialApplyBO) repayTrialApplyBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByRepayCheckResultBO", (trackingBO, repayCheckResultBO) -> this.fillTrackingByRepayCheckResultBO(trackingBO, (RepayCheckResultBO) repayCheckResultBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByRepayTrialOrderBO", (trackingBO, repayTrialOrderBO) -> this.fillTrackingByRepayTrialOrderBO(trackingBO, (RepayTrialOrderBO) repayTrialOrderBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByRepaySubmitBO", (trackingBO, repaySubmitBO) -> this.fillTrackingByRepaySubmitBO(trackingBO, (RepaySubmitBO) repaySubmitBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByRepaySubmitResp", (trackingBO, repaySubmitResp) -> this.fillTrackingByRepaySubmitResp(trackingBO, (RepaySubmitResp) repaySubmitResp));
        trackingService.FUNCTION_MAP.put("fillTrackingByRepayRecordBO", (trackingBO, repayRecordBO) -> this.fillTrackingByRepayRecordBO(trackingBO, (RepayRecordBO) repayRecordBO));
    }

    /**
     * 填充埋点对象by RepayRecordBO
     *
     * @param trackingBO    埋点对象
     * @param repayRecordBO 还款请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByRepayRecordBO(TrackingBO trackingBO, RepayRecordBO repayRecordBO) {
        trackingBO.setChannel(repayRecordBO.getChannel());
        trackingBO.setBizSerial(repayRecordBO.getRepaySerial());
        trackingBO.setUid(repayRecordBO.getUid());
        trackingBO.setCode(repayRecordBO.getCode());
        trackingBO.setMsg(repayRecordBO.getMessage());
        Optional.ofNullable(repayRecordBO.getRepayStatus()).map(RepayStatusEnum::name).ifPresent(trackingBO::setStatus);
        return trackingBO;
    }

    /**
     * 填充埋点对象by RepaySubmitRespRepaySubmitResp
     *
     * @param trackingBO      埋点对象
     * @param repaySubmitResp 还款响应
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByRepaySubmitResp(TrackingBO trackingBO, RepaySubmitResp repaySubmitResp) {
        trackingBO.setCode(ResponseEnum.getErrorResponseEnum(repaySubmitResp.getCode()));
        trackingBO.setMsg(repaySubmitResp.getMsg());
        trackingBO.setStatus(repaySubmitResp.getRepayStatus());
        return trackingBO;
    }

    /**
     * 填充埋点对象by RepaySubmitBO
     *
     * @param trackingBO    埋点对象
     * @param repaySubmitBO 还款请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByRepaySubmitBO(TrackingBO trackingBO, RepaySubmitBO repaySubmitBO) {
        trackingBO.setChannel(repaySubmitBO.getChannel());
        trackingBO.setBizSerial(repaySubmitBO.getRepaySerial());
        trackingBO.setUid(repaySubmitBO.getUid());
        trackingBO.setCode(repaySubmitBO.getCode());
        trackingBO.setMsg(repaySubmitBO.getMsg());
        Optional.ofNullable(repaySubmitBO.getRepayStatus()).map(RepayStatusEnum::name).ifPresent(trackingBO::setStatus);
        return trackingBO;
    }

    /**
     * 填充埋点对象by RepayTrialOrderBO
     *
     * @param trackingBO        埋点对象
     * @param repayTrialOrderBO 还款试算结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByRepayTrialOrderBO(TrackingBO trackingBO, RepayTrialOrderBO repayTrialOrderBO) {
        trackingBO.setCode(repayTrialOrderBO.getCode());
        trackingBO.setMsg(repayTrialOrderBO.getMsg());
        return trackingBO;
    }


    /**
     * 填充埋点对象by RepayTrialApplyBO
     *
     * @param trackingBO        埋点对象
     * @param repayTrialApplyBO 还款试算请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByRepayTrialApplyBO(TrackingBO trackingBO, RepayTrialApplyBO repayTrialApplyBO) {
        trackingBO.setChannel(repayTrialApplyBO.getChannel());
        trackingBO.setBizSerial(repayTrialApplyBO.getChannelRepayTrialSerial());
        trackingBO.setUid(repayTrialApplyBO.getUid());
        return trackingBO;
    }

    /**
     * 填充埋点对象by RepayCheckResultBO
     *
     * @param trackingBO         埋点对象
     * @param repayCheckResultBO 还款校验结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByRepayCheckResultBO(TrackingBO trackingBO, RepayCheckResultBO repayCheckResultBO) {
        trackingBO.setCode(repayCheckResultBO.getCode());
        trackingBO.setMsg(repayCheckResultBO.getMsg());
        return trackingBO;
    }

    /**
     * 填充埋点对象by RepayTrialResp
     *
     * @param trackingBO     埋点对象
     * @param repayTrialResp 还款试算结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByRepayTrialResp(TrackingBO trackingBO, RepayTrialResp repayTrialResp) {
        trackingBO.setCode(ResponseEnum.getErrorResponseEnum(repayTrialResp.getCode()));
        trackingBO.setMsg(repayTrialResp.getMsg());
        trackingBO.setUid(repayTrialResp.getUid());
        return trackingBO;
    }


}
