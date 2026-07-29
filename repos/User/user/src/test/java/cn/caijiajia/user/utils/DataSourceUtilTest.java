package cn.caijiajia.user.utils;

import cn.caijiajia.user.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(MockitoJUnitRunner.class)
public class DataSourceUtilTest extends BaseTest {
    @Test
    public void setDataSourceByAppName() throws Exception {
        try {
            DataSourceUtil.setDataSourceByAppName("", true);
            DataSourceUtil.setDataSourceByAppName("jxd", true);
            DataSourceUtil.setDataSourceByAppName("hb", true);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @Test
    public void setDataSourceByUserId() throws Exception {
        try {
            DataSourceUtil.setDataSourceByUserId("");
            DataSourceUtil.setDataSourceByUserId("jxd111");
            DataSourceUtil.setDataSourceByUserId("1111");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @Test
    public void setDataSourceByEnterprise() throws Exception {
        try {
            DataSourceUtil.setDataSourceByEnterprise("");
            DataSourceUtil.setDataSourceByEnterprise("zhihe");
            DataSourceUtil.setDataSourceByEnterprise("shuhe");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }
    @Test
    public void isJxd() throws Exception {
        try {
            DataSourceUtil.isJxd();
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

}
