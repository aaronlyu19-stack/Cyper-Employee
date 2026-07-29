package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.entity.notify.credit.YqgCreditImgRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.exception.TerminationException;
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

import java.util.List;
import java.util.Map;

/**
 * YQG授信提交服务单元测试
 *
 * @author liuchenglong
 * @date 2025-11-25
 */
public class YqgCreditSubmitServiceImplTest {

    @InjectMocks
    private YqgCreditSubmitServiceImpl yqgCreditSubmitService;

    @Mock
    private YqgResourceService resourceService;

    @Mock
    private ImageDataService imageDataService;

    @Mock
    private IdentificationOcrService identificationOcrService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testBeforeCreditSubmit_success() {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        ImageInfoReq mockImageInfoReq = buildImageInfoReq("mockBase64");
        List<ImgInfoResp> mockImgInfoResps = Lists.newArrayList();

        Mockito.when(resourceService.conventPhoto(Mockito.any(YqgCreditImgRequest.class)))
                .thenReturn(mockImageInfoReq);
        Mockito.when(imageDataService.saveBatchImg(Mockito.anyString(), Mockito.anyString(),
                        Mockito.anyMap(), Mockito.anyMap()))
                .thenReturn(mockImgInfoResps);
        Mockito.doNothing().when(identificationOcrService).handleCreditIdentificationOcr(
                Mockito.anyString(), Mockito.any(CreditApplyRequest.class),
                Mockito.any(ImageInfoReq.class), Mockito.any(ImageInfoReq.class));

        // Act
        Boolean result = yqgCreditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert
        Assert.assertTrue(result);
        Assert.assertNull(applyRequest.getIdentificationInfoBO().getIdCardFront());
        Assert.assertNull(applyRequest.getIdentificationInfoBO().getIdCardBack());
        Assert.assertNull(applyRequest.getFaceInfoBO());

        Mockito.verify(resourceService, Mockito.times(3))
                .conventPhoto(Mockito.any(YqgCreditImgRequest.class));
        Mockito.verify(identificationOcrService, Mockito.times(1))
                .handleCreditIdentificationOcr(Mockito.eq(SystemConstant.YQG_ROUTENAME),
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
        JSONObject data = new JSONObject();
        originRequest.put("data", data);
        applyRequest.getExtendData().put("originRequest", originRequest);

        // Act
        yqgCreditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert - exception expected
    }

    @Test(expected = ParamCheckException.class)
    public void testBeforeCreditSubmit_missingIdCardFront() {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        JSONObject originRequest = new JSONObject();
        JSONObject data = new JSONObject();
        JSONObject livingInfo = new JSONObject();
        livingInfo.put("image_best", "facePhoto");
        data.put("living_info", livingInfo);
        originRequest.put("data", data);
        applyRequest.getExtendData().put("originRequest", originRequest);

        ImageInfoReq mockImageInfoReq = buildImageInfoReq("mockBase64");
        Mockito.when(resourceService.conventPhoto(Mockito.any(YqgCreditImgRequest.class)))
                .thenReturn(mockImageInfoReq);

        // Act
        yqgCreditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert - exception expected
    }

    @Test(expected = ParamCheckException.class)
    public void testBeforeCreditSubmit_missingIdCardBack() {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        JSONObject originRequest = new JSONObject();
        JSONObject data = new JSONObject();
        JSONObject livingInfo = new JSONObject();
        livingInfo.put("image_best", "facePhoto");
        data.put("living_info", livingInfo);
        JSONObject idInfo = new JSONObject();
        idInfo.put("front_image", "frontImage");
        data.put("id_info", idInfo);
        originRequest.put("data", data);
        applyRequest.getExtendData().put("originRequest", originRequest);

        ImageInfoReq mockImageInfoReq = buildImageInfoReq("mockBase64");
        Mockito.when(resourceService.conventPhoto(Mockito.any(YqgCreditImgRequest.class)))
                .thenReturn(mockImageInfoReq);

        // Act
        yqgCreditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert - exception expected
    }

    @Test
    public void testGetCreditChannel() {
        // Act
        String channel = yqgCreditSubmitService.getCreditChannel();

        // Assert
        Assert.assertEquals(SystemConstant.YQG_ROUTENAME, channel);
    }

    @Test(expected = TerminationException.class)
    public void testBeforeCreditSubmit_ocrFailed() {
        // Arrange
        CreditApplyRequest applyRequest = buildCreditApplyRequest();
        ImageInfoReq mockImageInfoReq = buildImageInfoReq("mockBase64");

        Mockito.when(resourceService.conventPhoto(Mockito.any(YqgCreditImgRequest.class)))
                .thenReturn(mockImageInfoReq);
        Mockito.doThrow(new TerminationException("身份证OCR识别失败"))
                .when(identificationOcrService)
                .handleCreditIdentificationOcr(
                        Mockito.anyString(),
                        Mockito.any(CreditApplyRequest.class),
                        Mockito.any(ImageInfoReq.class),
                        Mockito.any(ImageInfoReq.class));

        // Act - 应该抛出OCR异常
        yqgCreditSubmitService.beforeCreditSubmit(applyRequest);

        // Assert - exception expected
    }

    private CreditApplyRequest buildCreditApplyRequest() {
        CreditApplyRequest request = new CreditApplyRequest();
        request.setApplyNo("testApplyNo");
        request.setUid("testUid");
        request.setChannel("testChannel");

        IdentificationInfoReq identificationInfoReq = new IdentificationInfoReq();
        identificationInfoReq.setIdentificationNo("110101199001011234");
        identificationInfoReq.setIdCardFront(buildImageInfoReq("frontImageBase64"));
        identificationInfoReq.setIdCardBack(buildImageInfoReq("backImageBase64"));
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
        JSONObject data = new JSONObject();

        JSONObject livingInfo = new JSONObject();
        livingInfo.put("image_best", "facePhotoToken");
        data.put("living_info", livingInfo);

        JSONObject idInfo = new JSONObject();
        idInfo.put("front_image", "frontImageToken");
        idInfo.put("back_image", "backImageToken");
        data.put("id_info", idInfo);

        originRequest.put("data", data);
        return originRequest;
    }

    private ImageInfoReq buildImageInfoReq(String imgBase64) {
        ImageInfoReq imageInfoReq = new ImageInfoReq();
        imageInfoReq.setImgBase64(imgBase64);
        return imageInfoReq;
    }
}