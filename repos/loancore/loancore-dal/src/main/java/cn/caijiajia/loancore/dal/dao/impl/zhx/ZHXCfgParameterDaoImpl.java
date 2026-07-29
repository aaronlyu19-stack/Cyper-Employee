package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ICfgParameterDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CfgParameterConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCfgParameterMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgParameterPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 中禾信参数片实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXCfgParameterDaoImpl extends CommonBaseMapper<ZHXCfgParameterMapper, CfgParameterPo> implements ICfgParameterDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(CfgParameterDO cfgParameterDO) {
        final CfgParameterPo cfgParameterPo = CfgParameterConvert.INSTANCE.convertCfgParameter(cfgParameterDO);
        super.saveOrUpdate(cfgParameterPo);
    }

    @Override
    public Optional<CfgParameterDO> findByParameterNo(String parameterNo) {
        Condition<CfgParameterPo> condition = new Condition<>(CfgParameterPo.class);
        condition.and()
                .andEqual(CfgParameterPo::getParameterNo, parameterNo)
        ;
        final List<CfgParameterPo> cfgParameterPoList = baseMapper.findAllByCondition(condition);
        final CfgParameterPo cfgParameterPo = super.findFirst(cfgParameterPoList);
        return Optional.ofNullable(CfgParameterConvert.INSTANCE.convertCfgParameterDomain(cfgParameterPo));
    }
}
