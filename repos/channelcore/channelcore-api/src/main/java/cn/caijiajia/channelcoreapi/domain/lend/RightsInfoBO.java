package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * 权益信息
 *
 * @author liuchenglong
 * @date 2025-02-20 14:28
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RightsInfoBO {

    /**
     * 是否走权益
     */
    private Indicator chooseRight;
    /**
     * 权益码
     */
    private String rightCode;

    /**
     * 权益名称
     */
    private String rightName;

    /**
     * 权益资方
     **/
    private String assetBank;

    /**
     * 权益订单号
     **/
    private String rightOrderNo;


}
