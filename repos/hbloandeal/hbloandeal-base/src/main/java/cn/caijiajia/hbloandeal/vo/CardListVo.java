package cn.caijiajia.hbloandeal.vo;

import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.loanproduct.common.Resp.creditcardpayment.InvestCard;
import lombok.*;

import java.util.List;

/**
 * Created by wangyang on 2017/12/26.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardListVo {
    private List<HbCreditCard> hbCreditCards;
    private List<HbDebitCard> hbDebitCards;
    private List<InvestCard> investCards;
    private String openFundAccount;
    private String userStatus;
    private String hbCustomerName;
    private String tipMessage;
}
