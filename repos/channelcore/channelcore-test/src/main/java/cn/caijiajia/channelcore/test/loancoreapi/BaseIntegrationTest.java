package cn.caijiajia.channelcore.test.loancoreapi;

import cn.caijiajia.channelcoreapi.Application;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * 集成测试基类
 *
 * @author wangtaotao
 * @date 2025/1/24
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles({"local"})
public class BaseIntegrationTest extends BaseTest {

}
