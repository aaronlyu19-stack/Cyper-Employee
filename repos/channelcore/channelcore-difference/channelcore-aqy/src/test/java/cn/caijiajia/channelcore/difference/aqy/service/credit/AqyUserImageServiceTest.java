package cn.caijiajia.channelcore.difference.aqy.service.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 12:14
 */
public class AqyUserImageServiceTest {

    @Mock
    private CommonService commonService;

    @Mock
    private FileService fileService;

    @InjectMocks
    private AqyUserImageService aqyUserImageService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void getUserImages() {
        // 设置mock行为
        String idCardFront = "idCardFront";
        String idCardBack = "idCardBack";
        String facePhoto = "facePhoto";

        JSONObject idCardFrontBase64 = new JSONObject();
        idCardFrontBase64.put("base64Data","11111");
        // Mock dependencies
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any(),
                        Mockito.any()))
                .thenReturn(idCardFrontBase64);

        ImageInfoReq imageInfoReq = new ImageInfoReq();
        Mockito.when(fileService.uploadTransferFile(Mockito.any(), Mockito.anyString(),Mockito.anyString(),Mockito.anyString()))
                .thenReturn(imageInfoReq);

        // 调用被测方法
        Map<String, ImageInfoReq> result = aqyUserImageService.getUserImages("userId", idCardFront, idCardBack, facePhoto);


    }
}