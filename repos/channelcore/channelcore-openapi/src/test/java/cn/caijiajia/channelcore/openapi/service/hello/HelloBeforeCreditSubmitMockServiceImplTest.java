package cn.caijiajia.channelcore.openapi.service.hello;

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
 * @date 2024/8/29 16:50
 */
public class HelloBeforeCreditSubmitMockServiceImplTest {

    @InjectMocks
    private HelloBeforeCreditSubmitMockServiceImpl helloBeforeCreditSubmitMockService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void beforeCreditSubmit() {
        CreditApplyRequest applyRequest = CreditApplyRequest.builder().build();
        applyRequest.setFaceInfoBO(FaceInfoReq.builder().facePhoto(
                ImageInfoReq.builder().filePath("https://hello-finance.cn-hangzhou.oss.aliyuncs.com/fat/user/id/out/0/5517542451094487189-1722492020943.jpg?Expires=1724293450&OSSAccessKeyId=LTAIsm7RWG696r8U&Signature=pxA7JTjauEulMO0yI%2BYoPTJj8hI%3D").build()
        ).build());

        applyRequest.setIdentificationInfoBO(IdentificationInfoReq.builder()
                .idCardBack(ImageInfoReq.builder().filePath("https://hello-finance.cn-hangzhou.oss.aliyuncs.com/fat/user/id/out/0/5517542451094487189-1722492020943.jpg?Expires=1724293450&OSSAccessKeyId=LTAIsm7RWG696r8U&Signature=pxA7JTjauEulMO0yI%2BYoPTJj8hI%3D").build())
                .idCardFront(ImageInfoReq.builder().filePath("https://hello-finance.cn-hangzhou.oss.aliyuncs.com/fat/user/id/out/0/5517542451094487189-1722492020943.jpg?Expires=1724293450&OSSAccessKeyId=LTAIsm7RWG696r8U&Signature=pxA7JTjauEulMO0yI%2BYoPTJj8hI%3D").build())
                .build());
        helloBeforeCreditSubmitMockService.beforeCreditSubmit(applyRequest);
    }
}