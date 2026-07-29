package cn.caijiajia.channelcore.service.util;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 17:03
 */
public class GrayUtilTest {

    @Test
    public void gray() {
        List<String> uidPrefixs = new ArrayList<>();
        String uid = "";

        boolean result = GrayUtil.gray(uidPrefixs, uid);

        Assert.assertTrue(result);
    }

    @Test
    public void grayV2() {
        List<String> uidPrefixs = new ArrayList<>();
        String uid = "test";
        boolean result = GrayUtil.grayV2(uidPrefixs, uid);
        Assert.assertTrue(result);
    }


}