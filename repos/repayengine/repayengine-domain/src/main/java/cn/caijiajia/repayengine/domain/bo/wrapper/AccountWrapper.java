package cn.caijiajia.repayengine.domain.bo.wrapper;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.AssetsTypeEnum;
import cn.caijiajia.accountbalance.common.constant.LimitTypeEnum;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @desc：TODO
 * @date：2019-09-02 18:32
 * @author：lujie
 */
@Slf4j
@Getter
@Setter
@Builder
public class AccountWrapper {
    /**
     * 账户号
     */
    private String accountNo;
    /**
     * 账户类型
     */
    private AccountTypeEnum accountType;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 可用余额
     */
    private Integer availableBalance;
    /**
     * 可用额度
     */
    private Integer availableLimit;
    /**
     * 授信额度
     */
    private Integer limit;
    /**
     * 已用额度
     */
    private Integer usedLimit;
    /**
     * 风险ACL授信
     */
    private Integer riskCreditAcl;
    /**
     * 风险ACL可用
     */
    private Integer riskAvailableAcl;
    /**
     * 客户ACL授信
     */
    private Integer customerCreditAcl;
    /**
     * 客户ACL可用
     */
    private Integer customerAvailableAcl;
    /**
     * 额度账户额度是否可用
     */
    private AccountStatusEnum accountStatus;
    /**
     * 额度账户额度类型
     */
    private LimitTypeEnum limitType;
    /**
     * 额度账户资产类型
     */
    private AssetsTypeEnum assetsType;
}
