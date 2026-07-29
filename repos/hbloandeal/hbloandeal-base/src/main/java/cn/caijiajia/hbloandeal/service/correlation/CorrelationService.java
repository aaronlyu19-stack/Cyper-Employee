package cn.caijiajia.hbloandeal.service.correlation;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.lend.req.FaceIdentifyReq;
import cn.caijiajia.hbloandeal.msg.FaceCorrelationDataMsg;
import cn.caijiajia.hbloandeal.msg.HbloandealCollectionDataMsg;
import cn.caijiajia.hbloandeal.msg.TradeCorrelationDataMsg;
import cn.caijiajia.tradecommon.tradecollection.service.CollectionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.correlation
 * @date:2020/10/15
 **/
@Slf4j
@Service
public class CorrelationService {

    @Autowired
    private CollectionService collectionService;

    private FaceCorrelationDataMsg buildFaceCorrelationDataMsg(FaceIdentifyReq faceIdentifyReq, String bucketName, List<String> photoDir, String path) {
        if (StringUtils.isEmpty(faceIdentifyReq.getEvent()) || StringUtils.isEmpty(faceIdentifyReq.getCorrelationId())) {
            return null;
        }
        FaceCorrelationDataMsg faceCorrelationDataMsg = FaceCorrelationDataMsg.builder().build();
        faceCorrelationDataMsg.setUid(faceIdentifyReq.getUid());
        faceCorrelationDataMsg.setCjjId(ParameterThreadLocal.getCjjId());
        faceCorrelationDataMsg.setCorrelationId(faceIdentifyReq.getCorrelationId());
        faceCorrelationDataMsg.setEvent(faceIdentifyReq.getEvent());
        faceCorrelationDataMsg.setCreatedAt(new Date());
        faceCorrelationDataMsg.setBehaviorId(faceIdentifyReq.getLoanLifeToken());
        faceCorrelationDataMsg.setTraceId(faceCorrelationDataMsg.getTraceId());
        if (CollectionUtils.isNotEmpty(photoDir)) {
            if (photoDir.size() == 1) {
                faceCorrelationDataMsg.setLivenessFirstImageBucketName(bucketName);
                faceCorrelationDataMsg.setLivenessFirstImageFileName(photoDir.get(0));
                faceCorrelationDataMsg.setLivenessFirstImageFilePath(path);
            } else {
                faceCorrelationDataMsg.setLivenessFirstImageBucketName(bucketName);
                faceCorrelationDataMsg.setLivenessFirstImageFilePath(path);
                faceCorrelationDataMsg.setLivenessFirstImageFileName(photoDir.get(0));
                faceCorrelationDataMsg.setLivenessSecondImageBucketName(bucketName);
                faceCorrelationDataMsg.setLivenessSecondImageFilePath(path);
                faceCorrelationDataMsg.setLivenessSecondImageFileName(photoDir.get(1));
                faceCorrelationDataMsg.setLivenessThirdImageBucketName(bucketName);
                faceCorrelationDataMsg.setLivenessThirdImageFilePath(path);
                faceCorrelationDataMsg.setLivenessThirdImageFileName(photoDir.get(2));
                faceCorrelationDataMsg.setLivenessFourthImageBucketName(bucketName);
                faceCorrelationDataMsg.setLivenessFourthImageFilePath(path);
                faceCorrelationDataMsg.setLivenessFourthImageFileName(photoDir.get(3));
            }
        }
        return faceCorrelationDataMsg;
    }

    private TradeCorrelationDataMsg buildTradeCorrelationDataMsg(String uid, String event, String correlationId, String behaviorId, String traceId, String orderNo, String billCycle, String bizSerial, String repaymentOrderNo) {
        if (StringUtils.isEmpty(event) || StringUtils.isEmpty(correlationId)) {
            return null;
        }
        TradeCorrelationDataMsg tradeCorrelationDataMsg = TradeCorrelationDataMsg.builder().build();
        tradeCorrelationDataMsg.setUid(uid);
        tradeCorrelationDataMsg.setCjjId(ParameterThreadLocal.getCjjId());
        tradeCorrelationDataMsg.setCorrelationId(correlationId);
        tradeCorrelationDataMsg.setEvent(event);
        tradeCorrelationDataMsg.setCreatedAt(new Date());
        tradeCorrelationDataMsg.setBehaviorId(behaviorId);
        tradeCorrelationDataMsg.setTraceId(traceId);
        if (StringUtils.isNotEmpty(orderNo)) {
            tradeCorrelationDataMsg.setOrderNo(orderNo);
        }

        if (StringUtils.isNotEmpty(repaymentOrderNo)) {
            tradeCorrelationDataMsg.setRepaymentOrderNo(repaymentOrderNo);
        }

        if (StringUtils.isNotEmpty(billCycle)) {
            tradeCorrelationDataMsg.setBillCycle(billCycle);
        }

        if (StringUtils.isNotEmpty(bizSerial)) {
            tradeCorrelationDataMsg.setBizSerial(bizSerial);
        }

        return tradeCorrelationDataMsg;
    }

    /**
     * 发送人脸数据
     *
     * @param faceIdentifyReq
     * @param bucketName
     * @param correlationFaceDataList
     * @param path
     */
    public void sendFaceCorrelationData(FaceIdentifyReq faceIdentifyReq, String bucketName, List<String> correlationFaceDataList, String path) {
        try {
            FaceCorrelationDataMsg faceCorrelationDataMsg = buildFaceCorrelationDataMsg(faceIdentifyReq, bucketName, correlationFaceDataList, path);
            if (faceCorrelationDataMsg != null) {
                collectionService.sendMsg(faceCorrelationDataMsg);
            }
        } catch (Exception e) {
            log.warn("发送人脸采集数据失败, uid:{}", faceIdentifyReq.getUid());
        }
    }

    /**
     * 发送交易数据
     *
     * @param uid
     * @param hbloandealCollectionDataMsg
     * @param orderNo
     * @param billCycle
     * @param bizSerial
     */
    public void sendTradeCorrelationData(String uid, HbloandealCollectionDataMsg hbloandealCollectionDataMsg, String orderNo, String billCycle, String bizSerial, String repaymentOrderNo) {
        try {
            TradeCorrelationDataMsg tradeCorrelationDataMsg = buildTradeCorrelationDataMsg(uid, hbloandealCollectionDataMsg.getEvent(), hbloandealCollectionDataMsg.getCorrelationId(), hbloandealCollectionDataMsg.getBehaviorId(), hbloandealCollectionDataMsg.getTraceId(), orderNo, billCycle, bizSerial, repaymentOrderNo);
            if (tradeCorrelationDataMsg != null) {
                collectionService.sendMsg(tradeCorrelationDataMsg);
            }
        } catch (Exception e) {
            log.warn("发送交易采集数据失败, uid:{}", uid);
        }
    }

}
