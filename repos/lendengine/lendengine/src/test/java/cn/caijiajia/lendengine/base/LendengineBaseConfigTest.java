package cn.caijiajia.lendengine.base;

import cn.caijiajia.lendengine.base.bizflow.RunnableForBizFlow;
import cn.caijiajia.lendengine.base.bizflow.ThreadPoolTaskExecutorForBizFlow;
import cn.caijiajia.lendengine.util.IDUtils;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class LendengineBaseConfigTest {

    @Test
    public void testCreateBean() {
        ModelMapperConfig config = new ModelMapperConfig();
        config.getModelMapper();

        LeBizFlowConfiguration configuration = new LeBizFlowConfiguration();
        ThreadPoolTaskExecutorForBizFlow executor = configuration.executorForBizFlow();
        Assert.assertNotNull(executor);
        executor.execute(() -> IDUtils.genId());

        RunnableForBizFlow runnableForBizFlow = new RunnableForBizFlow(() -> IDUtils.genId());
        runnableForBizFlow.run();
    }
}
