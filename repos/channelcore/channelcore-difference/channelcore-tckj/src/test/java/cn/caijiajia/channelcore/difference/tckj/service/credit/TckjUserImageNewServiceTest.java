package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 18:43
 */
public class TckjUserImageNewServiceTest {

    @InjectMocks
    private TckjUserImageNewService tckjUserImageNewService;
    @Mock
    private TckjResourceNewService tckjResourceNewService;
    @Mock
    private ImageDataService imageDataService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getUserImages() {

        // 准备测试数据
        String facePhotoId = "facePhotoId";
        String idCardFrontId = "idCardFrontId";
        String idCardBackUrl = "idCardBackUrl";
        String channel = "channel";
        String uid = "uid";

        // 定义mock行为
        Mockito.when(imageDataService.saveBatchImg(Mockito.anyString(), Mockito.anyString(), Mockito.anyMap(), Mockito.anyMap()))
                .thenReturn(Lists.newArrayList());

        Mockito.when(tckjResourceNewService.conventPhoto(Mockito.anyString()))
                .thenReturn(ImageInfoReq.builder().imgBase64("1111").build());

        // 调用被测试方法
        List<ImgInfoResp> result = tckjUserImageNewService.getUserImages(facePhotoId, idCardFrontId, idCardBackUrl, channel, uid);

    }
}