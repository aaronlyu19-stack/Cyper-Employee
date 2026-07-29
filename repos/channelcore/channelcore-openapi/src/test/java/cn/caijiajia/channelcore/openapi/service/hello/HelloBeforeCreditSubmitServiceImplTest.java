package cn.caijiajia.channelcore.openapi.service.hello;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.FileInputStream;

/**
 * @author wuxiaoxing
 * @date 2024/8/29 10:44
 */
public class HelloBeforeCreditSubmitServiceImplTest {

    @InjectMocks
    private HelloBeforeCreditSubmitServiceImpl helloBeforeCreditSubmitService;

    @Mock
    private FileService fileService;

    @Mock
    private ImageDataService imageDataService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(fileService.downThirdFile(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ClassPathResource resource = new ClassPathResource("src/test/resources/hello/mb.jpg");
                    File file = new File(resource.getPath());
                    return new FileInputStream(file);
                });

        Mockito.when(imageDataService.saveBatchImg(Mockito.anyString(),Mockito.anyString(),Mockito.any(),Mockito.any()))
                .thenAnswer(e -> Lists.newArrayList());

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

        helloBeforeCreditSubmitService.beforeCreditSubmit(applyRequest);
    }
}