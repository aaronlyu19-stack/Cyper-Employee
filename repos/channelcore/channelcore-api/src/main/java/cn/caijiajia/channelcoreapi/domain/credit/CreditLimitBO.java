package cn.caijiajia.channelcoreapi.domain.credit;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import cn.caijiajia.channelcoreapi.domain.pricing.FeeRateInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 授信额度业务务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditLimitBO extends BaseBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 外部用户id
     */
    private String cuid;

    /**
     * 渠道授信流水号
     */
    private String applySerial;
    /**
     * 授信进件流水号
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
     * 当前额度账户已使用额度
     */
    private Integer usedAmount;

    /**
     * 账户开户时间
     */
    private LocalDateTime accountOpenTime;

    /**
     * 授信通过时间
     */
    private LocalDateTime validDate;

    /**
     * 到期时间戳
     */
    private Long validDateStamp;

    /**
     * 到期时间
     */
    private LocalDateTime expireDate;

    /**
     * 到期时间戳
     */
    private Long expireDateStamp;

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
    private LocalDateTime blockEndDate;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 用户是否可用
     * true：可用
     * false：不可用
     * 空：未设置值
     */
    private Boolean userAvailable;

}
