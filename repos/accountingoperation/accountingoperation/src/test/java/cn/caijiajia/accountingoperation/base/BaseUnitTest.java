package cn.caijiajia.accountingoperation.base;

import cn.caijiajia.accountingoperation.Application;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author wuxiaoxing
 * @date 2019-07-25 18:44
 */
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class BaseUnitTest {

    @Autowired
    protected ModelMapper modelMapper;

    @Test
    public void test() {

    }


}
