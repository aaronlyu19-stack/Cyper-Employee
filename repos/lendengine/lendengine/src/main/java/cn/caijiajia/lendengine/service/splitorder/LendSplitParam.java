package cn.caijiajia.lendengine.service.splitorder;

import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.SplitResultBo;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendSplitParam {

    private String uid;
    private UserInfo user;
    private Account account;
    private Coupon coupon;

    //借款卡
    private CardBo lendCard;
    private CardBo firstLendCard;
    //还款卡
    private CardBo repayCard;

    private Integer lendAmount;
    private Integer stage;
    private String bizType;
    private String bizSerial;
    private String lendType;

    private Integer groupId;

    private Integer productId;

    private Boolean isFirstLend;
    private String lendSource;

    private String accountType;

    private String product;

    private String bizTypeTag;

    private SplitResultBo splitResultBo;

    private Map<String, Object> extField;

    private String leGenOrderNo;

}
