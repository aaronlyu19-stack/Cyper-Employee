package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ILoanExtDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanExtDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLoanExtMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanExtPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 中禾信资金代账务码实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXLoanExtDaoImpl extends CommonBaseMapper<ZHXClsLoanExtMapper, ClsLoanExtPo> implements ILoanExtDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }


    @Override
    public void save(LoanExtDO loanExt) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-save");
    }

    @Override
    public void saveAll(List<LoanExtDO> loanExtList) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-saveAll");
    }

    @Override
    public List<LoanExtDO> findLoanExtList(String uid) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-findLoanExtList");
    }

    @Override
    public LoanExtDO findLoanExt(String uid, String billNo) {
        return null;
    }

    @Override
    public List<LoanExtDO> findAll(String uid, List<String> billNoList) {
        // 暂不支持
        return Collections.emptyList();
    }
}
