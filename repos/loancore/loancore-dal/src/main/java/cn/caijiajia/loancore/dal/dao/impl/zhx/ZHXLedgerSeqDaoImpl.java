package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LedgerConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLedgerSeqMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLedgerSeqPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zfl
 * @date 2025/3/19 20:56
 */
@Component
public class ZHXLedgerSeqDaoImpl extends CommonBaseMapper<ZHXClsLedgerSeqMapper, ClsLedgerSeqPo> implements ILedgerSeqDao {

    @Override
    public void save(LedgerSeqDO ledgerSeq) {
        saveOrUpdate(LedgerConvert.INSTANCE.convertClsLedgerSeq(ledgerSeq));
    }

    @Override
    public List<LedgerSeqDO> findLedgerSeqList(String uid) {
        Condition<ClsLedgerSeqPo> condition = new Condition<>(ClsLedgerSeqPo.class);
        condition.and()
                .andEqual(ClsLedgerSeqPo::getUid, uid)
        ;
        final List<ClsLedgerSeqPo> clsLedgerSeqPos = baseMapper.findAllByCondition(condition);
        return LedgerConvert.INSTANCE.convertClsLedgerSeqDomain(clsLedgerSeqPos);
    }

    @Override
    public LedgerSeqDO findLedgerSeq(String uid, String billNo) {
        Condition<ClsLedgerSeqPo> condition = new Condition<>(ClsLedgerSeqPo.class);
        condition.and()
                .andEqual(ClsLedgerSeqPo::getUid, uid)
                .andEqual(ClsLedgerSeqPo::getBillNo, billNo)
        ;
        final List<ClsLedgerSeqPo> clsLedgerSeqPos = baseMapper.findAllByCondition(condition);
        final ClsLedgerSeqPo clsLedgerSeqPo = super.findFirst(clsLedgerSeqPos);
        return LedgerConvert.INSTANCE.convertClsLedgerSeqDomain(clsLedgerSeqPo);
    }

    @Override
    public List<LedgerSeqDO> findLedgerSeq(String uid, List<String> billNos) {
        Condition<ClsLedgerSeqPo> condition = new Condition<>(ClsLedgerSeqPo.class);
        condition.and()
                .andEqual(ClsLedgerSeqPo::getUid, uid)
                .andIn(ClsLedgerSeqPo::getBillNo, billNos)
        ;
        final List<ClsLedgerSeqPo> clsLedgerSeqPos = baseMapper.findAllByCondition(condition);
        return LedgerConvert.INSTANCE.convertClsLedgerSeqDomain(clsLedgerSeqPos);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
