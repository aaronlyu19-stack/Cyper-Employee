package cn.caijiajia.payment.util;

import org.apache.commons.lang3.StringUtils;
import org.junit.Assume;
import org.junit.Ignore;

/**
 * from https://stackoverflow.com/a/21175569/4680436
 */
@Ignore
public final class TestEnvironment {

    private TestEnvironment() {
    }

    public static boolean hasCustomConfig(final String key) {
        final String property = System.getProperty(key);
        return StringUtils.isNotBlank(property);
    }

    /**
     * 只有在 env=local 才 run 这个测试
     */
    public static void assertLocalEnv() {
        final String property = System.getProperty("env");
        Assume.assumeTrue("local".equals(property));
    }


    public static void shouldTestThisEnv(final String key) {
        Assume.assumeTrue(hasCustomConfig(key));
    }
}
