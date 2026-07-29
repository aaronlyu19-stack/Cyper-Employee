package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ICfgParameterLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CfgParameterLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCfgParameterLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgParameterLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

/**
 * 中禾信参数片配置日志实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXCfgParameterLogDaoImpl extends CommonBaseMapper<ZHXCfgParameterLogMapper, CfgParameterLogPo> implements ICfgParameterLogDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(CfgParameterLogDO cfgParameterLogDO) {
        final CfgParameterLogPo cfgParameterLogPo = CfgParameterLogConvert.INSTANCE.convertCfgParameterLog(cfgParameterLogDO);
        super.saveOrUpdate(cfgParameterLogPo);
    }
}
