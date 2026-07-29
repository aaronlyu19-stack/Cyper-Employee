package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/06 10:51
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindCardConfirmBo {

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
     * 验证值
     */
    private String verifyValue;

    /**
     * 扩展域
     */
    private Map<String,Object> reqExtInfo;


    private String uid;

    private String cardNo;

    private CardTypeEnum cardType;

    private String certificateNo;

    private CertificateType certificateType;

    private String userName;

    private String bankMobile;

    private String bankName;
    /**
     * 资金方
     */
    private BankEnum assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 签约渠道
     */
    private TransChannelEnum transChannel;

    /**
     * 请求来源
     */
    private String requestSource;

    /**
     * 提交下游时间
     */
    private Date submitAt;

    /**
     * 下游返回终态时间
     */
    private Date finishedAt;

    private BindCardResult bindCardResult;

    private CardTrans cardTrans;

    private VerifyInfo verifyInfo;


    private String subSceneCode;

}
