package cn.caijiajia.channelcore.entity.webvo.defaults.repay;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author wuxiaoxing
 * @date 2024/12/14 19:33
 */
@Data
@Accessors(chain = true)
public class SoldPayOffRequest {
    /**
     *订单号
     */
    private String billNo;
    /**
     *渠道
     */
    private String channel;
    /**
     *用户Id
     */
    private String uid;
}
