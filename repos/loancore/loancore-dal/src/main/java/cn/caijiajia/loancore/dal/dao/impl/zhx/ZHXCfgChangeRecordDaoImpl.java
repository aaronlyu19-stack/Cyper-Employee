package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ICfgChangeRecordDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgChangeRecordDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CfgChangeRecordConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCfgChangeRecordMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgChangeRecordPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 中禾信配置变更日志实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXCfgChangeRecordDaoImpl extends CommonBaseMapper<ZHXCfgChangeRecordMapper, CfgChangeRecordPo> implements ICfgChangeRecordDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(CfgChangeRecordDO cfgChangeRecordDO) {
        final CfgChangeRecordPo cfgChangeRecordPo = CfgChangeRecordConvert.INSTANCE.convertCfgChangeRecord(cfgChangeRecordDO);
        super.saveOrUpdate(cfgChangeRecordPo);
    }

    @Override
    public Optional<CfgChangeRecordDO> findByChangeNo(String changeNo) {
        Condition<CfgChangeRecordPo> condition = new Condition<>(CfgChangeRecordPo.class);
        condition.and()
                .andEqual(CfgChangeRecordPo::getChangeNo, changeNo)
        ;
        final List<CfgChangeRecordPo> cfgChangeRecordPoList = baseMapper.findAllByCondition(condition);
        final CfgChangeRecordPo cfgChangeRecordPo = super.findFirst(cfgChangeRecordPoList);
        return Optional.ofNullable(CfgChangeRecordConvert.INSTANCE.convertCfgChangeRecordDomain(cfgChangeRecordPo));
    }
}
