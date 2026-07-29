package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * 还款订单信息-日志表
 */
@Getter
@Setter
@Table(name = "bus_repay_order")
public class RepayOrder {

    /**
     * 数据唯一键
     */
    private Long id;

    /**
     * 渠道交易号流水
     */
    private String serial;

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
     * 还呗订单号
     */
    private String orderNo;

    /**
     * 还款期数
     */
    private String stages;

    /**
     * 还款方式：SINGLE："按期顺序还款试算",PAYOFF："提前结清",OVERDUE："逾期还款"
     */
    private String repayType;

    /**
     * 还款来源：AUTO_DEDUCT("(系统)自动批扣"),MANUAL_REPAY("(用户)主动还款"),MANUAL_DEDUCT("人工扣款"),AO_OFFLINE("(数禾对公)线下还款"),OUTER_OFFLINE("(第三方对公)线下还款");
     */
    private String repayFrom;

    /**
     * 内部交易序列号
     */
    private String innerSerial;

    /**
     * 还款状态：CREATED("还款提交"),SUBMIT_FAIL("提交失败"),PROCESSING("处理中"),SUCCESS("还款成功"),FAIL("还款失败")
     */
    private String status;

    /**
     * 失败描述
     */
    private String message;

    /**
     * 扩展信息
     */
    private String extInfo;

    /**
     * 请求信息
     */
    private String requestInfo;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 还款结果内容
     */
    private String resultInfo;
}