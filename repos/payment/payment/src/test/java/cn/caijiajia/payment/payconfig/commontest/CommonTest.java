package cn.caijiajia.payment.payconfig.commontest;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-07-09
 */
@Slf4j
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class CommonTest {

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Test
    public void test() {
        List<BizCodeConfig> bizCodeConfigList = bizCodeRepository.queryBizCodeConfigListEnabledByBizCode("FOCUS_LOAN");
        System.out.println();
    }
}
