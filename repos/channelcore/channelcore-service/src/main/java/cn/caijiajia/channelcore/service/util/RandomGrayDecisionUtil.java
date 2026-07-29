package cn.caijiajia.channelcore.service.util;

import org.springframework.stereotype.Component;

import java.util.function.Supplier;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 灰度决策工具类-随机数灰度
 *
 * @author liuchenglong
 * @date 2025-06-19 14:46
 */
@Component
public class RandomGrayDecisionUtil {

    private final Supplier<Double> randomSupplier;

    public RandomGrayDecisionUtil() {
        this(() -> ThreadLocalRandom.current().nextDouble());
    }

    public RandomGrayDecisionUtil(Supplier<Double> randomSupplier) {
        this.randomSupplier = randomSupplier;
    }

    /**
     * 随机数灰度
     *
     * @param grayRatio 灰度比例
     * @return true: 命中；false: 未命中
     */
    public boolean inGray(double grayRatio) {
        return randomSupplier.get() < grayRatio;
    }

}
