package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ILoanRegDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRegDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanRegEntity;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLoanRegMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanRegPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.data.domain.Page;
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
public class ZHXLoanRegDaoImpl extends CommonBaseMapper<ZHXClsLoanRegMapper, ClsLoanRegPo> implements ILoanRegDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(LoanRegDO loanRegDO) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-save");
    }

    @Override
    public List<LoanRegDO> findLoanRegList(String uid) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-findLoanRegList");
    }

    @Override
    public LoanRegDO findByExtBizOrderId(String uid, String extBizOrderId) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-findByExtBizOrderId");
    }

    @Override
    public void remove(LoanRegDO loanRegDO) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-remove");
    }

    @Override
    public LoanRegDO findAddByBillNo(String uid, String billNo) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-findAddByBillNo");
    }

    @Override
    public Page<ClsLoanRegEntity> findAll(String uid, List<String> billNos, List<String> statuses, String exBizOrderId, int page, int pageSize) {
        throw new UnsupportedOperationException("中禾信资金代账务不支持-findAll");
    }

    @Override
    public List<LoanRegDO> findAll(String uid, List<String> billNoList, List<String> exBizOrderIdList) {
        // 中禾信账务不支持
        return Collections.emptyList();
    }
}
