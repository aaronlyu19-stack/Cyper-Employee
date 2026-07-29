package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.stream.Stream;

/**
 * @author liMingLiang
 * @date 2019/10/21
 */
@Data
public class PayGwBaseConfig {

    /**
     * 屏蔽Error日志的关键词列表
     */
    private List<String> suppressErrorMsgList;

    public static Stream<String> suppressErrorMsgStream(PaymentConfigs paymentConfigs) {
        if (paymentConfigs.getPayGwBaseConfig() == null || CollectionUtils.isEmpty(paymentConfigs.getPayGwBaseConfig().suppressErrorMsgList)) {
            return Stream.empty();
        }
        return paymentConfigs.getPayGwBaseConfig().suppressErrorMsgList.stream();
    }
}
