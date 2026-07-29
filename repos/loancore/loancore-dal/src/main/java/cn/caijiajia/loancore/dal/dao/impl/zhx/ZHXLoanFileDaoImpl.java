package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loancore.dal.dao.ILoanFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanFileConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanFileMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanFilePo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanTermFilePo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信账务文件存储层实现
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXLoanFileDaoImpl extends CommonBaseMapper<ZHXLoanFileMapper, LoanFilePo> implements ILoanFileDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<LoanFileDO> loanFileDOList) {
        if (CollectionUtils.isEmpty(loanFileDOList)){
            return;
        }
        final List<LoanFilePo> loanFilePoList = LoanFileConvert.INSTANCE.convertLoanFilePoList(loanFileDOList);
        super.saveOrUpdate(loanFilePoList);
    }

    @Override
    public Long countByCondition(String batchNo) {
        Condition<LoanFilePo> condition = new Condition<>(LoanFilePo.class);
        condition.and()
                .andEqual(LoanFilePo::getBatchNo, batchNo);
        return baseMapper.countByCondition(condition);
    }

    @Override
    public List<LoanFileDO> findAllByCondition(String batchNo, List<String> billNoList, List<String> uidList) {
        Condition<LoanFilePo> condition = new Condition<>(LoanFilePo.class);
        condition.and()
                .andEqual(LoanFilePo::getBatchNo, batchNo)
                .andIn(LoanFilePo::getBillNo, billNoList)
                .andIn(LoanFilePo::getUid, uidList)
        ;
        List<LoanFilePo> loanRepayPlanFilePos = baseMapper.findAllByCondition(condition);
        return LoanFileConvert.INSTANCE.convertLoanFileDOList(loanRepayPlanFilePos);
    }

    @Override
    public LoanFileDO findById(Long id, String uid) {
        Condition<LoanFilePo> condition = new Condition<>(LoanFilePo.class);
        condition.and()
                .andEqual(LoanFilePo::getId, id)
                .andEqual(LoanFilePo::getUid, uid)
        ;
        LoanFilePo loanFilePo = baseMapper.findOne(condition);
        return LoanFileConvert.INSTANCE.convertLoanFileDO(loanFilePo);
    }

    @Override
    public List<Long> findIdsByBatchNo(String batchNo, Integer limitSize) {
        Condition<LoanFilePo> condition = new Condition<>(LoanFilePo.class);
        condition.and()
                .andEqual(LoanFilePo::getBatchNo, batchNo);
        Hints<LoanFilePo> hints = new Hints<LoanFilePo>().limit(limitSize);

        List<LoanFilePo> loanFilePos = baseMapper.findAllByConditionHints(condition, hints);
        return ClsCollectionUtil.extractToList(
                loanFilePos,
                LoanFilePo::getId
        );
    }

    @Override
    public void updateStatusAndMsg(Long id,
                                   String uid,
                                   String handleStatus,
                                   String errorMsg) {
        Condition<LoanFilePo> condition = new Condition<>(LoanFilePo.class);
        condition.and()
                .andEqual(LoanFilePo::getId, id)
                .andEqual(LoanFilePo::getUid, uid)
        ;
        LoanFilePo loanFilePo = new LoanFilePo();
        loanFilePo.setHandleStatus(handleStatus);
        loanFilePo.setErrorMsg(errorMsg);
        baseMapper.update(loanFilePo, condition);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo) {
        Condition<LoanFilePo> condition = new Condition<>(LoanFilePo.class);
        condition.and()
                .andEqual(LoanFilePo::getBatchNo, batchNo);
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
