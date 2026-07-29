package cn.caijiajia.channelcore.test.web.filter;

import cn.caijiajia.channelcore.difference.defaults.web.filter.DefaultCryptServiceUtilsImpl;
import cn.caijiajia.channelcore.entity.InDTO;
import cn.caijiajia.channelcore.entity.OutDTO;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

@PowerMockIgnore("javax.crypto.*")
@Ignore
public class DefaultCryptServiceUtilsImplTest extends PowerMockBaseTest {


    @InjectMocks
    private DefaultCryptServiceUtilsImpl defaultCryptServiceUtils;
    @Mock
    private Map<String, String> systemGroup;
    @Mock
    private SpringValidatorAdapter validator;

    @Test
    public void encrypt() throws Exception {
        when(systemGroup, "get", any()).thenReturn("MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCVsFqwRJHvuYhkWRWx+fu4n4W1mSMnooFquzTfZkGLbZ9SGVrvArg4Mx1mNzGbH/sYagOD5IXIv1o4b3FNe5yP3e/HL0zR8MfCb6gaKvBfARk99B1Zghs8B0nDqjoiMpSuMF2xa+QrMoPnCE9lMhMX5Ru4dNjEFgFqiw7FUh8eMwIDAQAB");
        JSONObject object = JSONObject.parseObject("{\t\"openId\":\"_FeGNTvpdXWkREjm8mSmcfaN6rE5\",\t\"bizType\":\"2\",\t\"applyId\":\"****\",\t\"amount\":\"330000\",\t\"period\":\"12\"}");
        Response outDTO = OutDTO.builder()
                .code("200").msg("success").partner("HELLO").responseNo("123").responseTime("20210212121250").bizContent(object).sign("123")
                .build();
        Request inDTO = InDTO.builder()
                .requestNo("200").partner("HELLO").requestTime("20210212121250").bizContent(object.toJSONString()).sign("83d5384f79c984d77a10416a895b800e")
                .build();
        //System.out.println(defaultCryptServiceUtils.decrypt(inDTO));
        defaultCryptServiceUtils.encrypt(outDTO);
    }

}
