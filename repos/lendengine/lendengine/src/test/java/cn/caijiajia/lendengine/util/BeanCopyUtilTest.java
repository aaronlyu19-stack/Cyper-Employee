package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.SimpleBankInfo;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class BeanCopyUtilTest {

    @Test
    public void testCopy() {
        SimpleBankInfo bankInfo = new SimpleBankInfo();
        BeanCopyUtil.copy(bankInfo, new SimpleBankInfo());
        Assert.assertEquals(bankInfo, new SimpleBankInfo());
    }
}
