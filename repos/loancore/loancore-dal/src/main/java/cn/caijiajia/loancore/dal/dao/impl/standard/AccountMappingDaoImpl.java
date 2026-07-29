package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.IAccountMappingDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountMappingDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountMappingEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.AccountMappingRepository;
import cn.caijiajia.loancore.dal.dao.mapper.AccountMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/2.
 */
@Component
public class AccountMappingDaoImpl implements IAccountMappingDao {

    @Autowired
    private AccountMappingRepository accountMappingRepository;

    @Override
    public void save(AccountMappingDO accountMapping) {
        AccountMappingEntity accountMappingEntity = AccountMapper.INSTANCE.convertAccountMapping(accountMapping);
        accountMappingRepository.save(accountMappingEntity);
    }

    @Override
    public void update(AccountMappingDO accountMapping) {
        final Long id = accountMapping.getId();
        ExceptionUtils.checkArgument(id != null, ErrorResponseEnum.DATA_MODIFY_ERROR, "id不能为空");
        AccountMappingEntity accountMappingEntity = accountMappingRepository.findById(id).orElseThrow(() -> new LoanBizException(ErrorResponseEnum.DATA_MODIFY_ERROR));
        AccountMapper.INSTANCE.updateAccountMapping(accountMapping, accountMappingEntity);
        accountMappingRepository.save(accountMappingEntity);
    }

    @Override
    public void update(List<AccountMappingDO> accountMappingList) {
        if (CollectionUtils.isEmpty(accountMappingList)) {
            return;
        }
        accountMappingList.forEach(this::update);
    }

    @Override
    public void save(List<AccountMappingDO> accountMappingList) {
        final List<AccountMappingEntity> accountMappingEntityList = AccountMapper.INSTANCE.convertAccountMapping(accountMappingList);
        accountMappingRepository.saveAll(accountMappingEntityList);
    }

    @Override
    public AccountMappingDO findAccountMapping(String productCd, String assetId, String channel) {
        final AccountMappingEntity accountMapping = accountMappingRepository.findByProductCdAndAssetIdAndChannel(productCd, assetId, channel);
        return AccountMapper.INSTANCE.convertAccountMappingDomain(accountMapping);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
