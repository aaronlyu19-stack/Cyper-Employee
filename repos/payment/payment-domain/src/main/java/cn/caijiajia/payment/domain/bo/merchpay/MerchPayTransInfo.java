package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.MerchPayWayEnum;
import cn.caijiajia.payment.common.constant.NotifyWayEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.UrgentTagEnum;
import cn.caijiajia.payment.common.req.JointMerchPayDetail;
import cn.caijiajia.payment.domain.bo.common.TransConfigInfoBo;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
 * 代付交易信息
 */
@Setter
@Getter
public class MerchPayTransInfo {

    @NotBlank(message = "bizCode不能为空")
    private String bizCode;

    @NotBlank(message = "bizSerial不能为空")
    private String bizSerial;

    private Long amount;

    private AccountTypeEnum accountTypeEnum;

    private String remark;

    /**
     * 交易来源
     */
    private String transactionChannelSource;

    /**
     * 是否需要审批
     */
    private boolean needApproval = false;

    /**
     * 请求扩张信息
     */
    private JSONObject reqExtend;

    /**
     * 支付工具
     */
    private PayToolEnum payToolEnum;

    /**
     * 交易类型
     */
    private BizTypeEnum bizTypeEnumFullParam = BizTypeEnum.MERCH_PAY;

    /**
     * payment_trans.order_no
     */
    private String paymentTransOrderNoFullParam;

    /**
     * trans_log 主键
     */
    private String transLogTransSerialFullParam;

    /**
     * 代付交易流水号
     */
    private String thirdPartyMerchSerialFullParam;

    /**
     * 代付方式
     */
    private MerchPayWayEnum merchPayWayEnumFullParam;

    /**
     * 代付方式为拦截时被拦截交易处理为哪种终态，成功：SUCCESS 失败：FAILED
     */
    private TransResultStatus interceptResultStatusEnumFullParam;

    /**
     * 通知方式
     */
    private NotifyWayEnum notifyWayEnum;

    /**
     * 交易创建时间
     */
    private Date createdAtFullParam;

    /**
     * 交易配置信息
     */
    private TransConfigInfoBo transConfigInfoBoFullParam;

    /**
     * 代付交易结果回调地址
     */
    private String notifyUrlFullParam;

    /**
     * 代付交易结果回调请求方式:GET POST
     */
    private String notifyMethodFullParam;

    /**
     * 借款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    private String loanLifeToken;

    /**
     * 交易模式策略输出
     */
    private String busModFullParam;

    /**
     * 正向交易流水号，退款场景会使用
     */
    private String userPayMerchSerial;

    /**
     * 退款交易-正向交易交易日期
     * 特殊使用场景：1.DP离线数据，项目空间：ads_app_settlement.ads_app_settlement_payment_channel_merchid_fee_df,业务场景：平台扣款分账——收款当日如果出现支付宝的差异退款，需要对原交易的接收分帐的二级商户号扣除差异退款的金额
     */
    private Date userPayMerchDay;

    /**
     * 退款交易-正向交易交易商户号
     * 特殊使用场景：1.DP离线数据，项目空间：ads_app_settlement.ads_app_settlement_payment_channel_merchid_fee_df,业务场景：平台扣款分账——收款当日如果出现支付宝的差异退款，需要对原交易的接收分帐的二级商户号扣除差异退款的金额
     */
    private String userPayMerchId;

    /**
     * 退款交易-正向交易交易渠道
     * 特殊使用场景：1.DP离线数据，项目空间：ads_app_settlement.ads_app_settlement_payment_channel_merchid_fee_df,业务场景：平台扣款分账——收款当日如果出现支付宝的差异退款，需要对原交易的接收分帐的二级商户号扣除差异退款的金额
     */
    private String userPayChannel;

    /**
     * 币种
     */
    private CurrencyEnum currency;

    /**
     * 同城标记
     */
    private boolean cityFlag;

    /**
     * 加急标记
     */
    private UrgentTagEnum urgentTag;

    /**
     * 使用场景，代付审批流中 申请人 名称
     */
    private String applicantName;

    /**
     * 使用场景，代付审批流中 申请人部门 名称
     */
    private String applicantDepartmentName;

    /**
     * 支付渠道
     * bizCode = YMJS 异名结算场景下必传
     */
    private String payChannel;

    /**
     * 商户号
     * bizCode = YMJS 异名结算场景下必传
     */
    private String upstreamDefMerchId;

    /**
     * bizCode 的配置对象
     */
    private String bizName;

    /**
     * 助贷方主体
     */
    private String collaborativeEntity;

    /**
     * 主体类型
     */
    private EntityTypeEnum entityTypeEnum;

    /**
     * 多方联合代付，多方代付金额明细，联合代场景下必填
     */
    private List<JointMerchPayDetail> jointMerchPayDetailList;


    /**
     * 交易类型
     */
    private TransType transType;

    /**
     * 账户余额
     */
    private Long  accountBalance = 0L;

    /**
     * 退款交易数量
     */
    private int refundTransCount;

    /**
     * 是否需要查询账户余额
     */
    private boolean needQueryAccountBalance = false;

}
