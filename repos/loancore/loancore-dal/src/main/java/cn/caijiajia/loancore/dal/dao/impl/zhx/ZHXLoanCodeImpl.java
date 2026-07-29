package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanCodeConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanCodeMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCodePo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 账务码存储层服务-中禾信实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXLoanCodeImpl extends CommonBaseMapper<ZHXLoanCodeMapper, LoanCodePo> implements ILoanCodeDao {

    @Autowired
    private ZHXLoanCodeConfigDaoImpl zhxLoanCodeConfigDao;

    @Override
    public List<LoanCodeConfigDO> queryLoanCodeConfig(int bizVersion) {
        return zhxLoanCodeConfigDao.queryLoanCodeConfig(bizVersion);
    }

    @Override
    public void save(List<LoanCodeConfigDO> loanCodeConfigList) {
        zhxLoanCodeConfigDao.save(loanCodeConfigList);
    }

    @Override
    public void saveLoanCode(List<LoanCodeDO> loanCodeList) {
        final List<LoanCodePo> loanCodePoList = LoanCodeConvert.INSTANCE.convertLoanCodeList(loanCodeList);
        super.saveOrUpdate(loanCodePoList);
    }

    @Override
    public List<LoanCodeDO> findByUid(String uid) {
        Condition<LoanCodePo> condition = new Condition<>(LoanCodePo.class);
        condition.and()
                .andEqual(LoanCodePo::getUid, uid);
        final List<LoanCodePo> clsLedgerSeqPos = baseMapper.findAllByCondition(condition);
        return LoanCodeConvert.INSTANCE.convertLoanCodeDomainList(clsLedgerSeqPos);
    }

    @Override
    public List<LoanCodeDO> findByUidBizSerial(String uid, String bizSerial) {
        Condition<LoanCodePo> condition = new Condition<>(LoanCodePo.class);
        condition.and()
                .andEqual(LoanCodePo::getUid, uid)
                .andEqual(LoanCodePo::getBizSerial, bizSerial);
        final List<LoanCodePo> clsLedgerSeqPos = baseMapper.findAllByCondition(condition);
        return LoanCodeConvert.INSTANCE.convertLoanCodeDomainList(clsLedgerSeqPos);
    }

    @Override
    public List<LoanCodeDO> findByUidAndBizSerialAndLoanCode(String uid, String bizSerial, String loanCode) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
