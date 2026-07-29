package cn.caijiajia.channelcore.openapi.service.xykd;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.img.IdentificationOcrService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 小赢卡贷授信提交服务单元测试
 *
 * @author liuchenglong
 * @date 2025-11-25
 */
public class CreditSubmitServiceImplTest {

    @InjectMocks
    private CreditSubmitServiceImpl creditSubmitService;

    @Mock
    private ImageDataService imageDataService;

    @Mock
    private FileService fileService;

    @Mock
    private IdentificationOcrService identificationOcrService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testBeforeCreditSubmit_success() throws Exception {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        InputStream mockInputStream = new ByteArrayInputStream("test".getBytes());
        List<ImgInfoResp> mockImgInfoResps = Lists.newArrayList();

        Mockito.when(fileService.downThirdFile(Mockito.anyString()))
                .thenReturn(mockInputStream);
        Mockito.when(imageDataService.saveBatchImg(Mockito.anyString(), Mockito.anyString(),
                        Mockito.anyMap(), Mockito.anyMap()))
                .thenReturn(mockImgInfoResps);
        Mockito.doNothing().when(identificationOcrService).handleCreditIdentificationOcr(
                Mockito.anyString(), Mockito.any(CreditApplyRequest.class),
                Mockito.any(ImageInfoReq.class), Mockito.any(ImageInfoReq.class));

        // Act
        Boolean result = creditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert
        Assert.assertTrue(result);
        Assert.assertNull(applyRequest.getIdentificationInfoBO().getIdCardFront());
        Assert.assertNull(applyRequest.getIdentificationInfoBO().getIdCardBack());
        Assert.assertNull(applyRequest.getFaceInfoBO());

        Mockito.verify(fileService, Mockito.times(3))
                .downThirdFile(Mockito.anyString());
        Mockito.verify(identificationOcrService, Mockito.times(1))
                .handleCreditIdentificationOcr(Mockito.eq(SystemConstant.XYKD_ROUTENAME),
                        Mockito.any(CreditApplyRequest.class),
                        Mockito.any(ImageInfoReq.class),
                        Mockito.any(ImageInfoReq.class));
        Mockito.verify(imageDataService, Mockito.times(1))
                .saveBatchImg(Mockito.anyString(), Mockito.anyString(), Mockito.anyMap(), Mockito.anyMap());
    }

    @Test(expected = ParamCheckException.class)
    public void testBeforeCreditSubmit_missingFacePhoto() {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        JSONObject originRequest = new JSONObject();
        JSONObject content = new JSONObject();
        originRequest.put("content", content);
        applyRequest.getExtendData().put("originRequest", originRequest);

        // Act
        creditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert - exception expected
    }

    @Test(expected = ParamCheckException.class)
    public void testBeforeCreditSubmit_missingIdCardFront() throws Exception {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        JSONObject originRequest = new JSONObject();
        JSONObject content = new JSONObject();
        JSONObject faceDetectInfo = new JSONObject();
        faceDetectInfo.put("picUrl", "http://example.com/face.jpg");
        content.put("faceDetectInfo", faceDetectInfo);
        originRequest.put("content", content);
        applyRequest.getExtendData().put("originRequest", originRequest);

        InputStream mockInputStream = new ByteArrayInputStream("test".getBytes());
        Mockito.when(fileService.downThirdFile(Mockito.anyString()))
                .thenReturn(mockInputStream);

        // Act
        creditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert - exception expected
    }

    @Test(expected = ParamCheckException.class)
    public void testBeforeCreditSubmit_missingIdCardBack() throws Exception {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        JSONObject originRequest = new JSONObject();
        JSONObject content = new JSONObject();
        JSONObject faceDetectInfo = new JSONObject();
        faceDetectInfo.put("picUrl", "http://example.com/face.jpg");
        content.put("faceDetectInfo", faceDetectInfo);
        JSONObject idCardInfo = new JSONObject();
        idCardInfo.put("idFrontUrl", "http://example.com/front.jpg");
        content.put("idCardInfo", idCardInfo);
        originRequest.put("content", content);
        applyRequest.getExtendData().put("originRequest", originRequest);

        InputStream mockInputStream = new ByteArrayInputStream("test".getBytes());
        Mockito.when(fileService.downThirdFile(Mockito.anyString()))
                .thenReturn(mockInputStream);

        // Act
        creditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert - exception expected
    }

    @Test
    public void testConventPhoto_success() throws Exception {
        // Arrange
        String url = "http://example.com/image.jpg";
        InputStream mockInputStream = new ByteArrayInputStream("test".getBytes());
        Mockito.when(fileService.downThirdFile(url))
                .thenReturn(mockInputStream);

        // Act
        ImageInfoReq result = creditSubmitService.conventPhoto(url);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getImgBase64());
        Mockito.verify(fileService, Mockito.times(1)).downThirdFile(url);
    }

    @Test(expected = ServiceException.class)
    public void testConventPhoto_emptyUrl() {
        // Act
        creditSubmitService.conventPhoto("");

        // Assert - exception expected
    }

    @Test(expected = ServiceException.class)
    public void testConventPhoto_downloadFailed() throws Exception {
        // Arrange
        String url = "http://example.com/image.jpg";
        Mockito.when(fileService.downThirdFile(url))
                .thenThrow(new RuntimeException("Download failed"));

        // Act
        creditSubmitService.conventPhoto(url);

        // Assert - exception expected
    }

    @Test
    public void testGetCreditChannel() {
        // Act
        String channel = creditSubmitService.getCreditChannel();

        // Assert
        Assert.assertEquals(SystemConstant.XYKD_ROUTENAME, channel);
    }

    @Test(expected = TerminationException.class)
    public void testBeforeCreditSubmit_ocrFailed() throws Exception {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        InputStream mockInputStream = new ByteArrayInputStream("test".getBytes());

        Mockito.when(fileService.downThirdFile(Mockito.anyString()))
                .thenReturn(mockInputStream);
        Mockito.doThrow(new TerminationException("身份证OCR识别失败"))
                .when(identificationOcrService)
                .handleCreditIdentificationOcr(
                        Mockito.anyString(),
                        Mockito.any(CreditApplyRequest.class),
                        Mockito.any(ImageInfoReq.class),
                        Mockito.any(ImageInfoReq.class));

        // Act - 应该抛出OCR异常
        creditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert - exception expected
    }

    @Test
    public void testIsLoadImgBase64() {
        // Act
        boolean result = creditSubmitService.isLoadImgBase64();

        // Assert
        Assert.assertTrue(result);
    }

    @Test
    public void testIdCardBackDownload() throws Exception {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        InputStream mockInputStream = new ByteArrayInputStream("test".getBytes());
        Mockito.when(fileService.downThirdFile(Mockito.anyString()))
                .thenReturn(mockInputStream);

        // Act
        ImageInfoReq result = creditSubmitService.idCardBackDownload(applyRequest);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getImgBase64());
    }

    @Test
    public void testIdCardFrontDownload() throws Exception {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        InputStream mockInputStream = new ByteArrayInputStream("test".getBytes());
        Mockito.when(fileService.downThirdFile(Mockito.anyString()))
                .thenReturn(mockInputStream);

        // Act
        ImageInfoReq result = creditSubmitService.idCardFrontDownload(applyRequest);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getImgBase64());
    }

    @Test
    public void testFacePhotoDownload() throws Exception {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        InputStream mockInputStream = new ByteArrayInputStream("test".getBytes());
        Mockito.when(fileService.downThirdFile(Mockito.anyString()))
                .thenReturn(mockInputStream);

        // Act
        ImageInfoReq result = creditSubmitService.facePhotoDownload(applyRequest);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getImgBase64());
    }

    private CreditApplyRequest buildCreditApplyRequest() {
        CreditApplyRequest request = new CreditApplyRequest();
        request.setApplyNo("testApplyNo");
        request.setUid("testUid");
        request.setChannel("testChannel");

        IdentificationInfoReq identificationInfoReq = new IdentificationInfoReq();
        identificationInfoReq.setIdentificationNo("110101199001011234");
        identificationInfoReq.setIdCardFront(ImageInfoReq.builder()
                .imgBase64("frontImageBase64")
                .build());
        identificationInfoReq.setIdCardBack(ImageInfoReq.builder()
                .imgBase64("backImageBase64")
                .build());
        request.setIdentificationInfoBO(identificationInfoReq);

        cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq faceInfoBO =
                new cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq();
        request.setFaceInfoBO(faceInfoBO);

        Map<String, Object> extendData = Maps.newHashMap();
        JSONObject originRequest = buildOriginRequest();
        extendData.put("originRequest", originRequest);
        request.setExtendData(extendData);

        return request;
    }

    private JSONObject buildOriginRequest() {
        JSONObject originRequest = new JSONObject();
        JSONObject content = new JSONObject();

        JSONObject faceDetectInfo = new JSONObject();
        faceDetectInfo.put("picUrl", "http://example.com/face.jpg");
        content.put("faceDetectInfo", faceDetectInfo);

        JSONObject idCardInfo = new JSONObject();
        idCardInfo.put("idFrontUrl", "http://example.com/front.jpg");
        idCardInfo.put("idBackUrl", "http://example.com/back.jpg");
        content.put("idCardInfo", idCardInfo);

        originRequest.put("content", content);
        return originRequest;
    }
}