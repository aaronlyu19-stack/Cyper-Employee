package cn.caijiajia.channelcore.openapi.filedhandle.hello;

import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.openapi.config.HelloAreaConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2024/8/29 10:06
 */
public class HelloCreditApplyFieldHandleServiceImplTest {

    @InjectMocks
    private HelloCreditApplyFieldHandleServiceImpl helloCreditApplyFieldHandleService;

    @Spy
    private HelloAreaConfig helloAreaConfig;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Resource resource = new ClassPathResource("hello/area.json");
        ReflectionTestUtils.setField(helloAreaConfig,"resource",resource);
        helloAreaConfig.afterPropertiesSet();
    }

    @Test
    public void areaCodeConvert() throws Exception {
        String areaCodeConvert = helloCreditApplyFieldHandleService.areaCodeConvert(CreditApplyFieldHandleVo.builder()
                .areaCode("110115")
                .build());
        Assert.assertEquals("大兴区",areaCodeConvert);

    }
}