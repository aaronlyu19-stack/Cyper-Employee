package cn.caijiajia.channelcore.difference.yzf.service;

import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import feign.Request;
import feign.Response;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

/**
 * @author wuxiaoxing
 * @date 2025/2/27 15:59
 */
public class YzfUserImageNewServiceTest {

    @InjectMocks
    private YzfUserImageNewService yzfUserImageNewService;

    @Mock
    private CommonService commonService;

    @Mock
    private ImageDataService imageDataService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(commonService.egressPostDownload(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ClassPathResource resource = new ClassPathResource("src/test/resources/mb.jpg");
                    File file = new File(resource.getPath());

                    JSONObject jsonObject = new JSONObject();
                    JSONObject result = new JSONObject();
                    JSONObject message = new JSONObject();
                    message.put("1",Base64Utils.inputStream2Base64(new FileInputStream(file)));
                    result.put("message",message);
                    jsonObject.put("result",result);

                    return Response.builder()
                            .body(jsonObject.toJSONString(jsonObject).getBytes(StandardCharsets.UTF_8))
                            .request(Request.create(Request.HttpMethod.POST, "", Maps.newHashMap(), new byte[1], null, null))
                            .build();
                });
    }

    @Test
    public void getUserImages() {
        yzfUserImageNewService.getUserImages("", "", "", "", "");
    }
}