package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 18:18
 */
public class TckjCreditSubmitMockServiceImplTest {

    @InjectMocks
    private TckjCreditSubmitMockServiceImpl tckjCreditSubmitMockService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void beforeCreditSubmit() {
        CreditApplyRequest applyRequest = new CreditApplyRequest();
        IdentificationInfoReq identificationInfoBO = new IdentificationInfoReq();
        applyRequest.setIdentificationInfoBO(identificationInfoBO);

        ImageInfoReq idCardFront = new ImageInfoReq();
        idCardFront.setFilePath("channelcore/DDJR/idCard/photo/");
        idCardFront.setBucketName("lattebank-applycenter-sit");
        idCardFront.setFileName("1c1c32d7-d49a-402a-9cc7-b8ff06f0848b");
        identificationInfoBO.setIdCardFront(idCardFront);

        ImageInfoReq idCardBack = new ImageInfoReq();
        idCardBack.setFilePath("channelcore/DDJR/idCard/photo/");
        idCardBack.setBucketName("lattebank-applycenter-sit");
        idCardBack.setFileName("4bf483a1-d155-475e-9798-f48843bc0ccb");
        identificationInfoBO.setIdCardBack(idCardBack);

        ImageInfoReq facePhoto = new ImageInfoReq();
        facePhoto.setFilePath("channelcore/DDJR/face/photo/");
        facePhoto.setBucketName("lattebank-applycenter-sit");
        facePhoto.setFileName("f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1");
        FaceInfoReq faceInfoBO = new FaceInfoReq();
        faceInfoBO.setFacePhoto(facePhoto);
        applyRequest.setFaceInfoBO(faceInfoBO);

        Boolean result = tckjCreditSubmitMockService.beforeCreditSubmit(applyRequest);

    }
}