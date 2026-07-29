package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import javax.persistence.Table;

/**
 * 还款试算日志
 */
@Getter
@Setter
@Table(name = "bus_repay_trail_log")
public class RepayTrailLog {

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
     * 还款方式：SINGLE："按期顺序还款试算",PAYOFF："提前结清",MULTI："多期还款"
     */
    private String repayType;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 银行名称
     */
    private String bank;

    /**
     * 资产id
     */
    private String assetId;

    /**
     * 处理状态：FAIL("试算失败") SUCCESS("试算成功")
     */
    private String status;

    /**
     * 试算结果，失败保存原因，成功记录试算结果
     */
    private String message;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}