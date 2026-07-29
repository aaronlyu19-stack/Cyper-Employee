package cn.caijiajia.hbloandeal.bo.loan;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.hbloandeal.bo.Coupon;
import cn.caijiajia.hbloandeal.bo.Customer;
import cn.caijiajia.hbloandeal.bo.OrderInfo;
import cn.caijiajia.hbloandeal.common.bo.UserInfo;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum;
import cn.caijiajia.loanproduct.common.dto.ConfirmLendVo;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmLendBo {


    private String uid;

    private String cjjId;

    private Integer amount; //借款金额

    private Integer stage;  //借款期数

    private String selectBankToken;

    private String bank;

    private String assetId;

    //优惠券
    private Coupon coupon;

    //放款卡
    private CardVo lendCard;

    //还款卡
    private CardVo repayCard;

    /** 借款用途 */
    private String comUseType;

    /** 借款环节保险请求参数 */
    private InsureLendReq insureLendReq;

    /** 用户相关数据*/

    private UserInfo user;

    private Account account;

    private Customer customer;

    //业务类型 余额代偿、现金贷
    private BusinessTypeEnum businessType;

    /** 借款类型 预借款、正式借款 */
    private String lendType;

    /**费率相关*/
    private Integer productId;

    private Integer groupId;

    private Integer withdrawFee;

    private BigDecimal feeRate;

    private BigDecimal annualFeeRate;

    private Integer limit;

    private Integer availableLimit;

    /** 订单相关*/
    private OrderInfo createdOrder;

    private String orderNo;

    private String bizSerial;

    private List<OrderInfo.PlanInfo> stagePlanList;

    private Date lendAt;

    private Boolean isFirstLend;

    private String merchSerial;
    //防止多次放款
    private Boolean processLend;

    private String currentBanks;

    private String transLogId;

    //多个放用，第一次的serial用作核心的creationSerial需要单独记。
    private String firstBizSerial;

    /**借款审核结果*/
    private LoanAuditResp loanAuditResp;

    /**返回vo*/
    private ConfirmLendVo confirmLendVo;

    private boolean cashDefaultCardSet;  //现金贷借款是否已将借款卡设为默认还款卡

    //是否为大额贷，cash时有效
    private boolean largeLoan;

    private String accountType;

    private Map<String,Object> extField;
    //借款利率
    private BigDecimal lendFeeRate;
    //客户IRR
    private BigDecimal customerIRR;

    //待还利息
    private Integer fee;

    //交易创建时间
    private Date lendCreateAt;

    private String loanLifeToken;

    public boolean getLargeLoan() {
        return largeLoan;
    }
}
