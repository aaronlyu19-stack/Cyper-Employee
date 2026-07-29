package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 还款试算记录
 *
 * @author: wuqingwu
 * @create: 2025/02/20 20:13
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "repay_trial_record")
public class RepayTrialRecord {

    /**
     * 主键
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 还款试算流水号
     */
    @Column(name = "request_serial")
    private String channelRepayTrialSerial;

    /**
     * API渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;

    /**
     * 内部用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 渠道订单号
     */
    @Column(name = "channel_loan_id")
    private String channelLoanId;

    /**
     * 数禾订单号
     */
    @Column(name = "order_no")
    private String orderNo;

    /**
     * 还款期数，多个期数数组形式
     */
    @Column(name = "stages")
    private String stages;

    /**
     * 还款方式，还款试算返回
     */
    @Column(name = "repay_mode")
    private String repayMode;

    /**
     * 银行
     */
    @Column(name = "bank")
    private String bank;

    /**
     * 资方id
     */
    @Column(name = "asset_id")
    private String assetId;

    /**
     * 还款试算状态：FAIL：试算失败，SUCCESS：试算成功
     */
    @Column(name = "repay_trial_status")
    private String repayTrialStatus;

    /**
     * 还款试算响应码
     */
    @Column(name = "code")
    private ResponseEnum code;

    /**
     * 还款试算响信息
     */
    @Column(name = "message")
    private String message;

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
