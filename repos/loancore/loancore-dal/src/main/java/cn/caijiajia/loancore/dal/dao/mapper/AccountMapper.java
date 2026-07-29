package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.AccountConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.AccountMappingDO;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountConfigEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountMappingEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CustomerSummaryEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 信贷账户相关数据层转换
 * </pre>
 * Created by wangtaotao on 2024/7/19.
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface AccountMapper {

    AccountMapper INSTANCE = Mappers.getMapper(AccountMapper.class);

    /**
     * 信贷账户配置DO转ENTITY
     *
     * @param accountConfig
     * @return
     */
    AccountConfigEntity convertAccountConfig(AccountConfigDO accountConfig);

    /**
     * 信贷账户配置DO更新信贷账户配置DO
     *
     * @param accountConfig
     * @param currentAccountConfig
     */
    void updateAccountConfig(AccountConfigDO accountConfig, @MappingTarget AccountConfigDO currentAccountConfig);

    /**
     * 信贷账户配置DO更新信贷账户配置ENTITY
     *
     * @param accountConfig
     * @param accountConfigEntity
     */
    void updateAccountConfig(AccountConfigDO accountConfig, @MappingTarget AccountConfigEntity accountConfigEntity);

    /**
     * 信贷账户配置ENTITY转DO
     *
     * @param accountConfigEntity
     * @return
     */
    AccountConfigDO convertAccountConfigDomain(AccountConfigEntity accountConfigEntity);

    /**
     * 信贷账户DO转ENTITY
     *
     * @param account
     * @return
     */
    AccountEntity convertAccount(AccountDO account);

    /**
     * 信贷账户ENTITY转DO
     *
     * @param accountEntity
     * @return
     */
    AccountDO convertAccountDomain(AccountEntity accountEntity);

    /**
     * 信贷账户ENTITY转DO-集合
     *
     * @param accountEntityList
     * @return
     */
    List<AccountDO> convertAccountDomain(List<AccountEntity> accountEntityList);

    /**
     * 信贷账户映射DO转ENTITY
     *
     * @param accountMapping
     * @return
     */
    AccountMappingEntity convertAccountMapping(AccountMappingDO accountMapping);

    /**
     * 信贷账户映射DO更新信贷账户映射DO
     *
     * @param accountMapping
     * @param currentAccountMapping
     */
    void updateAccountMapping(AccountMappingDO accountMapping, @MappingTarget AccountMappingDO currentAccountMapping);

    /**
     * 信贷账户映射DO更新信贷账户映射ENTITY
     *
     * @param accountMapping
     * @param accountMappingEntity
     */
    void updateAccountMapping(AccountMappingDO accountMapping, @MappingTarget AccountMappingEntity accountMappingEntity);

    /**
     * 信贷账户映射ENTITY转DO-集合
     *
     * @param accountMappingList
     * @return
     */
    List<AccountMappingEntity> convertAccountMapping(List<AccountMappingDO> accountMappingList);

    /**
     * 信贷账户映射ENTITY转DO
     *
     * @param accountMappingEntity
     * @return
     */
    AccountMappingDO convertAccountMappingDomain(AccountMappingEntity accountMappingEntity);

    /**
     * 信贷客户映射DO转ENTITY
     *
     * @param customerSummary
     * @return
     */
    CustomerSummaryEntity convertCustomerSummary(CustomerSummaryDO customerSummary);

    /**
     * 信贷客户映射ENTITY转DO
     *
     * @param customerSummaryEntity
     * @return
     */
    CustomerSummaryDO convertCustomerSummaryDomain(CustomerSummaryEntity customerSummaryEntity);

    /**
     * 信贷客户映射ENTITY转DO-集合
     *
     * @param customerSummaryEntityList
     * @return
     */
    List<CustomerSummaryDO> convertCustomerSummaryDomain(List<CustomerSummaryEntity> customerSummaryEntityList);
}
