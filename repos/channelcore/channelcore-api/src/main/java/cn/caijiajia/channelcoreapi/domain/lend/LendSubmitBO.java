package cn.caijiajia.channelcoreapi.domain.lend;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendSubmitBusinessType;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import cn.caijiajia.channelcoreapi.domain.card.BindCardInfoBO;
import cn.caijiajia.channelcoreapi.domain.credit.ContactInfo;
import cn.caijiajia.channelcoreapi.domain.credit.DeviceInfo;
import cn.caijiajia.channelcoreapi.domain.credit.FaceInfo;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.credit.LbsInfo;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 借款提交业务对象
 *
 * @author liuchenglong
 * @date 2025-02-19 14:35
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendSubmitBO extends BaseBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 内部放款流水号
     */
    private String lendSerial;

    /**
     * 借款流水号
     */
    private String channelLendSerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 借款期数
     */
    private Integer stage;

    /**
     * 借款用途
     * <p>
     * "1": "装修",
     * "2": "婚庆",
     * "3": "旅游",
     * "4": "教育",
     * "5": "租房",
     * "6": "汽车周边",
     * "7": "电子数码产品",
     * "8": "医疗",
     * "9": "个人日常消费"
     * </p>
     */
    private String purpose;

    /**
     * 姓名
     */
    private String userName;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 身份证号
     */
    private String identificationNo;

    /**
     * 银行编号
     */
    private String bankNo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 是不是查询客户中心补充借款数据
     */
    private Indicator queryCustomer;

    /**
     * 是不是查询卡信息补充借款数据
     */
    private Indicator queryCard;

    /**
     * 卡类型
     * 说明: CREDIT：信用卡; DEBIT：借记卡
     */
    private CardTypeEnum cardType;

    /**
     * 是否协议号共享
     */
    private Indicator cardDataSync;

    /**
     * 协议号
     * 说明: 绑卡直接同步协议号场景使用
     */
    private String contractNo;

    /**
     * 签约支付通道
     * 说明: 绑卡直接同步协议号场景使用
     */
    private String payChannel;

    /**
     * 所属商户号
     * 说明: 绑卡直接同步协议号场景使用
     */
    private String merchId;

    /**
     * 验证码
     * 说明: 二次绑卡时传
     */
    private String verifyCode;

    /**
     * 绑卡短信流水号
     */
    private String transSerial;

    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 用户选择资金区域
     * 说明: 接口试算返回区域列表，用户选择后借款提交
     */
    private BankArea bankArea;

    /**
     * 优惠券ID
     */
    private String couponId;

    /**
     * 渠道扩展参数
     * 说明: 同授信进件，贷中补件场景使用
     */
    private LendExtendInfo extendInfo;

    /**
     * 用户基本信息
     * 说明: 同授信进件，贷中补件场景使用
     */
    private UserBaseInfo userBaseInfo;

    /**
     * 身份证信息
     * 说明: 同授信进件，贷中补件场景使用
     */
    private IdentificationInfo identificationInfo;

    /**
     * 人脸信息
     * 说明: 同授信进件，贷中补件场景使用
     */
    private FaceInfo faceInfo;

    /**
     * 定位信息
     * 说明: 同授信进件，贷中补件场景使用
     */
    private LbsInfo lbsInfo;

    /**
     * 设备信息
     * 说明: 同授信进件，贷中补件场景使用
     */
    private DeviceInfo deviceInfo;

    /**
     * 联系人信息
     * 说明: 同授信进件，贷中补件场景使用
     */
    private ContactInfo contactInfo;

    /**
     * 银行卡id
     */
    private String cardId;

    /**
     * 经过校验，可用的优惠券ID
     */
    private String usableCouponId;

    /**
     * 借款产品
     */
    private String productCode;

    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 权益订单号
     */
    private String rightOrderNo;

    /**
     * 借款状态
     */
    private LendStatus lendStatus;
    
    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 借款结果是否已通知
     */
    private Indicator lendResultNotice;
    /**
     * 还款计划是否已通知
     */
    private Indicator repayPlanNotice;
    /**
     * 借款审核结果是否已通知
     */
    private Indicator lendAuditNotice;
    
    /**
     * 账户回灌是否通知TE入账
     */
    private Indicator lendLoanPlanPulled;

    /**
     * 担保订单号不能为空
     */
    private String guaranteeOrderNo;

    /**
     * 担保比例
     */
    @ApiModelProperty(value = "担保比例")
    private BigDecimal guaranteeRatio;

    /**
     * 担保模式
     */
    @ApiModelProperty(value = "担保模式")
    private BigDecimal guaranteeModel;


    /**
     * 反担保实体信息
     */
    @ApiModelProperty(value = "反担保实体信息")
    private String reverseGuaranteeEntity;

    /**
     * 合作实体信息：如 SJKJ
     */
    @ApiModelProperty(value = "合作实体信息：如 SJKJ")
    private String collaborativeEntity;

    /**
     * 客户风险定价(从pricing获取)
     */
    @ApiModelProperty("客户风险定价(从pricing获取)")
    private BigDecimal lendFeeRate;

    /**
     * 资方成本费率
     */
    private BigDecimal fundInterestRate;

    /**
     * 放款日期
     */
    private LocalDateTime lentTime;

    /**
     * 借款审核状态
     */
    private AuditStatus auditStatus;
    
    /**
     * 账务业务模式
     */
    private LendSubmitBusinessType lendSubmitBusinessType;

    /**
     * 刷新预借款绑卡纪录信息；如：uid信息，cardId
     * Y：刷新；N：不刷新
     */
    private Indicator refreshPreLendBindCard;
    
    /**
     * 资方
     */
    private String assetBank;
    /**
     * 内部授信流水号
     */
    private String lawId;


    /**
     * 是否走权益
     */
    private Indicator chooseEquity = Indicator.N;


    /**
     * 权益token
     */
    private String lendToken;

    /**
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;


    /**
     * 借款路由流水号
     */
    private String routeBizSerial;

    /**
     * 银行卡信息
     */
    private BindCardInfoBO bindCardInfo;
}
