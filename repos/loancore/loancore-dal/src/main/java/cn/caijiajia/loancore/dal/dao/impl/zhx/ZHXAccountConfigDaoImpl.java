package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.IAccountConfigDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountConfigDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.AccountConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXAccountConfigMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.AccountConfigPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/8 16:54
 */
@Component
public class ZHXAccountConfigDaoImpl extends CommonBaseMapper<ZHXAccountConfigMapper, AccountConfigPo> implements IAccountConfigDao {

    @Autowired
    private ZHXAccountConfigMapper accountConfigMapper;

    @Override
    public void save(AccountConfigDO accountConfig) {
        if (Objects.isNull(accountConfig)) {
            return;
        }
        super.saveOrUpdate(AccountConvert.INSTANCE.convertAccountConfig(accountConfig));
    }

    @Override
    public void update(AccountConfigDO accountConfig) {
        final Long id = accountConfig.getId();
        ExceptionUtils.checkArgument(id != null, ErrorResponseEnum.DATA_MODIFY_ERROR, "id不能为空");
        AccountConfigPo accountConfigPo = AccountConvert.INSTANCE.convertAccountConfig(accountConfig);
        updateWithOptimisticLock(accountConfigPo);
    }

    @Override
    public AccountConfigDO findAccountConfig(String accountType) {
        Condition<AccountConfigPo> condition = new Condition<>(AccountConfigPo.class);
        condition.and().andEqual(AccountConfigPo::getAccountType, accountType);
        return AccountConvert.INSTANCE.convertAccountConfigDomain(accountConfigMapper.findOne(condition));
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
