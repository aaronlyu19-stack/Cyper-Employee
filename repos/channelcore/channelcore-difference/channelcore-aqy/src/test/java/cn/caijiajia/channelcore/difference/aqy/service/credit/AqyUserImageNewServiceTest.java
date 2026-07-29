package cn.caijiajia.channelcore.difference.aqy.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 11:41
 */
public class AqyUserImageNewServiceTest {

    @Mock
    private CommonService commonService;
    @Mock
    private ImageDataService mockImageDataService;
    @InjectMocks
    private AqyUserImageNewService testAqyUserImageNewService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getUserImages() {
        // Arrange
        String userId = "123";
        String idCardFront = "idCardFront";
        String idCardBack = "idCardBack";
        String facePhoto = "facePhoto";
        String uid = "uid";

        Map<String, String> faceImages = Maps.newHashMap();
        faceImages.put(ImageTypeEnum.FACE01.name(), "faceImgBase64");
        faceImages.put(ImageTypeEnum.FACE02.name(), "faceImgBase64");
        faceImages.put(ImageTypeEnum.FACE03.name(), "faceImgBase64");
        faceImages.put(ImageTypeEnum.FACE04.name(), "faceImgBase64");

        Map<String, String> idCardImages = Maps.newHashMap();
        idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), "idCardFrontImgBase64");
        idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), "idCardBackImgBase64");

        // Mock dependencies
        Mockito.when(mockImageDataService.saveBatchImg(uid, SystemConstant.AQY_ROUTENAME, faceImages, idCardImages))
                .thenReturn(Lists.newArrayList());

        JSONObject idCardFrontBase64 = new JSONObject();
        idCardFrontBase64.put("base64Data","11111");
        // Mock dependencies
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any(),
                        Mockito.any()))
                .thenReturn(idCardFrontBase64);

        // Act
        List<ImgInfoResp> result = testAqyUserImageNewService.getUserImages(userId, idCardFront, idCardBack,
                facePhoto, uid);

    }
}