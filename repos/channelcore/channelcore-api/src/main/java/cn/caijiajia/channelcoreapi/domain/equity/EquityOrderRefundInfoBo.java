package cn.caijiajia.channelcoreapi.domain.equity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 权益退款信息
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquityOrderRefundInfoBo {

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行卡号
     */
    private String cardNo;

    /**
     *  姓名
     */
    private String name;

    /**
     * 金额
     */
    private Long amount;

}
