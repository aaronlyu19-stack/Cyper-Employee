package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loancore.dal.dao.ILoanRepayFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanRepayFileConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanRepayFileMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanRepayDetailFilePo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanRepayFilePo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import com.google.common.collect.Lists;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信还款文件存储层实现
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXLoanRepayFileDaoImpl extends CommonBaseMapper<ZHXLoanRepayFileMapper, LoanRepayFilePo> implements ILoanRepayFileDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<LoanRepayFileDO> loanRepayFileDOList) {
        if (CollectionUtils.isEmpty(loanRepayFileDOList)){
            return;
        }
        final List<LoanRepayFilePo> loanRepayFilePoList = LoanRepayFileConvert.INSTANCE.convertLoanRepayFilePoList(loanRepayFileDOList);
        super.saveOrUpdate(loanRepayFilePoList);
    }

    @Override
    public List<LoanRepayFileDO> findAllByCondition(String batchNo, List<String> repaySerialNoList, List<String> uidList) {
        Condition<LoanRepayFilePo> condition = new Condition<>(LoanRepayFilePo.class);
        condition.and()
                .andEqual(LoanRepayFilePo::getBatchNo, batchNo)
                .andIn(LoanRepayFilePo::getRepaySerialNo, repaySerialNoList)
                .andIn(LoanRepayFilePo::getUid, uidList)
        ;
        List<LoanRepayFilePo> loanRepayFilePoList = baseMapper.findAllByCondition(condition);
        return LoanRepayFileConvert.INSTANCE.convertLoanRepayFileDOList(loanRepayFilePoList);
    }

    @Override
    public List<LoanRepayFileDO> findAllByUid(String batchNo, String uid) {
        Condition<LoanRepayFilePo> condition = new Condition<>(LoanRepayFilePo.class);
        condition.and()
                .andEqual(LoanRepayFilePo::getBatchNo, batchNo)
                .andEqual(LoanRepayFilePo::getUid, uid)
                .andIn(LoanRepayFilePo::getHandleStatus, Lists.newArrayList(FileTaskStatusEnum.INIT, FileTaskStatusEnum.FAIL));
        List<LoanRepayFilePo> loanRepayFilePoList = baseMapper.findAllByCondition(condition);
        return LoanRepayFileConvert.INSTANCE.convertLoanRepayFileDOList(loanRepayFilePoList);
    }


    @Override
    public LoanRepayFileDO findById(Long id, String uid) {
        Condition<LoanRepayFilePo> condition = new Condition<>(LoanRepayFilePo.class);
        condition.and()
                .andEqual(LoanRepayFilePo::getId, id)
                .andEqual(LoanRepayFilePo::getUid, uid)
        ;
        LoanRepayFilePo repayFilePo = baseMapper.findOne(condition);
        return LoanRepayFileConvert.INSTANCE.convertLoanRepayFileDO(repayFilePo);
    }

    @Override
    public List<Long> findIdsByBatchNo(String batchNo, Integer limitSize) {
        Condition<LoanRepayFilePo> condition = new Condition<>(LoanRepayFilePo.class);
        condition.and()
                .andEqual(LoanRepayFilePo::getBatchNo, batchNo);
        Hints<LoanRepayFilePo> hints = new Hints<LoanRepayFilePo>().limit(limitSize);

        List<LoanRepayFilePo> repayFilePos = baseMapper.findAllByConditionHints(condition, hints);
        return ClsCollectionUtil.extractToList(
                repayFilePos,
                LoanRepayFilePo::getId
        );
    }

    @Override
    public void updateStatusAndMsg(Long id,
                                   String uid,
                                   String handleStatus,
                                   String errorMsg) {
        Condition<LoanRepayFilePo> condition = new Condition<>(LoanRepayFilePo.class);
        condition.and()
                .andEqual(LoanRepayFilePo::getId, id)
                .andEqual(LoanRepayFilePo::getUid, uid)
        ;
        LoanRepayFilePo repayFilePo = new LoanRepayFilePo();
        repayFilePo.setHandleStatus(handleStatus);
        repayFilePo.setErrorMsg(errorMsg);
        baseMapper.update(repayFilePo, condition);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo) {
        Condition<LoanRepayFilePo> condition = new Condition<>(LoanRepayFilePo.class);
        condition.and()
                .andEqual(LoanRepayFilePo::getBatchNo, batchNo);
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
