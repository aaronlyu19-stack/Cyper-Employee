package cn.caijiajia.paymentengine.common.bo;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import lombok.*;

import java.util.Date;


/**
 * 创建银行卡请求对象
 * @description: 创建银行卡请求对象
 * @author: wuqingwu
 * @create: 2024/08/11 09:45
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCardBo {

    /**
     * 用户标识
     */
    private String uid;
    /**
     * 请求流水号
     */
    private String transSerial;
    /**
     * 场景
     */
    private SceneCodeEnum sceneCode;
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 卡类型
     */
    private CardTypeEnum cardType;
    /**
     * 用户名
     */
    private String userName;
    /**
     * 证件类型
     */
    private CertificateType certificateType;
    /**
     * 证件号
     */
    private String certificateNo;
    /**
     * 银行手机号
     */
    private String bankMobile;
    /**
     * 卡所属渠道
     */
    private Function systemNo;
    /**
     * 卡创建时间
     */
    private Date createdAt;
//    /**
//     * 资方
//     */
//    private BankEnum assetBank;
//    /**
//     * 资金包
//     */
//    private String assetId;
//    /**
//     * 交易类型
//     */
//    private TransTypeEnum transType;
//    /**
//     * 签约渠道(资方OR数禾)
//     */
//    private TransChannelEnum transChannel;
//    /**
//     * 数禾对应渠道
//     */
//    private PayChannelEnum payChannel;

//    /**
//     * 业务类型
//     */
//    private BusinessTypeEnum busiType;
//    /**
//     * 卡ID
//     */
//    private String cardId;


    /**
     * 信用卡额度
     */
    private Integer creditLimit;
    /**
     * 信用卡还款日期
     */
    private String repaymentDay;

}
