package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import java.util.List;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 还款提交
 *
 * @author: wuqingwu
 * @create: 2025/02/12 10:49
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepaySubmitReq extends BaseReq {

    private static final long serialVersionUID = -1365826200901567909L;
    /**
     * 还款流水号，用于唯一标识每一笔还款记录。
     */
    @NotBlank(message = "还款流水号不能为空")
    private String channelRepaySerial;

    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 还款来源
     *
     * @see RepayWayEnum
     * <strong>还款提交时，还款来源不能为空；验码时可以为空</strong>
     */
    private RepayWayEnum repayWay;
    /**
     * 渠道订单号，关联具体的贷款订单。
     */
    private String channelLoanId;

    /**
     * 借款流水号
     */
    private String lendSerial;
    /**
     * 还款期数，多期之间用逗号隔开。
     * <strong>还款提交时，还款期数不能为空；验码时可以为空</strong>
     */
    private List<Integer> stages;
    /**
     * 姓名，还款用户的姓名。
     */
    private String userName;
    /**
     * 手机号，还款用户的联系手机号码。
     */
    private String mobile;
    /**
     * 银行卡号，用于还款的银行卡号码。
     * <strong>还款提交时，银行卡号不能为空；验码时可以为空</strong>
     */
    private String bankCardNo;
    /**
     * 身份证号，还款用户的身份证号码。
     */
    private String identificationNo;
    /**
     * 银行编号，可选字段，对应还款银行卡所属银行的编号。
     */
    private String bankNo;
    /**
     * 银行名称，可选字段，对应还款银行卡所属银行的名称。
     */
    private String bankName;
    /**
     * 验证码，可选字段，二次绑卡时需要传递该验证码。
     */
    private String verifyCode;
    /**
     * 渠道扩展参数，可选字段，用于存储渠道相关的额外扩展信息。
     */
    private RepayExtendInfo extendInfo;
    /**
     * 是否提前结清
     */
    private Indicator earlySettle;
    /**
     * 是不是查询客户中心补充数据
     */
    private Indicator queryCustomer;
    /**
     * 是不是查询卡信息补充数据
     */
    private Indicator queryCard;
    /**
     * 协议号
     */
    private String contractNo;
    /**
     * 签约支付通道
     */
    private String payChannel;
    /**
     * 所属商户号
     */
    private String merchId;
    /**
     * 是否协议号共享
     */
    private Indicator cardDataSync;
    /**
     * 支持验码失败重试
     */
    private Indicator verifyCodeFailedRetry;
}
