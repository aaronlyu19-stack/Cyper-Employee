package cn.caijiajia.repayfront.configuration;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.RevenueModelModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.DarkPeriodModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayControlModule;
import cn.caijiajia.fundconfig.common.constant.accountprocess.SettlementAdvanceTypeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;

import java.util.Collection;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/2/27
 */
public interface IFundConfigGather {

    /**
     * 查询并配置微信支付的资金结算方式。
     *
     * @param bank       资产对应的银行代码
     * @param assetId    资产ID
     * @param fundSettle 是否资金结算
     * @return 返回支付工具的资金配置信息，可能为空
     */
    Optional<PayToolFundConfig> weChatPay(String bank, String assetId, boolean fundSettle);

    /**
     * 使用AliPay SDK进行支付的基金配置接口。
     *
     * @param bank       银行代码，标识资产所属的银行。
     * @param assetId    资产ID，唯一标识一种支付方式。
     * @param fundSettle 是否资金结算，用于区分支付场景是在资金结算前还是结算后。
     * @return 返回一个Optional包装的PayToolFundConfig对象，包含了支付工具的配置信息。
     */
    Optional<PayToolFundConfig> aliPaySdk(String bank, String assetId, boolean fundSettle);


    /**
     * 调用支付宝接口进行支付的配置方法。
     *
     * @param bank       银行代码，标识资产所属的银行。
     * @param assetId    资产ID，用于标识具体的支付工具。
     * @param fundSettle 是否资金结算，用于区分查询的规则。
     * @return 返回支付工具的资金配置信息，可能为空。
     */
    Optional<PayToolFundConfig> aliPayApi(String bank, String assetId, boolean fundSettle);

    /**
     * 是否是轻资产
     *
     * @param bank    银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @return 是否是轻资产
     */
    boolean isSeamless(String bank, String assetId);


    /**
     * 是否是轻资产 v2
     *
     * @param assetBank 银行代码，标识资产所属的银行。
     * @return 是否是轻资产
     */
    boolean isSeamlessV2(String assetBank);

    /**
     * 经与资金组李义确认：黑暗期包含起止时间；资金配置中心不应包含任何业务逻辑，只能提供基础配置信息，故是否处于黑暗期的判断只能由业务系统自行实现
     *
     * @param bank    银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @return 是否正处于还款黑暗期，默认不在黑暗期
     */
    String repayDarkPeriodBlock(String bank, String assetId);

    /**
     * 是否使用双担保
     *
     * @param bank    银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @return 是否使用双担保
     */
    boolean isUseDoubleGuarantee(String bank, String assetId);

    /**
     * 根据银行和资产ID获取还款规则
     *
     * @param bank    银行代码，标识资产所属的银行。
     * @param assetId 资产ID，用于标识具体的支付工具。
     * @return 还款规则
     */
    RepayRule.RepayFront repayFront(String bank, String assetId);

    /**
     * 获取所有资金方
     *
     * @return 资金方列表
     */
    Collection<FundsPartner> getFundsPartners();

    /**
     * 获取收益模式
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 收益模式
     */
    RevenueModelModule getRevenueModelModule(String assetBank, String assetId);

    /**
     * 获取还款环节-还款校验配置区
     *
     * @param assetBank 资方
     * @param assetId   资金包
     * @return 资金配置中心-还款环节-还款校验配置区
     */
    RepayCheckModule getRepayCheckModule(String assetBank, String assetId);

    /**
     * 获取还款控制配置区信息
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 还款控制配置区信息
     */
    RepayControlModule getRepayControlModule(String assetBank, String assetId);

    /**
     * 获取资产属性
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 资产类型
     * "lightAsset"
     * "heavyAsset"
     */
    String getAssetType(String assetBank, String assetId);

    /**
     * 获取借款配置-黑暗期配置区
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return DarkPeriodModule 黑暗期配置
     */
    DarkPeriodModule getDarkPeriodModule(String assetBank, String assetId);

    /**
     * 获取提前结清规则配置-提前结清判断类型
     *
     * @param bank    资金方
     * @param assetId 资金包
     * @return SettlementAdvanceTypeEnum 提前结清判断类型
     */
    SettlementAdvanceTypeEnum getSettlementType(String bank, String assetId);

    /**
     * 获取提前结清规则配置-包含清分提前费用
     *
     * @param productCd 产品cd
     * @param bank      资金方
     * @param assetId   资金包
     * @return Boolean 是否包含清分提前费用
     */
    Boolean checkContainClearEarlyFee(String productCd, String bank, String assetId);

    /**
     * 查询资金车间配置中的还款配置（新）。
     * 该方法首先检查是否启用了新的还款规则配置日志，如果启用，则记录日志信息。
     * 然后，根据提供的银行和资产ID，从资金车间配置客户端获取相应的还款规则。
     *
     * @param assetBank 表示银行的标识，用于查询特定银行的还款规则。
     * @param assetId   表示资产的标识，用于查询特定资产的还款规则。
     * @return FundConfigFundRepayRule 类型，表示查询到的还款规则配置。
     */
    FundConfigFundRepayRule queryFundConfigFundRepayRule(String assetBank, String assetId);
}
