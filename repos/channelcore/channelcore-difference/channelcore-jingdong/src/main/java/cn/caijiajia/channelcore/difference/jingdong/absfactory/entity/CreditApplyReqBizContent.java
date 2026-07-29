package cn.caijiajia.channelcore.difference.jingdong.absfactory.entity;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 授信申请业务请求参数实体类
 *
 * @author wangtaotao
 * @version 1.0
 */
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditApplyReqBizContent implements Serializable {


    private static final long serialVersionUID = -4514039168656468738L;
    /**
     * 外部流水号，一次请求一个全局唯一的流水号。
     * 暂时没有重复性校验，生成规则：TX+orgCode+yyyyMMdd+sequence ，长度不超过 40 位。
     * 此参数为必填项。
     */
    private String outTradeNo;

    /**
     * 机构编号，用于标识发起请求的机构。
     * 最大长度为 32 位，此参数为必填项。
     */
    private String orgCode;

    /**
     * 项目编号，用于标识具体的项目。
     * 最大长度为 32 位，此参数为必填项。
     */
    private String proNo;

    /**
     * 授信申请单号，由字母及数字组成，不能包含标点符号。
     * 建议格式：orgCode+yyyyMMdd+sequence 或 orgCode+合作方自身申请编号，最大长度为 40 位。
     * 此参数为必填项。
     */
    private String applicationNo;

    /**
     * 申请金额，最大长度为 32 位。
     * 此参数为必填项。
     */
    private BigDecimal applyAmount;

    /**
     * 用户姓名，最大长度为 64 位。
     * 此参数为必填项。
     */
    private String userName;

    /**
     * 用户证件类型，目前仅支持身份证，值为 0。
     * 最大长度为 8 位，此参数为必填项。
     */
    private String userCertType;

    /**
     * 用户证件号，最大长度为 64 位。
     * 此参数为必填项。
     */
    private String userCertNo;

    /**
     * 用户手机号，最大长度为 32 位。
     * 此参数为必填项。
     */
    private String userMobile;

    /**
     * 用户银行卡号，最大长度为 32 位。
     * 此参数为必填项。
     */
    private String userBankCard;

}