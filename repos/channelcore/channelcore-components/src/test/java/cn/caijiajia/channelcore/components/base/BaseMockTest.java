package cn.caijiajia.channelcore.components.base;

import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * 大部分测试应该基于该类
 **/
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
@Slf4j
public abstract class BaseMockTest extends BaseMock {

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

}

