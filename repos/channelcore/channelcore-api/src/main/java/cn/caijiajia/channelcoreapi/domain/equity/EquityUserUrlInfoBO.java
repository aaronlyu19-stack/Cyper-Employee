package cn.caijiajia.channelcoreapi.domain.equity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 权益信息
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquityUserUrlInfoBO {

    /**
     * 权益订单号
     */
    private String equityOrderNo;


    /**
     * 权益code
     */
    private String equityCode;

    /**
     * 行权url
     */
    private String equityUserUrl;

    /**
     * 渠道名
     */
    private String channel;
}
