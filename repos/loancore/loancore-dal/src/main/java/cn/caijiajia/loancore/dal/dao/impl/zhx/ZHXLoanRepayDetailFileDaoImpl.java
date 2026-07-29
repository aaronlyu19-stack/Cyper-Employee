package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loancore.dal.dao.ILoanRepayDetailFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanRepayDetailFileConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanRepayDetailFileMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanRepayDetailFilePo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信还款明细文件存储层实现
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXLoanRepayDetailFileDaoImpl extends CommonBaseMapper<ZHXLoanRepayDetailFileMapper, LoanRepayDetailFilePo> implements ILoanRepayDetailFileDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<LoanRepayDetailDO> loanRepayDetailDOList) {
        final List<LoanRepayDetailFilePo> loanRepayDetailFilePoList = LoanRepayDetailFileConvert.INSTANCE.convertRepayDetailFilePoList(loanRepayDetailDOList);
        super.saveOrUpdate(loanRepayDetailFilePoList);
    }

    @Override
    public Long countByCondition(String batchNo) {
        Condition<LoanRepayDetailFilePo> condition = new Condition<>(LoanRepayDetailFilePo.class);
        condition.and()
                .andEqual(LoanRepayDetailFilePo::getBatchNo, batchNo);
        return baseMapper.countByCondition(condition);
    }

    @Override
    public List<LoanRepayDetailDO> findAllByCondition(String batchNo) {
        Condition<LoanRepayDetailFilePo> condition = new Condition<>(LoanRepayDetailFilePo.class);
        condition.and()
                .andEqual(LoanRepayDetailFilePo::getBatchNo, batchNo);
        List<LoanRepayDetailFilePo> loanRepayDetailFilePoList = baseMapper.findAllByCondition(condition);
        return LoanRepayDetailFileConvert.INSTANCE.convertRepayDetailDOList(loanRepayDetailFilePoList);
    }

    @Override
    public List<LoanRepayDetailDO> findAllByCondition(String batchNo,
                                                      String repaySerialNo,
                                                      String uid) {
        Condition<LoanRepayDetailFilePo> condition = new Condition<>(LoanRepayDetailFilePo.class);
        condition.and()
                .andEqual(LoanRepayDetailFilePo::getBatchNo, batchNo)
                .andEqual(LoanRepayDetailFilePo::getRepaySerialNo, repaySerialNo)
                .andEqual(LoanRepayDetailFilePo::getUid, uid)
        ;
        List<LoanRepayDetailFilePo> loanRepayDetailFilePoList = baseMapper.findAllByCondition(condition);
        return LoanRepayDetailFileConvert.INSTANCE.convertRepayDetailDOList(loanRepayDetailFilePoList);
    }

    @Override
    public List<LoanRepayDetailDO> findAllByCondition(String batchNo,
                                                      List<String> repaySerialNos,
                                                      String uid) {
        Condition<LoanRepayDetailFilePo> condition = new Condition<>(LoanRepayDetailFilePo.class);
        condition.and()
                .andEqual(LoanRepayDetailFilePo::getBatchNo, batchNo)
                .andIn(LoanRepayDetailFilePo::getRepaySerialNo, repaySerialNos)
                .andEqual(LoanRepayDetailFilePo::getUid, uid);
        List<LoanRepayDetailFilePo> loanRepayDetailFilePoList = baseMapper.findAllByCondition(condition);
        return LoanRepayDetailFileConvert.INSTANCE.convertRepayDetailDOList(loanRepayDetailFilePoList);
    }

    @Override
    public List<Long> findIdsByBatchNo(String batchNo, Integer limitSize) {
        Condition<LoanRepayDetailDO> condition = new Condition<>(LoanRepayDetailDO.class);
        condition.and()
                .andEqual(LoanRepayDetailDO::getBatchNo, batchNo);
        Hints<LoanRepayDetailDO> hints = new Hints<LoanRepayDetailDO>().limit(limitSize);

        List<LoanRepayDetailFilePo> repayDetailFilePos = baseMapper.findAllByConditionHints(condition, hints);
        return ClsCollectionUtil.extractToList(
                repayDetailFilePos,
                LoanRepayDetailFilePo::getId
        );
    }

    @Override
    public void deleteAllByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)){
            return;
        }
        super.deleteByPrimaryKeys(ids);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo) {
        Condition<LoanRepayDetailFilePo> condition = new Condition<>(LoanRepayDetailFilePo.class);
        condition.and()
                .andEqual(LoanRepayDetailFilePo::getBatchNo, batchNo);
        baseMapper.delete(condition);
    }
}
