package cn.caijiajia.fundcore.feign.obtiandata.resp.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter @Setter
public class CardVo {
    private String bankName;
    private String cardBin;
    private String cardName;
    private CardType cardType;
    private String fundttBankCode;
    private Integer length;
    private String unipayBankCode;
    private String supernetBankNo;
    private String supernetBankCode;
    private String baofuBankCode;
    private String cardId;
    private String cardNo;
    private String cardPic;
    private Integer creditLimit;
    private String creditDueDate;
    private Integer bindStatus;
    private List<Function> functions;
    private String fundttCardId;
    private String mobile;
    private String repaymentDay;
    private String uid;
    private String uname;
    private Integer certificateType;
    private String certificateNo;
    private Date createdAt;
    private Date updatedAt;
    private String fromAppName;
}
