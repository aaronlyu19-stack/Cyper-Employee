package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loancore.dal.dao.ILoanCompensateDetailFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateDetailFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanCompensateDetailFileConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanCompensateDetailFileMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCompensateDetailFilePo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信代偿明细文件存储层实现
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXLoanCompensateDetailFileDaoImpl extends CommonBaseMapper<ZHXLoanCompensateDetailFileMapper, LoanCompensateDetailFilePo> implements ILoanCompensateDetailFileDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<LoanCompensateDetailFileDO> loanCompensateDetailDOList) {
        final List<LoanCompensateDetailFilePo> loanCompensateDetailFilePoList = LoanCompensateDetailFileConvert.INSTANCE.convertLoanCompensateDetailFilePoList(loanCompensateDetailDOList);
        super.saveOrUpdate(loanCompensateDetailFilePoList);
    }

    @Override
    public Long countByCondition(String batchNo) {
        Condition<LoanCompensateDetailFilePo> condition = new Condition<>(LoanCompensateDetailFilePo.class);
        condition.and()
                .andEqual(LoanCompensateDetailFilePo::getBatchNo, batchNo);
        return baseMapper.countByCondition(condition);
    }

    @Override
    public List<LoanCompensateDetailFileDO> findAllByCondition(String batchNo) {
        Condition<LoanCompensateDetailFilePo> condition = new Condition<>(LoanCompensateDetailFilePo.class);
        condition.and()
                .andEqual(LoanCompensateDetailFilePo::getBatchNo, batchNo);
        List<LoanCompensateDetailFilePo> loanCompensateDetailFilePoList = baseMapper.findAllByCondition(condition);
        return LoanCompensateDetailFileConvert.INSTANCE.convertLoanCompensateDetailFileDoList(loanCompensateDetailFilePoList);
    }

    @Override
    public List<LoanCompensateDetailFileDO> findAllByCondition(String batchNo,
                                                      String bizKey,
                                                      String uid) {
        Condition<LoanCompensateDetailFilePo> condition = new Condition<>(LoanCompensateDetailFilePo.class);
        condition.and()
                .andEqual(LoanCompensateDetailFilePo::getBatchNo, batchNo)
                .andEqual(LoanCompensateDetailFilePo::getBizKey, bizKey)
                .andEqual(LoanCompensateDetailFilePo::getUid, uid)
        ;
        List<LoanCompensateDetailFilePo> loanCompensateDetailFilePoList = baseMapper.findAllByCondition(condition);
        return LoanCompensateDetailFileConvert.INSTANCE.convertLoanCompensateDetailFileDoList(loanCompensateDetailFilePoList);
    }

    @Override
    public List<Long> findIdsByBatchNo(String batchNo, Integer limitSize) {
        Condition<LoanCompensateDetailFileDO> condition = new Condition<>(LoanCompensateDetailFileDO.class);
        condition.and()
                .andEqual(LoanCompensateDetailFileDO::getBatchNo, batchNo);
        Hints<LoanCompensateDetailFileDO> hints = new Hints<LoanCompensateDetailFileDO>().limit(limitSize);

        List<LoanCompensateDetailFilePo> repayDetailFilePos = baseMapper.findAllByConditionHints(condition, hints);
        return ClsCollectionUtil.extractToList(
                repayDetailFilePos,
                LoanCompensateDetailFilePo::getId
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
        Condition<LoanCompensateDetailFilePo> condition = new Condition<>(LoanCompensateDetailFilePo.class);
        condition.and()
                .andEqual(LoanCompensateDetailFilePo::getBatchNo, batchNo);
        baseMapper.delete(condition);
    }
}
