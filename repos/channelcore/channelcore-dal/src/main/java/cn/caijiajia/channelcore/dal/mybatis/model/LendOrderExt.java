package cn.caijiajia.channelcore.dal.mybatis.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
/**
 * Title: 借款日志表
 * Description: 借款日志表
 * Copyright: 数禾科技 Copyright(c) 2024-09-17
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

    private String serial;

    private String channel;

    private String uid;

    private String innerSerial;

    private String firstOrderNo;

    private String businessType;

    private String bank;

    private String assetId;

    private String orderNo;

    private String status;
    /**
     * 错误码
     */
    private String code;

    private String message;

    private String extInfo;

    private Date createdAt;

    private Date updatedAt;

    private String couponId;

    /**
     * 交易类型
     */
    private String tradeModel;
    /**
     * 请求信息
     */
    private String requestInfo;

    private String channelEquityOrderNo;

    private String equityOrderNo;

    private String equityToken;

    private String equityCode;

    private String productCode;

    /**
     * 试算流水号
     */
    private String lendToken;

}