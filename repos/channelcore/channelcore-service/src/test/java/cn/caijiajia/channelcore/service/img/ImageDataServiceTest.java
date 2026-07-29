package cn.caijiajia.channelcore.service.img;

import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 15:18
 */
public class ImageDataServiceTest {

    @InjectMocks
    private ImageDataService imageDataService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void saveBatchImg() {
        // Arrange
        String uid = "testUid";
        String channel = "testChannel";
        Map<String, String> faceImages = new HashMap<>();
        Map<String, String> idCardImages = new HashMap<>();

        // Act
        List<ImgInfoResp> result = imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }

    @Test
    public void checkPhotoValid() {
    }

    @Test
    public void queryIdCardImageInfo() {
    }
}