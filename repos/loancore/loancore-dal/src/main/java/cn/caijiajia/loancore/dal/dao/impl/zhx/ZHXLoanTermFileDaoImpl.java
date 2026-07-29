package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanTermFileConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanTermFileMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanTermFilePo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 中禾信还款分期计划文件存储层实现
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXLoanTermFileDaoImpl extends CommonBaseMapper<ZHXLoanTermFileMapper, LoanTermFilePo> implements ILoanTermFileDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
    @Override
    public void saveAll(List<LoanTermFileDO> loanRepayTermPlanFileDOList) {
        final List<LoanTermFilePo> loanRepayTermPlanFilePoList = LoanTermFileConvert.INSTANCE.convertLoanTermFilePoList(loanRepayTermPlanFileDOList);
        super.saveOrUpdate(loanRepayTermPlanFilePoList);
    }

    @Override
    public Long countByCondition(String batchNo) {
        Condition<LoanTermFilePo> condition = new Condition<>(LoanTermFilePo.class);
        condition.and()
                .andEqual(LoanTermFilePo::getBatchNo, batchNo);
        return baseMapper.countByCondition(condition);
    }

    @Override
    public List<LoanTermFileDO> findAllByCondition(String batchNo) {
        Condition<LoanTermFilePo> condition = new Condition<>(LoanTermFilePo.class);
        condition.and()
                .andEqual(LoanTermFilePo::getBatchNo, batchNo);
        List<LoanTermFilePo> loanTermFilePoList = baseMapper.findAllByCondition(condition);
        return LoanTermFileConvert.INSTANCE.convertLoanTermFileDOList(loanTermFilePoList);
    }

    @Override
    public List<LoanTermFileDO> findAllByCondition(String batchNo, String billNo, String uid) {
        Condition<LoanTermFilePo> condition = new Condition<>(LoanTermFilePo.class);
        condition.and()
                .andEqual(LoanTermFilePo::getBatchNo, batchNo)
                .andEqual(LoanTermFilePo::getBillNo, billNo)
                .andEqual(LoanTermFilePo::getUid, uid);

        List<LoanTermFilePo> loanTermFilePoList = baseMapper.findAllByCondition(condition);
        return LoanTermFileConvert.INSTANCE.convertLoanTermFileDOList(loanTermFilePoList);
    }

    @Override
    public List<LoanTermFileDO> findAllByCondition(String batchNo, List<String> billNo, String uid) {
        if(CollectionUtils.isEmpty(billNo)){
            return Collections.emptyList();
        }
        Condition<LoanTermFilePo> condition = new Condition<>(LoanTermFilePo.class);
        condition.and()
                .andEqual(LoanTermFilePo::getBatchNo, batchNo)
                .andIn(LoanTermFilePo::getBillNo, billNo)
                .andEqual(LoanTermFilePo::getUid, uid);

        List<LoanTermFilePo> loanTermFilePoList = baseMapper.findAllByCondition(condition);
        return LoanTermFileConvert.INSTANCE.convertLoanTermFileDOList(loanTermFilePoList);
    }

    @Override
    public List<Long> findIdsByBatchNo(String batchNo, Integer limitSize) {
        Condition<LoanTermFilePo> condition = new Condition<>(LoanTermFilePo.class);
        condition.and()
                .andEqual(LoanTermFilePo::getBatchNo, batchNo);
        Hints<LoanTermFilePo> hints = new Hints<LoanTermFilePo>().limit(limitSize);

        List<LoanTermFilePo> termFilePos = baseMapper.findAllByConditionHints(condition, hints);
        return ClsCollectionUtil.extractToList(
                termFilePos,
                LoanTermFilePo::getId
        );
    }

    @Override
    public void deleteAllByBatchNo(String batchNo) {
        Condition<LoanTermFilePo> condition = new Condition<>(LoanTermFilePo.class);
        condition.and()
                .andEqual(LoanTermFilePo::getBatchNo, batchNo);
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
