package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import lombok.*;

import java.util.Date;

/**
 * Created by huangshimin on 2022-04-01.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorsDataMsgBo {

    /**
     * 资方名称
     */
    private String bankName;

    /**
     * 资产包
     */
    private String assetId;

    /**
     * 资产属性：轻资产，重资产
     */
    private String assetAttribute;

    /**
     * uid
     */
    private String uid;

    /**
     * 银行卡名称
     */
    private String cardName;

    /**
     * 交易类型
     */
    private String transCodeEnum;

    /**
     * 信息
     */
    private String message;

    /**
     * 申请时间
     */
    private Date applyTime;

    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 借款总期数
     */
    private Integer stage;

    /**
     * 授信申请编号
     */
    private String creditApplyNo;

    /**
     * 资方用户编号
     */
    private String certNo;

    /**
     * 资方账户号
     */
    private String bankAccountNo;

    /**
     * 资方授信号
     */
    private String creditNo;

    /**
     * 错误码接口标准码值
     */
    private Integer apiStandardErrorCode;

    /**
     * 错误码商务标准码值
     */
    private String businessStandardErrorCode;

    /**
     * 错误码标准码值含义
     */
    private String businessStandardMsg;
}
