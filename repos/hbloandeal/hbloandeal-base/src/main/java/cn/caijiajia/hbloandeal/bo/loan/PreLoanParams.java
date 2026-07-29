package cn.caijiajia.hbloandeal.bo.loan;

import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.*;

import java.util.Map;

/**
 * @author shehong
 * @date 2019/6/19
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLoanParams {

    private String loanLifeToken;

    private String bizSerial;

    /** 借款环节保险请求参数 */
    private InsureLendReq insureLendReq;

    private Boolean isFirstLend;

    private Integer lendAmount;

    private CardBo lendCard;

    private CardBo repayCard;

    private String lendPurpose;

    private String lendSource;

    private String lendType;

    private Account account;

    private String accountType;

    private String assetBank;

    private String assetProductId;

    private Integer availableLimit;

    private Map<String, Object> lendParams;

    private String businessType;

    private String cjjId;

    private String couponId;

    private Integer groupId;

    private Integer productId;

    private Integer stage;

    private String uid;

    private String extField;

    private String preLoanMsgSerial;

}
