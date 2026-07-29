package cn.caijiajia.hbloandeal.bo.loan;

import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by roderickWang on 5/15/17.
 */

@Setter
@Getter
@Builder
public class SelectAssetBo {
    private UserApplyInfo userApplyInfo;
    private CardBo creditCard;
    private Integer principle;
    private String businessType;
    private String product;
    private Account account;
    private Integer stage;

    private String couponType;

    //TT账户授信之后，drools决定的放款账户类型
    private String lendAccountType;

    //预借款还款卡
    private String repayCardId;
}
