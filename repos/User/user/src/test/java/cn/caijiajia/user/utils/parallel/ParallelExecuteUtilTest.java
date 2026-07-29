package cn.caijiajia.user.utils.parallel;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(MockitoJUnitRunner.class)
public class ParallelExecuteUtilTest extends ParallelExecuteUtil<String, String>{

    @Test
    public void executeTest() throws Exception {
        try {
            execute("a");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @Override
    public String function(String param) throws Exception {
        return param;
    }
}
