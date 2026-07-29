package cn.caijiajia;


import cn.caijiajia.loancore.config.DalJdbcTemplateConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationTest.class})
public class BaseTest {
    @Autowired
    private DalJdbcTemplateConfig dalConfig;
    @Test
    public void test() {
        Map<String, JdbcTemplate> stringJdbcTemplateMap = dalConfig.jdbcTemplateMap();
        System.out.println(stringJdbcTemplateMap.size());
    }

}
