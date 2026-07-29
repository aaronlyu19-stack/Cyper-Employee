package cn.caijiajia.fundcore.constant;

import java.math.BigDecimal;

/**
 * Created by zhanghao on 2019/7/25.
 */
public class ContractConstant {

    private ContractConstant() {
    }

    public static final String USER_NAME = "userName";

    public static final String USER_ID_NO = "userIdNo";

    public static final String USER_MOBILE = "userMobile";

    public static final String LEND_CARD_NAME = "lendCardName";

    public static final String CONTRACT_NO_NEW = "contractNoNew";

    public static final String CAPITAL_PRINCIPLE = "capitalPrinciple";

    public static final String PRINCIPLE = "principle";

    public static final String STAGE = "stage";

    public static final String SHUHE_FUWUFEI_ALL = "shuhefuwufeiall";

    public static final String LEND_CARD_NO = "lendCardNo";

    public static final String CARD_NO = "cardNo";

    public static final String CONTACT_ADDR = "contactAddr";

    public static final String USER_EMAIL = "userEmail";

    public static final String ORDER_NO = "orderNo";

    public static final String CONTRACT_NO = "contractNo";

    public static final String INCLUDE_PLAN = "includePlan";

    public static final String TRUE = "true";

    //借款人还款卡开户行：如XX银行
    public static final String REPAY_CARD_NAME = "repayCardName";

    //借款人还款卡卡号
    public static final String REPAY_CARD_NO = "repayCardNo";

    //用户实际年化利率
    public static final String FEE_RATE = "feeRate";

    //借款用途
    public static final String LOAN_USE = "loanUse";

    //合同实际签订日
    public static final String SIGN_DAY = "signDay";

    // 合同授权日期
    public static final String SIGN_DATE = "signDate";

    //合同编号
    public static final String NUMBER = "number";

    //lpr 浮动值
    public static final String INTEREST_RATE = "interestrate";

    //还款日期
    public static final String BANK_PLAN_REPAY_DATE = "bankPlanRepayDate";

    //应还金额
    public static final String BANK_PLAN_TOTAL_AMOUNT = "bankPlanTotalAmount";

    //本金
    public static final String BANK_PLAN_PRINCIPAL = "bankPlanPrincipal";

    //利息
    public static final String BANK_PLAN_INTEREST = "bankPlanInterest";

    //对客定价 -IRR年化利率
    public static final String IRR_FEE_RATE = "irrFeeRate";

    //借款用途
    public static final String LOAN_USAGE = "loanUsage";

    public static final String BANK_NAME = "bankName";

    public static final String BIND_TIME = "bindTime";

    public static final String LOAN_START_DATE = "loanStartDate";
    public static final String LOAN_END_DATE = "loanEndDate";
    public static final String REPAY_CHANNEL = "repayChannels";
    public static final String YEAR_INTEREST_RATE = "interestRate";
    public static final String ACCOUNT_NO = "accountNo";

    /** LPR */
    public static final String QUOTATION_RATE = "quotationrate";
    /** 发布日期 */
    public static final String PUBLISH_DATE = "publishDate";

    public static final BigDecimal HUNDRED = new BigDecimal(100);

    public static final String INSIDE_REASON = "(内部)";

    public static final String FUND_REASON = "(资方)";

    public static final String REDIS_KEY = "fundcore:%s:%s:%s";

    public static final String BUSINESS_TYPE = "businessType";

    public static final String TEMP_BASE_PATH = "/temp/%s/%s";

    public static final String LEND_TRIAL_CACHE_TEMPLATE = "fundcore:lendTrial:%s:%s";


}
