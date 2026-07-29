package cn.caijiajia.channelcore.openapi.constant.htjr;

import org.junit.Assert;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/8/6 16:30
 */
public class HtjrRelationEnumTest {

    @Test
    public void valueFrom() {
        Assert.assertEquals("兄弟",HtjrRelationEnum.valueFrom(HtjrRelationEnum.BROTHER.name()));

        Assert.assertEquals("其他",HtjrRelationEnum.valueFrom("111111"));
    }
}