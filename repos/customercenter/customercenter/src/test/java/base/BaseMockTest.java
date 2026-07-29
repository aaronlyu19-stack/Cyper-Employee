package base;

import lombok.extern.slf4j.Slf4j;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * 大部分测试案列应该继承该类
 *
 * @author 林选伟
 * @date 2024/05/15
 **/
@RunWith(MockitoJUnitRunner.Silent.class)
@ActiveProfiles("local")
@Slf4j
public abstract class BaseMockTest extends BaseMock {


}

