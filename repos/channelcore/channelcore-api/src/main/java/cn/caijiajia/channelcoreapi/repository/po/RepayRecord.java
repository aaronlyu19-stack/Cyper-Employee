package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayApplyResultBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 还款记录
 *
 * @author: wuqingwu
 * @create: 2025/02/21 15:04
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "repay_record")
public class RepayRecord {



    /**
     * 主键
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 渠道还款流水号
     */
    @Column(name = "request_serial")
    private String channelRepaySerial;

    /**
     * 还款内部流水号
     */
    @Column(name = "repay_serial")
    private String repaySerial;

    /**
     * API渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 渠道用户ID
     */
    @Column(name = "cuid")
    private String cuid;

    /**
     * 还呗用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 渠道订单号
     */
    @Column(name = "channel_loan_id", nullable = false)
    private String channelLoanId;

    /**
     * 还呗订单号
     */
    @Column(name = "order_no")
    private String orderNo;

    /**
     * 还款期数，多个期数数组形式
     */
    @Column(name = "stages")
    private String stages;

    /**
     * 还款金额，渠道传了就用渠道传的，如果没传就用还款试算金额
     */
    @Column(name = "repay_amount")
    private Integer repayAmount;

    /**
     * 还款入账金额
     */
    @Column(name = "income_amount")
    private Integer incomeAmount;

    /**
     * 还款来源
     * MANUAL_REPAY：主动还款
     * AUTO_DEDUCT：批扣
     * MANUAL_DEDUCT：人工扣款
     * AO_OFFLINE：线下还款
     */
    @Column(name = "repay_way")
    private RepayWayEnum repayWay;

    /**
     * 请求来源
     * autodeduct：批扣
     * accountingoperation：运营平台
     * hbloandeal：主营
     * channel：渠道
     */
    @Column(name = "request_source")
    private String requestSource;

    /**
     * 还款模式，还款试算返回
     */
    @Column(name = "repay_mode")
    private String repayMode;

    /**
     * 还款状态
     */
    @Column(name = "repay_status")
    private RepayStatusEnum repayStatus;

    /**
     * 响应码
     */
    @Column(name = "code")
    private ResponseEnum code;

    /**
     * 响应描述
     */
    @Column(name = "message")
    private String message;

    /**
     * 还款业务对象
     * 场景：还款二次绑卡跳转到绑卡页验证通过后触发还款提交
     */
    @Column(name = "repay_info", columnDefinition = "TEXT")
    private String repayInfo;

    /**
     * 还款结果内容
     */
    @Column(name = "repay_result", columnDefinition = "TEXT")
    private String repayResult;

    /**
     * 还款结果通知流水
     */
    @Column(name = "repay_notify_serial")
    private String repayNotifySerial;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
