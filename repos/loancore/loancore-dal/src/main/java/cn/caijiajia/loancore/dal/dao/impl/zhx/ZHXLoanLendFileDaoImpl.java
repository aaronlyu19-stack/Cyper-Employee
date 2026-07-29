package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loancore.dal.dao.ILoanLendFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanLendFileConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanLendFileMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanLendFilePo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanTermFilePo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信借款文件存储层实现
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXLoanLendFileDaoImpl extends CommonBaseMapper<ZHXLoanLendFileMapper, LoanLendFilePo> implements ILoanLendFileDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<LoanLendFileDO> loanLendFileDOList) {
        if (CollectionUtils.isEmpty(loanLendFileDOList)){
            return;
        }
        final List<LoanLendFilePo> loanLendFilePos = LoanLendFileConvert.INSTANCE.convertLoanLendFilePoList(loanLendFileDOList);
        super.saveOrUpdate(loanLendFilePos);
    }

    @Override
    public Long countByCondition(String batchNo) {
        Condition<LoanLendFilePo> condition = new Condition<>(LoanLendFilePo.class);
        condition.and()
                .andEqual(LoanLendFilePo::getBatchNo, batchNo);
        return baseMapper.countByCondition(condition);
    }

    @Override
    public List<LoanLendFileDO> findAllByCondition(String batchNo) {
        Condition<LoanLendFilePo> condition = new Condition<>(LoanLendFilePo.class);
        condition.and()
                .andEqual(LoanLendFilePo::getBatchNo, batchNo);
        List<LoanLendFilePo> lendFilePos = baseMapper.findAllByCondition(condition);
        return LoanLendFileConvert.INSTANCE.convertLoanLendFileDOList(lendFilePos);
    }

    @Override
    public List<LoanLendFileDO> findAllByCondition(String batchNo,
                                                   List<String> billNoList,
                                                   List<String> uidList) {
        Condition<LoanLendFilePo> condition = new Condition<>(LoanLendFilePo.class);
        condition.and()
                .andEqual(LoanLendFilePo::getBatchNo, batchNo)
                .andIn(LoanLendFilePo::getBillNo, billNoList)
                .andIn(LoanLendFilePo::getUid, uidList)
        ;
        List<LoanLendFilePo> lendFilePos = baseMapper.findAllByCondition(condition);
        return LoanLendFileConvert.INSTANCE.convertLoanLendFileDOList(lendFilePos);
    }

    @Override
    public LoanLendFileDO findById(Long id, String uid) {
        Condition<LoanLendFilePo> condition = new Condition<>(LoanLendFilePo.class);
        condition.and()
                .andEqual(LoanLendFilePo::getId, id)
                .andEqual(LoanLendFilePo::getUid, uid)
        ;
        LoanLendFilePo lendFilePo = baseMapper.findOne(condition);
        return LoanLendFileConvert.INSTANCE.convertLoanLendFileDO(lendFilePo);
    }

    @Override
    public List<Long> findIdsByBatchNo(String batchNo, Integer limitSize) {
        Condition<LoanLendFilePo> condition = new Condition<>(LoanLendFilePo.class);
        condition.and()
                .andEqual(LoanLendFilePo::getBatchNo, batchNo);
        Hints<LoanTermFilePo> hints = new Hints<LoanTermFilePo>().limit(limitSize);

        List<LoanLendFilePo> lendFilePos = baseMapper.findAllByConditionHints(condition, hints);
        return ClsCollectionUtil.extractToList(
                lendFilePos,
                LoanLendFilePo::getId
        );
    }

    @Override
    public void deleteAllByBatchNo(String batchNo) {
        Condition<LoanLendFilePo> condition = new Condition<>(LoanLendFilePo.class);
        condition.and()
                .andEqual(LoanLendFilePo::getBatchNo, batchNo);
        baseMapper.delete(condition);
    }

    @Override
    public void deleteAllByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)){
            return;
        }
        super.deleteByPrimaryKeys(ids);
    }
}
