package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * @Author: gyk
 * @Description: 借款2.0前置判断模块记录
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPrepositionRecord {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 设备ID
     */
    private String cjjId;

    /**
     * 设备类型 iOS-i,安卓-a
     */
    private String osType;

    /**
     * 内部版本号
     */
    private String innVer;

    /**
     * 借款离线包版本号
     */
    private String borrowVersion;

    /**
     * 链接标识的来源 'push'/‘sms’/'cms'/'未知'
     */
    private String channel;

    /**
     * 链接标识的业务类型 ‘BALANCE_TRANSFER’/‘CASH’/‘HUGE_LOAN’/‘BUSINESS_LOAN’/‘HB_IMPREST’
     */
    private String bsyType;

    /**
     * 链接标识的账户类型 '轻'/'重'/'未知'
     */
    private String accountTypeLink;

    /**
     * 是否跳转到借款1.0  1-是，0-否
     */
    private String isOldLend;

    /**
     * 进入借款1.0的原因  '未获取到轻重标识'/'重转轻'/'灰度外'/'还呗代偿'/‘预借款’
     */
    private String reasonOldLend;

    /**
     * 调接口的账户类型 '轻'/'重'/'未知'
     */
    private String accountTypeApi;

    /**
     * 是否通过前置判断并进入借款2.0页面 1-是、进入借款2.0页面，0-否、未进入借款2.0页面
     */
    private String isSuccess;

    /**
     * 拦截原因码 含管制码/禁申期管制码在内
     */
    private String reasonCode;

    /**
     * 拦截描述 ‘session验证不通过’/'系统维护'/'轻重判断异常'/'无对应产品授信额度'/‘风险阻断异常’/'风险强制阻断'/'补件前置阻断'/'资方准入未通过'/'可用额度低于借款最低限额'/‘其他’
     */
    private String reasonDesc;

    /**
     * 禁申截止日期（被禁申时有此字段）
     */
    private String rBDeregulationDate;

    /**
     * 本次最低借款限额
     */
    private Integer amountLimitLow;

    /**
     * 本次最高借款限额
     */
    private Integer amountLimitHigh;

    /**
     * 本次可选还款方式
     */
    private String payWay;

    /**
     * 本次可选期数范围
     */
    private String stageAvailable;

    /**
     * 记录创建时间
     */
    private String createdAt;

    /**
     * 记录更新时间
     */
    private String updatedAt;

    /**=========================== V2版本 更新线 =========================== */

    /**
     * 借款流程版本号(1,2,3,4,5)
     */
    private String lendProcessVersion;

    /**
     * 借款阶段
     */
    private String lendStep;

    /**
     * 对应loanLifeToken，串联用户的整个借款过程，用户每次从入口进入，都需要重新生成
     */
    private String bizSerial;

    /**
     * 是否触发试算（1-是，0-否；触发借款第二步trialscheme，只要有触发则为是）
     */
    private String isTrialScheme;

    /**
     * 是否带优惠券触发试算（1-是，0-否；触发借款第二步trialscheme，只要有带优惠券触发则为是）
     */
    private String isTrialSchemeWithCoupon;

    /**
     * 是否试算成功（1-是，0-否；成功刷新试算页面则为是）
     */
    private String isTrialSchemeSuccess;

    /**
     * 是否展示婚姻栏位（1-是，0-否）
     */
    private String isMarried;

    /**
     * 是否展示平均月收入栏位（1-是，0-否）
     */
    private String isIncome;

    /**
     * 是否展示公司名称栏位（1-是，0-否）
     */
    private String isCompany;

    /**
     * 是否展示优质用户专享栏位  （1-是，0否）
     */
    private String isTotalPremiumOffers;

    /**
     * 金额（取最新一次）
     */
    private String lendAmount;

    /**
     * 期数（取最新一次）
     */
    private String stage;

    /**
     * 还款方式（取最新一次）
     */
    private String repayType;

    /**
     * 年化利率
     */
    private String yearRate;

    /**
     * 产品类型（预留字段，可为空）
     */
    private String productCd;

    /**
     * 资方（取最新一次）
     */
    private String assetBank;

    /**
     * 资金包（取最新一次）
     */
    private String assetId;

    /**
     * 优惠券编码（取最新一次）
     */
    private String couponId;

    /**
     * 放款卡id（取最新一次，未选卡则为null）
     */
    private String lendCardId;

    /**
     * 放款卡对应银行（取最新一次，未选卡则为null）：轻资产重构
     */
    private String lendCardBank;

    /**
     * 还款卡id （取最新一次，未选卡则为null）
     */
    private String repayCardId;

    /**
     * 是否展示职业信息栏位（1-是，0-否）
     */
    private String isProfession;

    /**
     * 是否提交借款（客户端页面项校验通过之后，触发借款第三步）
     */
    private String isSubmit;

    /**
     * 是否带优惠券提交借款（1-是，0-否）
     */
    private String isSubmitWithCoupon;

    /**
     * 是否需要强制协议弹窗（1-是，0-否）
     */
    private String needSelectContract;

    /**
     * 强制协议弹窗同意时间
     */
    private String selectContractTim;

    /**
     * 是否需要人脸识别
     */
    private String needFaceIdentify;

    /**
     * 是否需要H5外部开户（1-是，0-否）
     */
    private String needAccountOpen;

    /**
     * H5外部开户完成时间
     */
    private String accountOpenTim;

    /**
     * H5外部开户完成状态
     */
    private String accountOpenStatus;

    /**
     * 动码手机号（若未发送动码则为空）
     */
    private String vCodeMobile;

    /**
     * 动码验证通过时间
     */
    private String vCodeVerifyTim;

    /**
     * 动码是否发送成功
     */
    private String vCodeSendSuccess;

    /**
     * 是否需要后置补件（1-是，0-否）
     */
    private String needSupplement;

    /**
     * 后置补件完成时间
     */
    private String supplementTim;

    /**
     * 是否需要交易密码（1-是，0-否）
     */
    private String needPassWord;

    /**
     * 交易密码验证状态
     */
    private String passWordStatus;

    /**
     * 交易密码更新时间
     */
    private String passWordUpdateDate;

    /**
     * 交易密码失败原因
     */
    private String passWordFailReason;

    /**
     * 是否确认借款（触发借款第四步）
     */
    private String isConfirm;

    /**
     * 成功提交借款时间
     */
    private String confirmSuccessTim;

    /**
     * 提交借款后的状态（成功-1，失败-0）
     */
    private String confirmStatus;

    /**
     * 订单号（借款确认成功之后就有ord_no了）
     */
    private String orderNo;

    /**================ 轻资产重构特有字段 更新线 ================ */

    /**
     * 策略返回页面（取交易策略输出项中loanAllow结果，1：进入借款页面/0：弹窗引导去授信页面）
     */
    private String loanAllow;

    /**
     * 策略返回原因（取交易策略输出项中reason结果）
     */
    private String reasonLoanAllow;

    /**
     * 策略返回可借资方列表（取交易策略输出项中loanList结果）
     */
    private String loanList;

    /**
     * 策略返回资方名称（取交易策略输出项中bsy_type的值）
     */
    private String banksInfoFBsyType;

    /**
     * 策略返回还款方式（取交易策略输出项中loan_type的值与bsy_type做拼装，如MSXF_DL-分期还款，WANDA-分期还款）
     */
    private String banksInfoFLoanType;

    /**
     * 策略返回推荐话术（取交易策略输出项中cornerMark的值与bsy_type做拼装，如"MSXF_DL_额度最高"）
     */
    private String banksInfoFCornerMark;

    /**
     * 策略返回借款状态（取交易策略输出项中ebable的值与bsy_type做拼装，如MSXF_DL_true/MSXF_DL_false）
     */
    private String banksInfoFEbable;

    /**
     * 策略返回借款类型（取交易策略输出项中accountType的值与bsy_type做拼装，如MSXF_DL_TT_CASH或者MSXF_DL_TT）
     */
    private String banksInfoFAccountType;

    /**
     * 策略返回借款可用额度（取交易策略输出项中available_limit的值与bsy_type做拼装,如MSXF_DL_50000）
     */
    private String banksInfoFAvailableLimit;

    /**
     * 是否带婚姻信息提交借款（1-是，0-否）
     */
    private String isSubmitWithMarriage;

    /**
     * 是否带平均月收入提交借款（1-是，0-否）
     */
    private String isSubmitWithIncome;

    /**
     * 是否带选择职业类型提交借款（1-是，0-否）
     */
    private String isSubmitWithOccupation;

    /**
     * 是否带公司名称提交借款（1-是，0-否）
     */
    private String isSubmitWithCompany;

    /**
     * 借款用途
     */
    private String usageOfLoan;

    /**
     * H5渠道或者原生客户端
     */
    private String appChannel;

    /**
     * ================ 极速借款相关 ================
     */

    //记录弹框未展示原因
    private String convenientNotShowReason;

    //记录是否展示弹框(0,1)
    private String isShowConvenient;

    //记录重资产是否走完借款全链路(0,1)
    private String isSubmitAndConfirmByHeavy;

    //记录是否已经调用了借款倒计时接口(0,1)
    private String isCallCountDown;

    //记录极速借款的版本(1,2,2.1,3)
    private String convenientVersion;

    //记录极速借款接受消息的类型
    private String convenientMessageType;

    /**
     * ================ 借款4.0 相关 ================
     */

    //前置补件类型；（risk纯补件/riskBlock补件后阻断）
    private String preSupplementType;

    //后置补件类型；（risk纯补件/riskBlock补件后阻断）
    private String postSupplementType;

    //是否调用T0接口；不为空则代表调用
    private String isCallT0;

    //调用LE接口状态；不为空则代表调用,success 接口调用成功, fail 接口调用异常
    private String submitLeStatus;

    private String lendType;

    //当前试算支持的信用卡数量字段
    private String schemeSupportCreditCardTotal;

    //当前试算支持的储蓄卡数量字段
    private String schemeSupportDebitCardTotal;

    //借款提交金额
    private String submitLendAmount;

    //轻资产预借款是否开户(0未开户,1已开户)
    private String hasLightAccount;

    // 路由返回的分期列表
    private String routestagelist;

    // 路由返回的分期
    private String routestage;

    // 路由返回的还款方式
    private String routerepaytype;

    // 路由输出的还款方式列表
    private String routepayway;

    // 路由降级标识
    private String downgrading;

    // 额度重审用户标识(额度重审用户: limitReview, 非额度重审用户: 默认值空)
    private String preloanTag;

    /**
     * ================ 权益相关 ================
     */
    // 权益确认
    private Boolean sureEquity;

    // 风险定价
    private String riskIrr;

    // 权益产品cd
    private String equityProductCd;

    // 权益勾选所在步骤
    private String equitySelectStep;

    // 当前流程是否可使用权益
    private Boolean canUseEquity;

    // 权益购买场景
    private String equityBuyScene;

    /**
     * ================ 会员相关 ================
     */
    // 勾选了会员的会员产品code
    private String vipCode;

    // 是否勾选会员
    private Boolean vipSelect;

    /**
     * 24利率试算灰度
     */
    private Boolean twentyFourTrialGray;

    /**
     * 轻资产试算资金异常码
     */
    private String lightTrialErrorCode;

    /**
     * 轻资产试算商务标准异常码
     */
    private String lightTrialStandardErrorCode;

    /**
     * 轻资产试算资方异常信息
     */
    private String lightTrialFundErrorMessage;

    /**
     * 是否是连续借款
     */
    private boolean continueLend;

    // ========== REQ-34839 息费明细改造新增字段 ==========

    /**
     * 试算路由出的资方列表（按路由优先级排序，逗号分隔）
     */
    private String routedAssetList;

    /**
     * 是否触发息费明细弹窗（1=展示/0=不展示）
     */
    private String needCostDetailShow;

    /**
     * 外露展示资方（按路由优先级排序，逗号分隔）
     */
    private String showAssetList;

    /**
     * 息费弹窗展示形态（REQ-35108）：combine 融合 / separate 分区确认
     */
    private String costDetailShowType;

    /**
     * 是否需要跳转资方H5（true/false）REQ-34771
     */
    private String needFundH5Redirect;

}
