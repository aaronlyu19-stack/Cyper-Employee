package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ILoanCodeConfigDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanCodeConfigConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanCodeConfigMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCodeConfigPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 账务码配置存储层服务-中禾信实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXLoanCodeConfigDaoImpl extends CommonBaseMapper<ZHXLoanCodeConfigMapper, LoanCodeConfigPo> implements ILoanCodeConfigDao {


    @Override
    public List<LoanCodeConfigDO> queryLoanCodeConfig(int bizVersion) {
        final List<LoanCodeConfigPo> loanCodeConfigPoList = baseMapper.findAll();
        return LoanCodeConfigConvert.INSTANCE.convertLoanCodeConfigDomainList(loanCodeConfigPoList);
    }

    @Override
    public void save(List<LoanCodeConfigDO> loanCodeConfigList) {
        final List<LoanCodeConfigPo> loanCodeConfigPoList = LoanCodeConfigConvert.INSTANCE.convertLoanCodeConfigList(loanCodeConfigList);
        super.saveOrUpdate(loanCodeConfigPoList);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
