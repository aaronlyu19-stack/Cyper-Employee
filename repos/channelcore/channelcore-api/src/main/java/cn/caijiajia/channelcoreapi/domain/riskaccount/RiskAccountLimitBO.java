package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AssetType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 额度业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RiskAccountLimitBO {

    /**
     * 内部用户id
     */
    private String uid;
    /**
     * 账户号
     */
    private String accountNo;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 可用额度-原始
     */
    private Integer availableLimit;
    /**
     * 授信额度-原始
     */
    private Integer limit;
    /**
     * 已用额度
     */
    private Integer usedLimit;
    /**
     * 授信额度-ACL计算后
     */
    private Integer riskCreditAcl;
    /**
     * 可用额度-ACL计算后
     */
    private Integer riskAvailableAcl;
    /**
     * 额度账户状态
     */
    private AccountStatus accountStatus;
    /**
     * 额度账户额度类型
     */
    private String limitType;
    /**
     * 额度账户资产类型
     */
    private AssetType assetsType;
    /**
     * 到期时间
     */
    private LocalDateTime expireDate;
    /**
     * 开户时间
     */
    private LocalDateTime createdDate;
    /**
     * 风险账户
     */
    private RiskAccountBO riskAccount;
    /**
     * 管制码列表
     */
    private List<RiskAccountBlockCodeBO> blockCodeList;
    /**
     * 账户是否冻结
     */
    private Boolean frozen;
}
