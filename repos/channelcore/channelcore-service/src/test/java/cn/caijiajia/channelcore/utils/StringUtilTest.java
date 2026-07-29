package cn.caijiajia.channelcore.utils;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/3/13 11:28
 */
public class StringUtilTest {

    @Test
    public void desensitizationName() {
        StringUtil.desensitizationName("张三");
        StringUtil.desensitizationName("张三三三");
    }
}