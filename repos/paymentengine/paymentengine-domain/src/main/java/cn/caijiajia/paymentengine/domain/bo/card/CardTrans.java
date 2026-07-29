package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.*;
import lombok.*;

import java.util.Date;
import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardTrans {

    private String uid;
    private String bizSerial;
    private String transSerial;
    private SceneCodeEnum sceneCode;
    private String subSceneCode;
    private String bankCode;
    private String cardNo;
    private CardTypeEnum cardType;
    private String userName;
    private CertificateType certificateType;
    private String certificateNo;
    private String bankMobile;
    private BankEnum assetBank;
    private String assetId;
    private TransTypeEnum transType;
    private SignCardTypeEnum subTransType;
    private TransChannelEnum transChannel;
    private PayChannelEnum payChannel;
    private Function systemNo;
    private BusinessTypeEnum busiType;
    private TransStatus transStatus;
    private String statusDesc;
    private TransTagEnum transTag;
    private String cardId;
    private String bindSerial;
    private String bankName;
    private String outerOrderNo;
    private String requestSource;
    private Integer hbCode;
    private Map<String,Object> extInfo;
    private Date submitAt;
    private Date finishedAt;
    private Date createdAt;
    private Date updatedAt;


}