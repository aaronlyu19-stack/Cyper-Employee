package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ICfgProductLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CfgProductLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCfgProductLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgProductLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

/**
 * 中禾信产品配置日志实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXCfgProductLogDaoImpl extends CommonBaseMapper<ZHXCfgProductLogMapper, CfgProductLogPo> implements ICfgProductLogDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(CfgProductLogDO cfgProductLogDO) {
        final CfgProductLogPo cfgProductLogPo = CfgProductLogConvert.INSTANCE.convertCfgProductLog(cfgProductLogDO);
        super.saveOrUpdate(cfgProductLogPo);
    }
}
