package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.IAccountMappingDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountMappingDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.AccountConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXAccountMappingMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.AccountMappingPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/8 16:14
 */
@Component
public class ZHXAccountMappingDaoImpl extends CommonBaseMapper<ZHXAccountMappingMapper, AccountMappingPo> implements IAccountMappingDao {

    @Autowired
    private ZHXAccountMappingMapper zhxAccountMappingMapper;


    @Override
    public void save(AccountMappingDO accountMapping) {
        if (Objects.isNull(accountMapping)) {
            return;
        }
        super.saveOrUpdate(AccountConvert.INSTANCE.convertAccountMapping(accountMapping));
    }

    @Override
    public void update(AccountMappingDO accountMapping) {
        final Long id = accountMapping.getId();
        ExceptionUtils.checkArgument(id != null, ErrorResponseEnum.DATA_MODIFY_ERROR, "id不能为空");
        AccountMappingPo accountMappingPo = AccountConvert.INSTANCE.convertAccountMapping(accountMapping);
        updateWithOptimisticLock(accountMappingPo);
    }

    @Override
    public void update(List<AccountMappingDO> accountMappingList) {
        if (CollectionUtils.isEmpty(accountMappingList)) {
            return;
        }
        accountMappingList.forEach(accountMapping -> {
            final Long id = accountMapping.getId();
            ExceptionUtils.checkArgument(id != null, ErrorResponseEnum.DATA_MODIFY_ERROR, "id不能为空");
        });

        List<AccountMappingPo> accountMappingPos = AccountConvert.INSTANCE.convertAccountMapping(accountMappingList);
        updateWithOptimisticLock(accountMappingPos);
    }

    @Override
    public void save(List<AccountMappingDO> accountMappingList) {
        if (CollectionUtils.isEmpty(accountMappingList)) {
            return;
        }
        List<AccountMappingPo> accountMappingPos = AccountConvert.INSTANCE.convertAccountMapping(accountMappingList);
        batchInsert(accountMappingPos);
    }

    @Override
    public AccountMappingDO findAccountMapping(String productCd, String assetId, String channel) {
        Condition<AccountMappingPo> condition = new Condition<>(AccountMappingPo.class);
        QueryCondition<AccountMappingPo> and = condition.and();
        and.andEqual(AccountMappingPo::getProductCd, productCd);
        and.andEqual(AccountMappingPo::getAssetId, assetId);
        and.andEqual(AccountMappingPo::getChannel, channel);
        List<AccountMappingPo> accountMappingPos = zhxAccountMappingMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(accountMappingPos)) {
            return null;
        }
        ExceptionUtils.checkArgument(accountMappingPos.size() == 1, "账户映射查询数量>1");
        return AccountConvert.INSTANCE.convertAccountMappingDomain(accountMappingPos.get(0));
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
