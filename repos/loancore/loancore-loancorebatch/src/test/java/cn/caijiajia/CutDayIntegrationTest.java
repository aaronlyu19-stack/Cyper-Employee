package cn.caijiajia;

import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.loancorebatch.CutDayService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;

public class CutDayIntegrationTest extends SpringBatchBaseTest {
    @Autowired
    private CutDayService cutDayService;

    @Test
    @Ignore
    public void runTest(){
        String uid = SimpleUUIDUtils.generator();
        cutDayService.run(0, "2", "DailyCuttingJob", Collections.singletonMap("UID", uid));
        cutDayService.run( 1, "2", "DailyCuttingJob", Collections.singletonMap("UID", uid));
    }
}
