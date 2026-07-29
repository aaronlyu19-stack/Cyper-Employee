package cn.caijiajia.fundcore.feign.customercenter.bo;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 客户银行卡信息
 *
 * @author 黄士民
 * @date 2025/11/5 15:59
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCardInfoBo {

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
