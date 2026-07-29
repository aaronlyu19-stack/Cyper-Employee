package cn.caijiajia.lendengine.bo;

import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.sunline.cls.param.enums.RepayMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayBo {
    private String uid;
    /**
     * 来自personas.userinfo
     */
    private UserInfo user;
    /**
     * 部分字段来自 personas.customer
     */
    private Account account;
    private Date applyTime;

    //借款卡
    private CardBo lendCard;
    private CardBo firstLendCard;       //借款提交到第四步的借款卡 ，并不是第一次放款资方所使用的卡
    //还款卡
    private CardBo repayCard;
    private Coupon coupon;
    private String assetBank;
    private String assetProductId;
    private Integer lendAmount;
    private String orderNo;
    private String firstOrderNo;
    private Integer stage;
    /**
     * 取值bizTypeCode
     */
    private String businessType;
    private String bizSerial;
    private String parentBizSerial;
    private BigDecimal feeRate;
    private Integer limit;
    private Integer availableLimit;
    private Integer productId;
    private Integer groupId;
    private Integer withdrawFee;

    private String lendTransId;
    private String lendPurpose;

    //多个放用，第一次的serial用作核心的creationSerial需要单独记。
    private String firstBizSerial;
    /**
     * 借款用途
     */
    @Deprecated
    private String comUseType;
    /**
     * 借款类型
     */
    private String lendType;
    private String eventNo;
    private Date lendAt;
    /**
     * 放款失败的放款方，多个以","隔开
     */
    private String lendFailedAssetBanks;

    private Boolean isFirstLend;
    private String cjjId;
    private Boolean needNewPipe;
    private String merchSerial;
    private String lendSource;
    private Map<String, Object> extField;


    private String orderType;
    //真实账户类型 accountype
    private String accountType;

    //借款利率
    private BigDecimal lendFeeRate;

    /**
     * 客户IRR，设定年化费率
     */
    private BigDecimal customerIRR;

    private String product;

    private String merchantNo;

    //利息
    private Integer fee;

    private String abandonReason;

    private String bizTypeTag;

    /**
     * 真实年化费率
     */
    private BigDecimal annualFeeRate;

    private boolean sendMsg;           //是否发送过短信

    private boolean pollingHold;

    /**
     * 是否新借款流程
     * lmlnote 不需要关心，就当不存在
     */
    private boolean newRouteFlag;


    private Integer lv1PreAvailableLimit;//本交易对应一级账户可用额度（ACL1重资产）

    private Integer lv2PreAvailableLimit;//本交易对应二级账户可用额度（ACL2重资产）

    /**
     * 实际放款机构
     */
    private String lendFundCode;

    private boolean ignoreLimit;//为true代表tryCreateOrder时用了新额度接口

    /**
     * le自产的orderNo
     */
    private String leGenOrderNo;

    /**
     * le自产的cusOrderNo
     */
    private String leGenCusOrderNo;

    private boolean newLoanCoreFlag = false;

    /**
     * lmlnote 该字段仅DCP使用
     */
    private String requestSource;

    /**
     * 风控返回字段
     */
    private Map<String, Object> extendResult;

    /**
     * lendengine流程标识符，bizFLow灰度使用
     */
    private String leFlowIdentifier;

    /**
     * lendengine流程流水号，bizFLow灰度使用
     */
    private String leFlowBizSerial;

    /**
     * 降额用户标识，1=命中，0=未命中
     */
    private String passReduceLabel;

    /**
     * 可用分期
     */
    private List<Integer> enableStages;

    /**************************以下为待废弃的字段*****************************/
    @Deprecated
    private String currentBanks;
    @Deprecated
    private CardBo creditCard;
    @Deprecated
    private CardBo debitCard;
    @Deprecated
    private String bank;
    @Deprecated
    private Integer amount;
    @Deprecated
    private String assetId;
    private String productCd;
    private String productSubCd;
    private String productGroupCd;
    private RepayMethod repayMethod;
    private String totalWarrantyFee;
    private Integer warrantyStage;
    /**
     * lmlnote 不需要关心，就当不存在
     */
    private String routeVersion;
    /**
     * 申请金额
     */
    private Integer applyPrincipal;
    /**
     * 减免金额
     */
    private Integer reducePrincipal;
    /**
     * 调度处理机制
     */
    private String eventWay;
    /**
     * 客户端类型
     */
    private String osType;
    /**
     * 担保机构全称
     */
    private String guaranteeCompany;

    /**
     * 是否使用权益
     */
    private Boolean usedEquity;

    private CardBo getCorrectLendCard() {
        if (creditCard != null) {
            return creditCard;
        }
        if (debitCard != null) {
            return debitCard;
        }
        return null;
    }

    public String getCouponId() {
        if (coupon != null)
            return coupon.getCouponId();
        return null;
    }

    public CardBo getLendCard() {
        return LEUtils.nvl(lendCard, getCorrectLendCard());
    }

    public CardBo getRepayCard() {
        return LEUtils.nvl(repayCard, getDebitCard());
    }

    public String getAssetBank() {
        return LEUtils.nvl(assetBank, getBank());
    }

    public String getAssetProductId() {
        return LEUtils.nvl(assetProductId, getAssetId());
    }

    public Integer getLendAmount() {
        return LEUtils.nvl(lendAmount, getAmount());
    }

    public String getLendPurpose() {
        return LEUtils.nvl(lendPurpose, getComUseType());
    }

    public String getLendFailedAssetBanks() {
        return LEUtils.nvl(lendFailedAssetBanks, getCurrentBanks());
    }

}
