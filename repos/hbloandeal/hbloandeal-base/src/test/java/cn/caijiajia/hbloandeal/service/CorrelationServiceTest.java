package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.lend.req.FaceIdentifyReq;
import cn.caijiajia.hbloandeal.msg.HbloandealCollectionDataMsg;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.correlation.CorrelationService;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.ArrayList;
import java.util.List;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/5/26 4:57 PM
 */
public class CorrelationServiceTest extends BaseMockTest {
    @InjectMocks
    private CorrelationService correlationService;

    @Test
    public void saveContractBehavior() {
        FaceIdentifyReq faceIdentifyReq = new FaceIdentifyReq();
        correlationService.sendFaceCorrelationData(faceIdentifyReq, "123", new ArrayList<>(), "123");
    }

    @Test
    public void saveContractBehaviorV2() {
        FaceIdentifyReq faceIdentifyReq = new FaceIdentifyReq();
        faceIdentifyReq.setEvent("1");
        faceIdentifyReq.setCorrelationId("2");
        correlationService.sendFaceCorrelationData(faceIdentifyReq, "123", new ArrayList<>(), "123");
    }

    @Test
    public void saveContractBehaviorV3() {
        FaceIdentifyReq faceIdentifyReq = new FaceIdentifyReq();
        faceIdentifyReq.setEvent("1");
        faceIdentifyReq.setCorrelationId("2");
        List<String> photoDir = new ArrayList<>();
        photoDir.add("1");
        correlationService.sendFaceCorrelationData(faceIdentifyReq, "123", photoDir, "123");
    }

    @Test
    public void saveContractBehaviorV4() {
        FaceIdentifyReq faceIdentifyReq = new FaceIdentifyReq();
        faceIdentifyReq.setEvent("1");
        faceIdentifyReq.setCorrelationId("2");
        List<String> photoDir = new ArrayList<>();
        photoDir.add("1");
        photoDir.add("2");
        photoDir.add("3");
        correlationService.sendFaceCorrelationData(faceIdentifyReq, "123", photoDir, "123");
    }

    @Test
    public void sendTradeCorrelationData(){
        HbloandealCollectionDataMsg hbloandealCollectionDataMsg = HbloandealCollectionDataMsg.builder()
                .correlationId(null)
                .event("aa")
                .traceId("123")
                .behaviorId("123").build();
        correlationService.sendTradeCorrelationData("123", hbloandealCollectionDataMsg, "123456", "你好", "qwer", "asdf");
    }

    @Test
    public void sendTradeCorrelationDataV2(){
        HbloandealCollectionDataMsg hbloandealCollectionDataMsg = HbloandealCollectionDataMsg.builder()
                .correlationId("aa")
                .event("aa")
                .traceId("123")
                .behaviorId("123").build();
        correlationService.sendTradeCorrelationData("123", hbloandealCollectionDataMsg, "123456", "你好", "qwer", "asdf");
    }
}
