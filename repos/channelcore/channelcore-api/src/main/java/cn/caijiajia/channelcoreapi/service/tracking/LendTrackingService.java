package cn.caijiajia.channelcoreapi.service.tracking;

import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendSubmitResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendCheckStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.domain.tracking.TrackingBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 借款埋点服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/26
 */
@Slf4j
@Service("apiLendTrackingService")
public class LendTrackingService implements InitializingBean {

    @Autowired
    private TrackingService trackingService;

    @Override
    public void afterPropertiesSet() throws Exception {
        trackingService.FUNCTION_MAP.put("fillTrackingByLendCheckBO", (trackingBO, lendCheckBO) -> this.fillTrackingByLendCheckBO(trackingBO, (LendCheckBO) lendCheckBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByLendCheckResultBO", (trackingBO, lendCheckResultBO) -> this.fillTrackingByLendCheckResultBO(trackingBO, (LendCheckResultBO) lendCheckResultBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByLendTrialApplyBO", (trackingBO, lendTrialApplyBO) -> this.fillTrackingByLendTrialApplyBO(trackingBO, (LendTrialApplyBO) lendTrialApplyBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByLendTrialResultBO", (trackingBO, lendTrialResultBO) -> this.fillTrackingByLendTrialResultBO(trackingBO, (LendTrialResultBO) lendTrialResultBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByLendRecord", (trackingBO, lendRecordBO) -> this.fillTrackingByLendRecord(trackingBO, (LendRecord) lendRecordBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByLendSubmitResp", (trackingBO, lendSubmitResp) -> this.fillTrackingByLendSubmitResp(trackingBO, (LendSubmitResp) lendSubmitResp));
        trackingService.FUNCTION_MAP.put("fillTrackingByLendSubmitBO", (trackingBO, lendSubmitBO) -> this.fillTrackingByLendSubmitBO(trackingBO, (LendSubmitBO) lendSubmitBO));
    }

    /**
     * 填充埋点对象by LendSubmitBO
     *
     * @param trackingBO   埋点对象
     * @param lendSubmitBO 借款提交请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByLendSubmitBO(TrackingBO trackingBO, LendSubmitBO lendSubmitBO) {
        trackingBO.setChannel(lendSubmitBO.getChannel());
        trackingBO.setBizSerial(lendSubmitBO.getLendSerial());
        trackingBO.setUid(lendSubmitBO.getUid());
        trackingBO.setCode(lendSubmitBO.getCode());
        trackingBO.setMsg(lendSubmitBO.getMsg());
        Optional.ofNullable(lendSubmitBO.getLendStatus()).map(LendStatus::name).ifPresent(trackingBO::setStatus);
        return trackingBO;
    }

    /**
     * 填充埋点对象by LendSubmitResp
     *
     * @param trackingBO     埋点对象
     * @param lendSubmitResp 借款申请结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByLendSubmitResp(TrackingBO trackingBO, LendSubmitResp lendSubmitResp) {
        trackingBO.setCode(ResponseEnum.getErrorResponseEnum(lendSubmitResp.getCode()));
        trackingBO.setMsg(lendSubmitResp.getMsg());
        trackingBO.setStatus(lendSubmitResp.getLendStatus());
        return trackingBO;
    }

    /**
     * 填充埋点对象by LendRecord
     *
     * @param trackingBO   埋点对象
     * @param lendRecordBO 借款记录
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByLendRecord(TrackingBO trackingBO, LendRecord lendRecordBO) {
        if (lendRecordBO != null) {
            trackingBO.setChannel(lendRecordBO.getChannel());
            trackingBO.setBizSerial(lendRecordBO.getLendSerial());
            trackingBO.setUid(lendRecordBO.getUid());
        }
        return trackingBO;
    }


    /**
     * 填充埋点对象by LendTrialResultBO
     *
     * @param trackingBO        埋点对象
     * @param lendTrialResultBO 借款试算响应
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByLendTrialResultBO(TrackingBO trackingBO, LendTrialResultBO lendTrialResultBO) {
        trackingBO.setCode(lendTrialResultBO.getCode());
        trackingBO.setMsg(lendTrialResultBO.getMsg());
        Optional.ofNullable(lendTrialResultBO.getLendTrialStatus()).map(LendTrialStatus::name).ifPresent(trackingBO::setStatus);
        return trackingBO;
    }

    /**
     * 填充埋点对象by LendTrialApplyBO
     *
     * @param trackingBO       埋点对象
     * @param lendTrialApplyBO 借款试算请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByLendTrialApplyBO(TrackingBO trackingBO, LendTrialApplyBO lendTrialApplyBO) {
        trackingBO.setChannel(lendTrialApplyBO.getChannel());
        trackingBO.setBizSerial(lendTrialApplyBO.getChannelLendTrialSerial());
        trackingBO.setUid(lendTrialApplyBO.getUid());
        return trackingBO;
    }

    /**
     * 填充埋点对象by LendCheckReq
     *
     * @param trackingBO  埋点对象
     * @param lendCheckBO 借款校验请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByLendCheckBO(TrackingBO trackingBO, LendCheckBO lendCheckBO) {
        trackingBO.setChannel(lendCheckBO.getChannel());
        trackingBO.setBizSerial(lendCheckBO.getChannelLendCheckSerial());
        trackingBO.setUid(lendCheckBO.getUid());
        return trackingBO;
    }

    /**
     * 填充埋点对象by LendCheckResp
     *
     * @param trackingBO        埋点对象
     * @param lendCheckResultBO 借款校验响应
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByLendCheckResultBO(TrackingBO trackingBO, LendCheckResultBO lendCheckResultBO) {
        trackingBO.setCode(lendCheckResultBO.getCode());
        trackingBO.setMsg(lendCheckResultBO.getMsg());
        if (BooleanUtils.isTrue(lendCheckResultBO.getPassCheck())) {
            trackingBO.setStatus(LendCheckStatus.P.name());
        } else {
            trackingBO.setStatus(LendCheckStatus.R.name());
        }
        return trackingBO;
    }

}
