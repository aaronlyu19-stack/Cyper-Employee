package cn.caijiajia.channelcoreapi.domain.repay;


import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 还款记录
 *
 * @author: wuqingwu
 * @create: 2025/02/13 16:13
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayRecordBO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 渠道还款流水号
     */
    private String channelRepaySerial;

    /**
     * 还款内部流水号
     */
    private String repaySerial;

    /**
     * API渠道
     */
    private String channel;

    /**
     * 渠道用户ID
     */
    private String cuid;

    /**
     * 还呗用户id
     */
    private String uid;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 还呗订单号
     */
    private String orderNo;

    /**
     * 还款期数，多个期数数组形式
     */
    private List<Integer> stages;

    /**
     * 还款金额，渠道传了就用渠道传的，如果没传就用还款试算金额
     */
    private Integer repayAmount;

    /**
     * 还款入账金额
     */
    private Integer incomeAmount;

    /**
     * 还款来源
     * MANUAL_REPAY：主动还款
     * AUTO_DEDUCT：批扣
     * MANUAL_DEDUCT：人工扣款
     * AO_OFFLINE：线下还款
     */
    private RepayWayEnum repayWay;

    /**
     * 请求来源
     * autodeduct：批扣
     * accountingoperation：运营平台
     * hbloandeal：主营
     * channel：渠道
     */
    private String requestSource;

    /**
     * 还款模式，还款试算返回
     */
    private String repayMode;

    /**
     * 还款状态
     */
    private RepayStatusEnum repayStatus;

    /**
     * 响应码
     */
    private ResponseEnum code;

    /**
     * 响应描述
     */
    private String message;

    /**
     * 还款业务对象
     * 场景：还款二次绑卡跳转到绑卡页验证通过后触发还款提交
     */
    private RepayExtendInfo repayInfo;
    /**
     * 还款业务对象原值
     */
    private String repayInfoStr;

    /**
     * 还款结果内容
     */
    private RepayApplyResultBO repayResult;

    /**
     * 还款结果通知流水
     */
    private String repayNotifySerial;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
