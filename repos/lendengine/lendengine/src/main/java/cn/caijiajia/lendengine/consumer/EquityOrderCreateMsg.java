package cn.caijiajia.lendengine.consumer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 权益订单生成消息
 *
 * @author 付晓飞
 * @date 2025/6/16 10:53
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquityOrderCreateMsg {

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 会员号
     */
    private String vipNo;

    /**
     * 关联号 (loanLifeToken)
     */
    private String relationSerial;

    /**
     * 产品类型
     */
    private String productClass;

    /**
     * 产品编码
     */
    private String productCode;

    /**
     * 权益订单状态
     */
    private String status;

    /**
     * 订单金额
     */
    private int amount;

    /**
     * 业务类型，借款搭售为 TYING_OPEN
     */
    private String businessType;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建记录id
     */
    private String createdNo;

    /**
     * 开通渠道，借款搭售为 APP_NEW
     */
    private String openChannel;

    /**
     * 开通场景，借款搭售为 OPEN
     */
    private String scene;

    /**
     * 是否是借款开通权益订单
     *
     * @return true:是借款开通权益订单 | false:不是借款开通权益订单
     */
    public boolean isLendEquityOrder() {
        return true;
    }

}
