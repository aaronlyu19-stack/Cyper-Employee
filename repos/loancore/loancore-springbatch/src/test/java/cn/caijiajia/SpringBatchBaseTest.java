package cn.caijiajia;


import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.ext.JobExecutionService;
import cn.caijiajia.loancore.springbatch.ext.SpringBatchContext;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;

@SpringBootTest(classes = {ApplicationTest.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@RunWith(SpringRunner.class)
public class SpringBatchBaseTest {
    @Autowired
    protected SpringBatchBeanUtil springBatchBeanUtil;
    @Autowired
    private JobExecutionService jobStepExecutionService;

    @Test
    public void test() {
        System.out.println("test");
    }

    protected SpringBatchContext loadData(String jobName, Map<String, String> param) {
        return jobStepExecutionService.loadSpringBatchContext(jobName, param);
    }

}
