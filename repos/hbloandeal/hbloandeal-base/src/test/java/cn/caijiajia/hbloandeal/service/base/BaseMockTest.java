package cn.caijiajia.hbloandeal.service.base;

import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.ActiveProfiles;

/**
 * 大部分测试应该基于该类
 *
 * @author 林选伟
 * @date 2021/12/31
 **/
//@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
@Slf4j
public abstract class BaseMockTest extends BaseMock {

    @Before
    public void init() {
        // 关闭旧的 mock，重新初始化，避免 Mockito matcher 状态混乱
        MockitoAnnotations.openMocks(this);
    }

}

