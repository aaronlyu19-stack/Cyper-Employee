package cn.caijiajia.fundcore.infrustracture.mq.producer;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.fundcore.bo.common.SensorsDataMsgBo;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.bo.track.LightAssetCreditAccessTrackBO;
import cn.caijiajia.fundcore.bo.track.LightAssetEquityTrialTrackBO;
import cn.caijiajia.fundcore.constant.event.tracking.TrackingConstant;
import cn.caijiajia.fundcore.enums.AdjustLimitStatusEnum;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Random;

import static cn.caijiajia.fundcore.constant.ErrorResponse.*;
import static cn.caijiajia.fundcore.constant.event.tracking.TrackingConstant.*;

/**
 * 事件埋点发送者
 *
 * @author huanghonggui
 * @date 2024/09/18
 */
@Service
@Slf4j
public class EventTrackingProducer {

    @Autowired
    private TrackingProducer trackingProducer;
    private final Random random = new Random();

    private TrackingMessage buildCommonMessage(SensorsDataMsgBo sensorsDataMsgBo) {
        return TrackingMessage.builder()
                .eventHierarchy(TrackingHierarchy.SERVER)
                .eventVersion(TrackingConstant.EVENT_VERSION_DEFAULT)
                .status(TrackingStatus.FAIL)
                .errMsg(sensorsDataMsgBo.getMessage())
                .eventTime(System.currentTimeMillis())
                .uid(sensorsDataMsgBo.getUid())
                .custData(JSON.toJSONString(sensorsDataMsgBo))
                .duration(this.random.nextInt(20))
                .ext1(sensorsDataMsgBo.getBankName())
                .ext2(sensorsDataMsgBo.getCertNo())
                .ext3(sensorsDataMsgBo.getCreditApplyNo())
                .ext4(sensorsDataMsgBo.getTransCodeEnum())
                .build();
    }

    /**
     * 借款试算失败发送消息
     *
     * @param sensorsDataMsgBo 数据bo
     */
    public void sendLoanTrialFailedMsg(SensorsDataMsgBo sensorsDataMsgBo) {
        TrackingMessage trackingMessage = buildCommonMessage(sensorsDataMsgBo);
        trackingMessage.setBizActionCode(TrackingConstant.BIZ_ACTION_CODE_LEND_TRIAL);
        trackingMessage.setErrCode(String.valueOf(REPAY_ERROR_CODE));
        trackingMessage.setEventCode(TrackingEventCode.LOAN_SRV_API_FUNDCORE_TRIAL_FAILED);
        trackingProducer.sendAsync(trackingMessage);

    }

    /**
     * 绑卡申请失败发送消息
     *
     * @param sensorsDataMsgBo 数据bo
     */
    public void sendTryBindCardFailedMsg(SensorsDataMsgBo sensorsDataMsgBo) {
        TrackingMessage trackingMessage = buildCommonMessage(sensorsDataMsgBo);
        trackingMessage.setBizActionCode(TrackingConstant.BIZ_ACTION_CODE_BIND_CARD_CONTRACT_SIGN_APPLY);
        trackingMessage.setErrCode(String.valueOf(NOT_FUND_BIND_CARD_CODE));
        trackingMessage.setEventCode(TrackingEventCode.PAYMENT_SRV_API_FUNDCORE_BINDCARD_APPLY_FAILED);
        trackingProducer.sendAsync(trackingMessage);
    }

    /**
     * 确认绑卡失败发送消息
     *
     * @param sensorsDataMsgBo 数据bo
     */
    public void sendConfirmBindCardFailedMsg(SensorsDataMsgBo sensorsDataMsgBo) {
        TrackingMessage trackingMessage = buildCommonMessage(sensorsDataMsgBo);
        trackingMessage.setBizActionCode(TrackingConstant.BIZ_ACTION_PAYMENT_BIND_CARD_SIGN_CODE_VERIFY);
        trackingMessage.setErrCode(String.valueOf(NOT_FUND_BIND_CARD_CODE));
        trackingMessage.setEventCode(TrackingEventCode.PAYMENT_SRV_API_FUNDCORE_BINDCARD_VERIFY_FAILED);
        trackingProducer.sendAsync(trackingMessage);
    }


    /**
     * 轻资产撞库埋点上报
     *
     * @param trackBO 跟踪bo
     */
    public void lightAssetCreditAccessTrack(LightAssetCreditAccessTrackBO trackBO) {
        try {
            TrackingMessage trackingMessage = TrackingMessage.builder()
                    .eventHierarchy(TrackingHierarchy.SERVER)
                    .eventCode(EVENT_CODE)
                    .eventTime(new Date().getTime())
                    .bizActionCode(BIZ_ACTION_CODE)
                    .uid(trackBO.getUid())
                    .duration(this.random.nextInt(20))
                    .custData(trackBO.getCreditAccessResult())
                    .ext1(trackBO.getTransType())
                    .ext2(String.valueOf(trackBO.isCache()))
                    .ext3(trackBO.getBank())
                    .ext4(DateUtils.dateToString(trackBO.getRequestTime(), "yyyy-MM-dd HH:mm:ss"))
                    .build();
            trackingProducer.sendAsync(trackingMessage);
        } catch (Exception e) {
            log.warn("埋点上报异常，uid: {}", trackBO.getUid(), e);
        }
    }

    /**
     * 轻资产权益试算埋点上报
     *
     * @param trackBO trackBO
     */
    public void lightAssetEquityTrialTrack(LightAssetEquityTrialTrackBO trackBO) {
        try {
            TrackingMessage trackingMessage = TrackingMessage.builder()
                    .eventHierarchy(TrackingHierarchy.SERVER)
                    .eventCode(LIGHT_ACCESS_EQUITY_TRIAL_EVENT_CODE)
                    .eventTime(new Date().getTime())
                    .bizActionCode(LIGHT_ACCESS_EQUITY_TRIAL_BIZ_ACTION_CODE)
                    .uid(trackBO.getUid())
                    .duration(this.random.nextInt(20))
                    .custData(JSON.toJSONString(trackBO))
                    .ext1(trackBO.getReqSerial())
                    .ext2(trackBO.getBank())
                    .ext3(trackBO.getHasEquity())
                    .ext4(trackBO.getEquityAmount())
                    .ext5(trackBO.getEquityIntroductionUrl())
                    .ext6(trackBO.getEquityContractUrl())
                    .ext7(trackBO.getEquityContractName())
                    .ext8(trackBO.getHasEquityPlan())
                    .build();
            trackingProducer.sendAsync(trackingMessage);
        } catch (Exception e) {
            log.warn("轻资产权益试算埋点上报异常，uid: {}", trackBO.getUid(), e);
        }
    }

    /**
     * 借款前调额记录埋点
     *
     * @param operationLog 数据bo
     */
    public void sendAdjustFailedMsg(OperationLogDto operationLog) {
        try {
            TrackingMessage trackingMessage = TrackingMessage.builder()
                    .eventHierarchy(TrackingHierarchy.SERVER)
                    .eventVersion(TrackingConstant.EVENT_VERSION_DEFAULT)
                    .status(operationLog.getDealType().equals(AdjustLimitStatusEnum.SUCCESS.getCode()) ? TrackingStatus.SUCCESS : TrackingStatus.FAIL)
                    .errMsg(operationLog.getDealType().equals(AdjustLimitStatusEnum.FAIL.getCode()) ? operationLog.getRsv3() : null)
                    .errCode(operationLog.getDealType().equals(AdjustLimitStatusEnum.FAIL.getCode()) ? String.valueOf(ADJUST_WHILE_LENDING_FAILED_CODE) : null)
                    .eventTime(System.currentTimeMillis())
                    .uid(operationLog.getUid())
                    .custData(JSON.toJSONString(operationLog))
                    .duration(this.random.nextInt(20))
                    .ext1(operationLog.getBeforeValue())
                    .ext2(operationLog.getValue())
                    .build();

            trackingMessage.setBizActionCode(ADJUST_WHILE_LENDING_RESULT_BIZ_ACTION_CODE);
            trackingMessage.setEventCode(ADJUST_WHILE_LENDING_RESULT_EVENT_CODE);
            trackingProducer.sendAsync(trackingMessage);
        } catch (Exception e) {
            log.warn("借款前申请调额埋点失败，uid = {}", operationLog.getUid());
        }

    }
}
