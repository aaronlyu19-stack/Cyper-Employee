package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 借款校验对象
 *
 * @author liuchenglong
 * @date 2025-02-20 09:57
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendCheckBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 渠道借款前置校验流水号
     */
    private String channelLendCheckSerial;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 借款期数
     */
    private Integer stage;
}
