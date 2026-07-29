package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 18:48
 */
public class TckjUserImageServiceTest {

    @Mock
    private TckjResourceService tckjResourceService;

    @InjectMocks
    private TckjUserImageService tckjUserImageService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getUserImages() {
        String facePhotoId = "facePhotoId";
        String idCardFrontId = "idCardFrontId";
        String idCardBackUrl = "idCardBackUrl";

        Mockito.when(tckjResourceService.conventPhoto(Mockito.anyString(),Mockito.any()))
                .thenReturn(ImageInfoReq.builder().imgBase64("1111").build());

        Map<String, ImageInfoReq> result = tckjUserImageService.getUserImages(facePhotoId, idCardFrontId, idCardBackUrl);

    }
}