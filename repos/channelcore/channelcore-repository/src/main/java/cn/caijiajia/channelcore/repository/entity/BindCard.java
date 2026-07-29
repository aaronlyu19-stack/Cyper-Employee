package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 用户绑卡记录表
 * Description: 用户绑卡记录表
 * Copyright: 数禾科技 Copyright(c) 2024-09-20
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_bind_card")
public class BindCard {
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
     * 渠道用户id
     */
    private String cuid;
    /**
     * 还呗用户id
     */
    private String uid;
    /**
     * 四要素-身份证号
     */
    private String idNo;
    /**
     * 四要素-手机号
     */
    private String mobile;
    /**
     * 四要素-姓名
     */
    private String name;
    /**
     * 四要素-银行卡号
     */
    private String bankCardNo;
    /**
     * 中台卡ID
     */
    private String cardId;
    /**
     * 业务用途（借款，还款，进件）
     */
    private String cardUse;
    /**
     * 银行卡类型（DEBIT:借记卡，CREDIT:信用卡）
     */
    private String cardType;
    /**
     * 银行机构号
     */
    private String bankCode;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 开户行地址
     */
    private String bankAddress;
    /**
     * 签约状态(yn
     */
    private String signStatus;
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
     * 签约资方
     */
    private String assetBank;
    /**
     * 签约成功次数
     */
    private Integer signNum;
    /**
     * 业务类型 API_ASSET（API重资产）、API_LIGHT（API轻资产）
     */
    private String busType;
    /**
     * 绑卡处理流水号
     */
    private String transSerial;
    /**
     * 验证流水号
     */
    private String verifySerial;
    /**
     * 验证序列号
     */
    private String verifyToken;
    /**
     * 第三方借款订单号
     */
    private String thirdOrderNo;
    /**
     * 第三方还款流水号
     */
    private String repaySerial;
}
