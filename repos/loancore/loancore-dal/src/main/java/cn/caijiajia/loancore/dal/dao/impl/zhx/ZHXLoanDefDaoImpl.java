package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ILoanDefDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDefDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLoanDefMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanDefPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 中禾信借据定义账务码实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXLoanDefDaoImpl extends CommonBaseMapper<ZHXClsLoanDefMapper, ClsLoanDefPo> implements ILoanDefDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(LoanDefDO loanDef) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-save");
    }

    @Override
    public List<LoanDefDO> findLoanDefList(String uid) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-findLoanDefList");
    }

    @Override
    public LoanDefDO findLoanDef(String uid, String loanRegId) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-findLoanDef");
    }

    @Override
    public List<LoanDefDO> findAll(String uid, List<String> billNoList, List<String> loanRegIdList) {
        // 中禾信账务不支持
        return Collections.emptyList();
    }
}
