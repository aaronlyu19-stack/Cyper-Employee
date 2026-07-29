package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loancore.dal.dao.ILoanCompensateFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanCompensateFileConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanCompensateFileMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCompensateFilePo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信代偿文件存储层实现
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXLoanCompensateFileDaoImpl extends CommonBaseMapper<ZHXLoanCompensateFileMapper, LoanCompensateFilePo> implements ILoanCompensateFileDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<LoanCompensateFileDO> loanCompensateFileDOList) {
        if (CollectionUtils.isEmpty(loanCompensateFileDOList)) {
            return;
        }
        final List<LoanCompensateFilePo> loanCompensateFilePoList = LoanCompensateFileConvert.INSTANCE.convertLoanCompensateFilePoList(loanCompensateFileDOList);
        super.saveOrUpdate(loanCompensateFilePoList);
    }

    @Override
    public List<LoanCompensateFileDO> findAllByCondition(String batchNo, List<String> bizKeys, List<String> uidList) {
        Condition<LoanCompensateFilePo> condition = new Condition<>(LoanCompensateFilePo.class);
        condition.and()
                .andEqual(LoanCompensateFilePo::getBatchNo, batchNo)
                .andIn(LoanCompensateFilePo::getBizKey, bizKeys)
                .andIn(LoanCompensateFilePo::getUid, uidList)
        ;
        List<LoanCompensateFilePo> loanCompensateFilePoList = baseMapper.findAllByCondition(condition);
        return LoanCompensateFileConvert.INSTANCE.convertLoanCompensateFileDOList(loanCompensateFilePoList);
    }

    @Override
    public LoanCompensateFileDO findById(Long id, String uid) {
        Condition<LoanCompensateFilePo> condition = new Condition<>(LoanCompensateFilePo.class);
        condition.and()
                .andEqual(LoanCompensateFilePo::getId, id)
                .andEqual(LoanCompensateFilePo::getUid, uid)
        ;
        LoanCompensateFilePo repayFilePo = baseMapper.findOne(condition);
        return LoanCompensateFileConvert.INSTANCE.convertLoanCompensateFileDO(repayFilePo);
    }

    @Override
    public List<LoanCompensateFileDO> findByBillNo(String billNo, String uid, List<String> handleStatus) {
        Condition<LoanCompensateFilePo> condition = new Condition<>(LoanCompensateFilePo.class);
        QueryCondition<LoanCompensateFilePo> and = condition.and();
        and.andEqual(LoanCompensateFilePo::getBillNo, billNo)
                .andEqual(LoanCompensateFilePo::getUid, uid);
        if (CollectionUtils.isNotEmpty(handleStatus)) {
            and.andIn(LoanCompensateFilePo::getHandleStatus, handleStatus);
        }

        ;
        List<LoanCompensateFilePo> compensateFilePos = baseMapper.findAllByCondition(condition);
        return LoanCompensateFileConvert.INSTANCE.convertLoanCompensateFileDOList(compensateFilePos);
    }

    @Override
    public void updateStatusAndMsg(Long id,
                                   String uid,
                                   String handleStatus,
                                   String errorMsg) {
        Condition<LoanCompensateFilePo> condition = new Condition<>(LoanCompensateFilePo.class);
        condition.and()
                .andEqual(LoanCompensateFilePo::getId, id)
                .andEqual(LoanCompensateFilePo::getUid, uid)
        ;
        LoanCompensateFilePo repayFilePo = new LoanCompensateFilePo();
        repayFilePo.setHandleStatus(handleStatus);
        repayFilePo.setErrorMsg(errorMsg);
        baseMapper.update(repayFilePo, condition);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo) {
        Condition<LoanCompensateFilePo> condition = new Condition<>(LoanCompensateFilePo.class);
        condition.and()
                .andEqual(LoanCompensateFilePo::getBatchNo, batchNo);
        baseMapper.delete(condition);
    }

    @Override
    public List<Long> findIdsByBatchNo(String batchNo, Integer limitSize) {
        Condition<LoanCompensateFilePo> condition = new Condition<>(LoanCompensateFilePo.class);
        condition.and()
                .andEqual(LoanCompensateFilePo::getBatchNo, batchNo);
        Hints<LoanCompensateFilePo> hints = new Hints<LoanCompensateFilePo>().limit(limitSize);

        List<LoanCompensateFilePo> loanCompensateFilePos = baseMapper.findAllByConditionHints(condition, hints);
        return ClsCollectionUtil.extractToList(
                loanCompensateFilePos,
                LoanCompensateFilePo::getId
        );
    }

    @Override
    public void deleteAllByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)){
            return;
        }
        super.deleteByPrimaryKeys(ids);
    }
}
