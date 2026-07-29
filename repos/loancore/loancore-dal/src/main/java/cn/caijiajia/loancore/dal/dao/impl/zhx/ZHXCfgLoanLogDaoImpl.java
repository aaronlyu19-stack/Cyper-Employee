package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ICfgLoanLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CfgLoanLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCfgLoanLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CfgLoanLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

/**
 * 中禾信账务配置日志实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXCfgLoanLogDaoImpl extends CommonBaseMapper<ZHXCfgLoanLogMapper, CfgLoanLogPo> implements ICfgLoanLogDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(CfgLoanLogDO cfgLoanLogDO) {
        final CfgLoanLogPo cfgLoanLogPo = CfgLoanLogConvert.INSTANCE.convertCfgLoanLog(cfgLoanLogDO);
        super.saveOrUpdate(cfgLoanLogPo);
    }
}
