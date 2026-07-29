package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqFundDao;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LedgerFundConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLedgerSeqFundMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLedgerSeqFundPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信资金借据台账序列存储层实现
 *
 * @author zfl
 * @date 2025/3/19 20:56
 */
@Component
public class ZHXLedgerSeqFundDaoImpl extends CommonBaseMapper<ZHXClsLedgerSeqFundMapper, ClsLedgerSeqFundPo> implements ILedgerSeqFundDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(LedgerSeqFundDO ledgerSeqFund) {
        final ClsLedgerSeqFundPo clsLedgerSeqFundPo = LedgerFundConvert.INSTANCE.convertClsLedgerSeqFund(ledgerSeqFund);
        super.saveOrUpdate(clsLedgerSeqFundPo);
    }

    @Override
    public void saveAll(List<LedgerSeqFundDO> ledgerSeqFundList) {
        final List<ClsLedgerSeqFundPo> clsLedgerSeqFundPoList = LedgerFundConvert.INSTANCE.convertClsLedgerSeqFundList(ledgerSeqFundList);
        super.saveOrUpdate(clsLedgerSeqFundPoList);
    }

    @Override
    public List<LedgerSeqFundDO> findLedgerSeqFundList(String uid) {
        Condition<ClsLedgerSeqFundPo> condition = new Condition<>(ClsLedgerSeqFundPo.class);
        condition.and()
                .andEqual(ClsLedgerSeqFundPo::getUid, uid)
        ;
        final List<ClsLedgerSeqFundPo> clsLedgerSeqFundPoList = baseMapper.findAllByCondition(condition);
        return LedgerFundConvert.INSTANCE.convertClsLedgerSeqFundDomainList(clsLedgerSeqFundPoList);
    }

    @Override
    public LedgerSeqFundDO findLedgerSeqFund(String uid, String billNo) {
        Condition<ClsLedgerSeqFundPo> condition = new Condition<>(ClsLedgerSeqFundPo.class);
        condition.and()
                .andEqual(ClsLedgerSeqFundPo::getUid, uid)
                .andEqual(ClsLedgerSeqFundPo::getBillNo, billNo)
        ;
        final List<ClsLedgerSeqFundPo> clsLedgerSeqFundPoList = baseMapper.findAllByCondition(condition);
        final ClsLedgerSeqFundPo ledgerSeqFundPo = super.findFirst(clsLedgerSeqFundPoList);
        return LedgerFundConvert.INSTANCE.convertClsLedgerSeqFundDomain(ledgerSeqFundPo);
    }

    @Override
    public List<LedgerSeqFundDO> findLedgerSeqFund(String uid, List<String> billNos) {
        Condition<ClsLedgerSeqFundPo> condition = new Condition<>(ClsLedgerSeqFundPo.class);
        condition.and()
                .andEqual(ClsLedgerSeqFundPo::getUid, uid)
                .andIn(ClsLedgerSeqFundPo::getBillNo, billNos)
        ;
        final List<ClsLedgerSeqFundPo> clsLedgerSeqFundPoList = baseMapper.findAllByCondition(condition);
        return LedgerFundConvert.INSTANCE.convertClsLedgerSeqFundDomainList(clsLedgerSeqFundPoList);
    }
}
