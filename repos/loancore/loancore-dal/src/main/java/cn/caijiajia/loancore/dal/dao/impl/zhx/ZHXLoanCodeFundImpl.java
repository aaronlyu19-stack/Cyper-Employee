package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ILoanCodeFundDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanCodeFundConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermFundLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanCodeFundMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundLogPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCodeFundPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信资金代账务码实现
 *
 * @author zfl
 * @date 2025/3/19 21:07
 */
@Component
public class ZHXLoanCodeFundImpl extends CommonBaseMapper<ZHXLoanCodeFundMapper, LoanCodeFundPo> implements ILoanCodeFundDao {
    @Autowired
    private ZHXLoanCodeFundMapper loanCodeFundMapper;
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<LoanCodeFundDO> loanCodeFundList) {
        final List<LoanCodeFundPo> loanCodeFundPoList = LoanCodeFundConvert.INSTANCE.convertLoanCodeFundList(loanCodeFundList);
        super.saveOrUpdate(loanCodeFundPoList);
    }

    @Override
    public List<LoanCodeFundDO> findByUid(String uid) {
        Condition<LoanCodeFundPo> condition = new Condition<>(LoanCodeFundPo.class);
        condition.and().andEqual(LoanCodeFundPo::getUid, uid);
        List<LoanCodeFundPo> orderFundPos = loanCodeFundMapper.findAllByCondition(condition);
        return LoanCodeFundConvert.INSTANCE.convertLoanCodeFundDomainList(orderFundPos);
    }

    @Override
    public List<LoanCodeFundDO> findByUid(String uid,String bizSerial) {
        Condition<LoanCodeFundPo> condition = new Condition<>(LoanCodeFundPo.class);
        condition.and().andEqual(LoanCodeFundPo::getUid, uid)
                .andEqual(LoanCodeFundPo::getBizSerial, bizSerial);
        List<LoanCodeFundPo> orderFundPos = loanCodeFundMapper.findAllByCondition(condition);
        return LoanCodeFundConvert.INSTANCE.convertLoanCodeFundDomainList(orderFundPos);
    }
}
