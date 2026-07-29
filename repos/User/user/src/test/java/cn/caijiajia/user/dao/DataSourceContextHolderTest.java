package cn.caijiajia.user.dao;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(MockitoJUnitRunner.class)
public class DataSourceContextHolderTest extends BaseTest {
    @Test
    public void getTypeTest(){
        try {
            DynamicDataSource.DataSourceContextHolder.setLanshanType();
            DynamicDataSource.DataSourceContextHolder.setHuanbeiType();
            DynamicDataSource.DataSourceContextHolder.getType();
            DynamicDataSource.DataSourceContextHolder.clearType();
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }
}
