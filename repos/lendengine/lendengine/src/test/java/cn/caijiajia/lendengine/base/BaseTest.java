package cn.caijiajia.lendengine.base;

import cn.caijiajia.lendengine.Application;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author handian
 * @Date 2022/2/24 11:28
 * @Description:
 */

//@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest
@Import(Application.class)
@ActiveProfiles("local")
public class BaseTest {

}
