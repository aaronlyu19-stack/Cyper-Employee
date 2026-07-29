package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 借款日志表
 * Description: 借款日志表
 * Copyright: 数禾科技 Copyright(c) 2024-09-20
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_lend_order_ext")
public class LendOrderExt {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 渠道交易号
     */
    private String serial;
    /**
     * API渠道
     */
    private String channel;
    /**
     * 还呗用户id
     */
    private String uid;
    /**
     * 内部交易序列号
     */
    private String innerSerial;
    /**
     * 还呗订单号
     */
    private String orderNo;
    /**
     * 重构订单前的初始订单号
     */
    private String firstOrderNo;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 银行
     */
    private String bank;
    /**
     * 资方id
     */
    private String assetId;
    /**
     * 订单状态
     */
    private String status;
    /**
     * 失败描述
     */
    private String message;
    /**
     * 扩展属性
     */
    private String extInfo;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 优惠券ID
     */
    private String couponId;
    /**
     * 交易类型
     */
    private String tradeModel;
    /**
     * 请求信息
     */
    private String requestInfo;
    /**
     * 错误码
     */
    private String code;

    /**
     * 协议状态
     */
    private String contractStatus;
}
