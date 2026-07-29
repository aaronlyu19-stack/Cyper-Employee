package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendSubmitBusinessType;
import cn.caijiajia.channelcoreapi.domain.credit.*;
import cn.caijiajia.channelcoreapi.domain.lend.BankArea;
import cn.caijiajia.channelcoreapi.domain.lend.LendExtendInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 借款提交请求参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendSubmitReq extends BaseReq {

    private static final long serialVersionUID = 5794409789358240100L;
    /**
     * 借款流水号
     */
    @NotBlank(message = "借款流水号不能为空")
    private String channelLendSerial;

    /**
     * 渠道订单号
     */
    @NotBlank(message = "渠道订单号不能为空")
    private String channelLoanId;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 借款金额
     * <strong>提交时不可以为空，切要大于0；验码时可以为空</strong>
     */
    private Integer amount;

    /**
     * 借款期数
     * <strong>提交时不可以为空，切要大于0；验码时可以为空</strong>
     */
    private Integer stage;

    /**
     * 借款用途
     * <strong>提交时不可以为空；验码时可以为空</strong>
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
     * <strong>提交时不可以为空；验码时可以为空</strong>
     */
    private String bankCardNo;

    /**
     * 身份证号
     */
    private String identificationNo;

    /**
     * 是不是查询客户中心补充借款数据
     */
    private Indicator queryCustomer;

    /**
     * 是不是查询卡信息补充借款数据
     */
    private Indicator queryCard;

    /**
     * 银行编号
     */
    private String bankNo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 卡类型
     * 说明: CREDIT：信用卡; DEBIT：借记卡
     */
    private CardTypeEnum cardType;

    /**
     * 账务业务模式
     */
    private LendSubmitBusinessType lendSubmitBusinessType = LendSubmitBusinessType.LOAN_PLAN_RETURNED;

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
    @Valid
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
    @Valid
    private ContactInfo contactInfo;

    /**
     * 支持验码失败重试
     */
    private Indicator verifyCodeFailedRetry;

    /**
     * 资方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 资方利率
     */
    private BigDecimal fundInterestRate;

    /**
     * 风险利率
     */
    private BigDecimal lendFeeRate;
    /**
     * productCD
     */
    private String productCode;

    /**
     * 担保比例（0~1）
     */
    private BigDecimal guaranteeRatio;

    /**
     * 担保实体
     */
    private String collaborativeEntity;

    /**
     * 被担保实体
     */
    private String reverseGuaranteeEntity;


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
     * 刷新预借款绑卡纪录信息；如：uid信息，cardId
     * Y：刷新；N：不刷新
     */
    private Indicator refreshPreLendBindCard;
}
