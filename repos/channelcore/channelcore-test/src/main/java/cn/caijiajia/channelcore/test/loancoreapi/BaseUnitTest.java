package cn.caijiajia.channelcore.test.loancoreapi;

import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 单元测试基类
 *
 * @author wangtaotao
 * @date 2025/1/24
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
public class BaseUnitTest extends BaseTest {

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
}
