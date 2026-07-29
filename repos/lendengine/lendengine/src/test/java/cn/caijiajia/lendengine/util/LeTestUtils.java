package cn.caijiajia.lendengine.util;

import java.util.concurrent.ThreadLocalRandom;

/**
 * @author limingliang
 */
public class LeTestUtils {

    private static final ThreadLocalRandom random = ThreadLocalRandom.current();

    private LeTestUtils() {
    }

    public static <T extends Enum<T>> T randomEnumValue(Class<T> ec) {
        T[] values = ec.getEnumConstants();
        return values[random.nextInt(values.length)];
    }
}
