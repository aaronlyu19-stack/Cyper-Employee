package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.AccountConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.AccountMappingDO;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.AccountConfigPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.AccountMappingPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.AccountPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CustomerSummaryPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 信贷账户客户DO与PO转换
 *
 * @author zfl
 * @date 2025/3/8 12:43
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface AccountConvert {
    AccountConvert INSTANCE = Mappers.getMapper(AccountConvert.class);

    /**
     * 信贷账户DO转PO
     *
     * @param account 信贷账户DO
     * @return 信贷账户PO
     */
    @Mapping(target = "accountType", source = "accountId")
    AccountPo convertAccount(AccountDO account);

    /**
     * 信贷账户PO转DO
     *
     * @param accountPo 信贷账户PO
     * @return 信贷账户DO
     */
    @Mapping(target = "accountId", source = "accountType")
    AccountDO convertAccountDomain(AccountPo accountPo);

    /**
     * 信贷账户PO转DO-集合
     *
     * @param accountPos 信贷账户PO-集合
     * @return 信贷账户DO-集合
     */
    List<AccountDO> convertAccountDomain(List<AccountPo> accountPos);


    /**
     * 信贷客户映射DO转po
     *
     * @param customerSummary 信贷客户DO
     * @return 信贷客户PO集合
     */
    CustomerSummaryPo convertCustomerSummary(CustomerSummaryDO customerSummary);

    /**
     * 信贷客户映射Po转DO
     *
     * @param customerSummaryPo 信贷客户PO集合
     * @return 信贷客户DO
     */
    CustomerSummaryDO convertCustomerSummaryDomain(CustomerSummaryPo customerSummaryPo);

    /**
     * 信贷客户映射Po转DO-集合
     *
     * @param customerSummaryPos 信贷客户PO集合
     * @return 信贷客户DO-集合
     */
    List<CustomerSummaryDO> convertCustomerSummaryDomain(List<CustomerSummaryPo> customerSummaryPos);

    /**
     * 信贷账户映射DO转PO
     *
     * @param accountMapping 信贷账户映射DO
     * @return 信贷账户映射PO
     */
    @Mapping(target = "accountType", source = "accountId")
    AccountMappingPo convertAccountMapping(AccountMappingDO accountMapping);

    /**
     * 信贷账户映射DO更新信贷账户映射DO
     *
     * @param accountMapping        信贷账户映射DO
     * @param currentAccountMapping 信贷账户映射DO
     */
    void updateAccountMapping(AccountMappingDO accountMapping, @MappingTarget AccountMappingDO currentAccountMapping);

    /**
     * 信贷账户映射DO更新信贷账户映射ENTITY
     *
     * @param accountMapping   信贷账户映射DO
     * @param accountMappingPo 信贷账户映射PO
     */
    @Mapping(target = "accountType", source = "accountId")
    void updateAccountMapping(AccountMappingDO accountMapping, @MappingTarget AccountMappingPo accountMappingPo);

    /**
     * 信贷账户映射PO转DO-集合
     *
     * @param accountMappingList 信贷账户映射PO-集合
     * @return 信贷账户映射DO-集合
     */
    List<AccountMappingPo> convertAccountMapping(List<AccountMappingDO> accountMappingList);

    /**
     * 信贷账户映射PO转DO
     *
     * @param accountMappingPo 信贷账户映射PO-集合
     * @return 信贷账户映射DO-集合
     */
    @Mapping(target = "accountId", source = "accountType")
    AccountMappingDO convertAccountMappingDomain(AccountMappingPo accountMappingPo);


    /**
     * 信贷账户配置DO转Po
     *
     * @param accountConfig 信贷账户配置
     * @return 信贷账户配置PO
     */
    @Mapping(target = "accountType", source = "accountId")
    AccountConfigPo convertAccountConfig(AccountConfigDO accountConfig);

    /**
     * 信贷账户配置DO更新信贷账户配置DO
     *
     * @param accountConfig        信贷账户配置
     * @param currentAccountConfig 信贷账户配置当前
     */
    void updateAccountConfig(AccountConfigDO accountConfig, @MappingTarget AccountConfigDO currentAccountConfig);

    /**
     * 信贷账户配置DO更新信贷账户配置ENTITY
     *
     * @param accountConfig   信贷账户配置
     * @param accountConfigPo 信贷账户配置PO
     */
    @Mapping(target = "accountType", source = "accountId")
    void updateAccountConfig(AccountConfigDO accountConfig, @MappingTarget AccountConfigPo accountConfigPo);

    /**
     * 信贷账户配置ENTITY转DO
     *
     * @param accountConfigPo 信贷账户配置PO
     * @return 信贷账户配置
     */
    @Mapping(target = "accountId", source = "accountType")
    AccountConfigDO convertAccountConfigDomain(AccountConfigPo accountConfigPo);

}
