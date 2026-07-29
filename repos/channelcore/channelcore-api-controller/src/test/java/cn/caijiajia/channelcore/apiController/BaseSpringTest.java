package cn.caijiajia.channelcore.apiController;

import com.google.gson.Gson;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import org.junit.Ignore;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.nio.charset.StandardCharsets;

/**
 * @author wuxiaoxing
 * @date 2019-07-25 18:44
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
@Ignore
public class BaseSpringTest extends BaseTestMock{


    @SneakyThrows
    protected <T> T parseObject(Resource resource, Class<T> tClass) {
        String data = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        return new Gson().fromJson(data, tClass);
    }
}
