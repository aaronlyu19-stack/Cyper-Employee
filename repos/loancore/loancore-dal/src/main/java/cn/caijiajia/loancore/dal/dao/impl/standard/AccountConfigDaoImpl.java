package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.IAccountConfigDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountConfigDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountConfigEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.AccountConfigRepository;
import cn.caijiajia.loancore.dal.dao.mapper.AccountMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/2.
 */
@Component
public class AccountConfigDaoImpl implements IAccountConfigDao {

    @Autowired
    private AccountConfigRepository accountConfigRepository;

    @Override
    public void save(AccountConfigDO accountConfig) {
        final AccountConfigEntity accountConfigEntity = AccountMapper.INSTANCE.convertAccountConfig(accountConfig);
        accountConfigRepository.save(accountConfigEntity);
    }

    @Override
    public void update(AccountConfigDO accountConfig) {
        final Long id = accountConfig.getId();
        ExceptionUtils.checkArgument(id != null, ErrorResponseEnum.DATA_MODIFY_ERROR, "id不能为空");
        AccountConfigEntity accountConfigEntity = accountConfigRepository.findById(id).orElseThrow(() -> new LoanBizException(ErrorResponseEnum.DATA_MODIFY_ERROR));
        AccountMapper.INSTANCE.updateAccountConfig(accountConfig, accountConfigEntity);
        accountConfigRepository.save(accountConfigEntity);
    }

    @Override
    public AccountConfigDO findAccountConfig(String accountId) {
        final AccountConfigEntity accountConfigEntity = accountConfigRepository.findByAccountId(accountId);
        return AccountMapper.INSTANCE.convertAccountConfigDomain(accountConfigEntity);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
