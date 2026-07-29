package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayBo {
    private String uid;
    private UserApplyInfo user;
    private Account account;
    //放款到信用卡
    private CardBo lendCard;
    private CardBo creditCard;
    private CardBo correctLendCard;
    private CardBo initLendCard;   //初始放款卡
    //还款选择的储蓄卡
    private CardBo debitCard;
    private Coupon coupon;
    private String bank;
    private Integer amount;
    private String orderNo;
    private Integer stage;
    private String businessType;
    private String bizSerial;
    private BigDecimal feeRate;
    private Integer limit;
    private List<OrderInfo.PlanInfo> stagePlanList;
    private Date lendAt;
    //老的恒丰
    private Boolean lendPayment;
    private Customer customer;
    private Boolean isFirstLend;
    private String cjjId;
    private OrderInfo createdOrder;
    //是否h5放完需要建立pipeline
    private Boolean needNewPipe;
    private String merchSerial;
    //防止多次放款
    private Boolean processLend;
    private String selectBankToken;
    private Map<String, Object> lendParams;
    private String assetId;

    private Integer productId;
    private Integer groupId;
    private Integer withdrawFee;

    private String currentBanks;
    private String transLogId;

    //多个放用，第一次的serial用作核心的creationSerial需要单独记。
    private String firstBizSerial;

    /** 中银无缝借款用途 */
    private String comUseType;

    /** 借款环节保险请求参数 */
    private InsureLendReq insureLendReq;

    /** 借款类型 */
    private String lendType;

    /** 借款生命周期token */
    private  String loanLifeToken;

    private String accountType;

    private Integer availableLimit;

    //借款利率
    private BigDecimal lendFeeRate;
    //客户IRR
    private BigDecimal customerIRR;

    //利息
    private Integer fee;

    //交易创建时间
    private Date lendCreateAt;

    public CardBo getCorrectLendCard(){
        if(this.correctLendCard != null){
            return correctLendCard;
        }
        if( lendCard != null ){
            return lendCard;
        }
        if ( creditCard != null){
            return creditCard;
        }
        if ( debitCard != null){
            return debitCard;
        }
        return null;
    }

    public String getCouponId(){
        if(coupon!=null)
            return coupon.getCouponId();
        return null;
    }
}
