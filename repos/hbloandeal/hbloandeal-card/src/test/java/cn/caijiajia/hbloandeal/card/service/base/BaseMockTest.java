package cn.caijiajia.hbloandeal.card.service.base;

import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.ActiveProfiles;

/**
 * 大部分测试应该基于该类
 *
 * @author 黄昊
 * @date 2025/12/25
 **/

@ActiveProfiles("local")
@Slf4j
public abstract class BaseMockTest extends BaseMock {

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

}
