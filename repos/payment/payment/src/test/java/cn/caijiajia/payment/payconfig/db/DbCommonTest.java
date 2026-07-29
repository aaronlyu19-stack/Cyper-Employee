package cn.caijiajia.payment.payconfig.db;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.service.common.cache.PayConfigCacheService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author liMingLiang
 * @date 2019-07-12
 */
@Slf4j
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class DbCommonTest {

    @Autowired
    private PayConfigCacheService payConfigCacheService;

    @Test
    public void test() {
        payConfigCacheService.clearAll();
    }
}
