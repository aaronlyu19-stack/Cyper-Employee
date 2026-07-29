package cn.caijiajia.lendengine.common.mq;

import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 借款订单hold消息
 *
 * @author 付晓飞
 * @date 2025/7/16 16:21
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LendOrderHoldMsg {

    /**
     * 用户id
     */
    private String uid;

    /**
     * 提交流水号
     */
    private String bizSerial;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * hold场景
     * 避免使用 OrderHoldTypeEnum.valueOf(orderHoldScene)，防止枚举类被修改导致异常
     * {@link OrderHoldTypeEnum}
     */
    private String orderHoldScene;

    /**
     * 曝光的权益类型
     * {@link cn.caijiajia.vipship.common.constant.VipProductClassEnum}
     */
    private String exposeEquityProductClass;

    /**
     * 最近一次放款的业务流水号
     */
    private String lastLendRecordBizSerial;

    /**
     * 放款资方bank
     */
    private String assetBank;

    /**
     * 放款资方 asset id
     */
    private String assetProductId;

    /**
     * 是否使用权益
     */
    private boolean usedEquity;

    /**
     * 放款金额
     */
    private Integer lendAmount;

    /**
     * hold 状态
     *  “start”: hold 开始
     *  "end":hold 结束
     */
    private String holdStatus;

    /**
     * 当前订单状态
     */
    private String lendStatus;

    /**
     * hold 开始时间
     */
    private Date holdStartTime;

    /**
     * hold 结束时间
     *  holdStatus 为 “start” 时为预计的结束时间
     *  最终结束时间以 holdStatus 为 “end” 的 hold结束时间为准
     */
    private Date holdEndTime;

}
