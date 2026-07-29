package cn.caijiajia.channelcore.service.img;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.imagedata.IdCardOcrCommonBO;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * 身份证OCR服务单元测试
 *
 * @author liuchenglong
 * @date 2024-11-25
 */
public class IdentificationOcrServiceTest {

    @InjectMocks
    private IdentificationOcrService identificationOcrService;

    @Mock
    private CreditCoreService creditCoreService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testHandleCreditIdentificationOcr_success() {
        // Arrange
        String channel = "testChannel";
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        ImageInfoReq idCardFrontImg = buildImageInfoReq("frontBase64");
        ImageInfoReq idCardBackImg = buildImageInfoReq("backBase64");

        final IdentificationInfo expectedIdentificationInfo = new IdentificationInfo();
        expectedIdentificationInfo.setIdentificationNo("110101199001011234");
        expectedIdentificationInfo.setIdCardFrontBase64("frontBase64");
        expectedIdentificationInfo.setIdCardBackBase64("backBase64");
        expectedIdentificationInfo.setValidDate("20301231");
        expectedIdentificationInfo.setNation("汉");
        expectedIdentificationInfo.setIssueGroup("北京市公安局");
        expectedIdentificationInfo.setIdentificationAddress("北京市朝阳区");

        Mockito.doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                IdCardOcrCommonBO bo = (IdCardOcrCommonBO) invocation.getArguments()[0];
                bo.setIdentificationInfo(expectedIdentificationInfo);
                return null;
            }
        }).when(creditCoreService).handleOcrIdentificationInfo(Mockito.anyObject());

        // Act
        identificationOcrService.handleCreditIdentificationOcr(
                channel, applyRequest, idCardFrontImg, idCardBackImg);

        // Assert
        // 验证OCR服务被调用
        Mockito.verify(creditCoreService).handleOcrIdentificationInfo(Mockito.any());

        // 验证身份证信息被补充到申请对象中
        IdentificationInfoReq identificationInfoBO = applyRequest.getIdentificationInfoBO();
        Assert.assertNotNull(identificationInfoBO);
        Assert.assertEquals("20301231", identificationInfoBO.getValidDate());
        Assert.assertEquals("汉", identificationInfoBO.getNation());
        Assert.assertEquals("北京市公安局", identificationInfoBO.getIssueGroup());
        Assert.assertEquals("北京市朝阳区", identificationInfoBO.getIdentificationAddress());
    }

    @Test(expected = TerminationException.class)
    public void testHandleCreditIdentificationOcr_exception() {
        // Arrange
        String channel = "testChannel";
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        ImageInfoReq idCardFrontImg = buildImageInfoReq("frontBase64");
        ImageInfoReq idCardBackImg = buildImageInfoReq("backBase64");

        Mockito.doThrow(new RuntimeException("OCR处理失败"))
                .when(creditCoreService).handleOcrIdentificationInfo(Mockito.any());

        // Act
        identificationOcrService.handleCreditIdentificationOcr(
                channel, applyRequest, idCardFrontImg, idCardBackImg);

        // Assert - exception expected
    }

    @Test(expected = TerminationException.class)
    public void testHandleCreditIdentificationOcr_withEmptyFrontImg() {
        // Arrange
        String channel = "testChannel";
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        ImageInfoReq idCardFrontImg = buildImageInfoReq("");
        ImageInfoReq idCardBackImg = buildImageInfoReq("backBase64");

        // Act - 应该在buildCreditIdCardOcrCommonBO中抛出异常
        identificationOcrService.handleCreditIdentificationOcr(
                channel, applyRequest, idCardFrontImg, idCardBackImg);

        // Assert - exception expected
    }

    @Test(expected = TerminationException.class)
    public void testHandleCreditIdentificationOcr_withEmptyBackImg() {
        // Arrange
        String channel = "testChannel";
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        ImageInfoReq idCardFrontImg = buildImageInfoReq("frontBase64");
        ImageInfoReq idCardBackImg = buildImageInfoReq("");

        // Act - 应该在buildCreditIdCardOcrCommonBO中抛出异常
        identificationOcrService.handleCreditIdentificationOcr(
                channel, applyRequest, idCardFrontImg, idCardBackImg);

        // Assert - exception expected
    }

    private CreditApplyRequest buildCreditApplyRequest() {
        CreditApplyRequest request = new CreditApplyRequest();
        request.setApplyNo("testApplyNo");
        request.setUid("testUid");
        request.setCuid("testCuid");

        IdentificationInfoReq identificationInfoReq = new IdentificationInfoReq();
        identificationInfoReq.setIdentificationNo("110101199001011234");
        request.setIdentificationInfoBO(identificationInfoReq);

        return request;
    }

    private ImageInfoReq buildImageInfoReq(String imgBase64) {
        ImageInfoReq imageInfoReq = new ImageInfoReq();
        imageInfoReq.setImgBase64(imgBase64);
        return imageInfoReq;
    }
}