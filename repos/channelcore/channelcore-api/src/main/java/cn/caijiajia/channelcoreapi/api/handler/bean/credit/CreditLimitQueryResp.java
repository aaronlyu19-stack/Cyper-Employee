package cn.caijiajia.channelcoreapi.api.handler.bean.credit;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.pricing.FeeRateInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 进件申请响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditLimitQueryResp extends BaseResp {

    private static final long serialVersionUID = -8993807006492705063L;
    /**
     * 渠道授信流水号
     */
    private String applySerial;

    /**
     * 外部用户id
     */
    private String cuid;

    /**
     * 内部流水号
     */
    private String lawId;

    /**
     * 用户状态
     */
    private UserStatus userStatus;

    /**
     * 额度账户状态
     */
    private AccountStatus accountStatus;

    /**
     * 授信总额度
     */
    private Integer creditLimit;

    /**
     * 剩余可用额度
     */
    private Integer availableLimit;

    /**
     * 授信通过时间
     */
    private LocalDateTime validDate;

    /**
     * 到期时间
     */
    private String expireDate;

    /**
     * 最小借款申请金额
     */
    private Integer minLoanAmount;

    /**
     * 最大借款申请金额
     */
    private Integer maxLoanAmount;

    /**
     * 借款申请金额间隔
     */
    private Integer loanAmountStep;

    /**
     * 支持期数列表
     */
    private List<Integer> supportPeriods;

    /**
     * 支持费率列表
     */
    private List<FeeRateInfo> feeRateInfoList;

    /**
     * 是否被管制
     */
    private Indicator blocked;

    /**
     * 管制结束时间
     */
    private String blockEndDate;

    /**
     * 手机号
     */
    private String mobile;
}
