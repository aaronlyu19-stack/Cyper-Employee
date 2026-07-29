package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ILoanRechargeTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRechargeTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanRechargeTaskConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXLoanRechargeTaskMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanRechargeTaskPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信回灌文件任务存储层实现
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXLoanRechargeTaskDaoImpl extends CommonBaseMapper<ZHXLoanRechargeTaskMapper, LoanRechargeTaskPo> implements ILoanRechargeTaskDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<LoanRechargeTaskDO> fileTaskDOList) {
        if (CollectionUtils.isEmpty(fileTaskDOList)){
            return;
        }
        final List<LoanRechargeTaskPo> loanRechargeTaskPoList = LoanRechargeTaskConvert.INSTANCE.convertLoanRechargeFileTaskPoList(fileTaskDOList);
        super.saveOrUpdate(loanRechargeTaskPoList);
    }

    @Override
    public void updateHandleStatus(List<Long> taskIds, String handleStatus) {
        Condition<LoanRechargeTaskPo> condition = new Condition<>(LoanRechargeTaskPo.class);
        condition.and()
                .andIn(LoanRechargeTaskPo::getId, taskIds);

        LoanRechargeTaskPo loanRechargeTaskPo = new LoanRechargeTaskPo();
        loanRechargeTaskPo.setHandleStatus(handleStatus);
        baseMapper.update(loanRechargeTaskPo, condition);
    }

    @Override
    public void updateHandleStatus(String batchNo, String sourceStatus,  String targetStatus) {
        Condition<LoanRechargeTaskPo> condition = new Condition<>(LoanRechargeTaskPo.class);
        condition.and()
                .andEqual(LoanRechargeTaskPo::getBatchNo, batchNo)
                .andEqual(LoanRechargeTaskPo::getHandleStatus, sourceStatus);

        LoanRechargeTaskPo loanRechargeTaskPo = new LoanRechargeTaskPo();
        loanRechargeTaskPo.setHandleStatus(targetStatus);

        baseMapper.update(loanRechargeTaskPo, condition);
    }

    @Override
    public List<LoanRechargeTaskDO> findRechargeTaskList(String batchNo) {
        Condition<LoanRechargeTaskPo> condition = new Condition<>(LoanRechargeTaskPo.class);
        condition.and()
                .andEqual(LoanRechargeTaskPo::getBatchNo, batchNo);
        List<LoanRechargeTaskPo> loanRechargeTaskPos = baseMapper.findAllByCondition(condition);
        return LoanRechargeTaskConvert.INSTANCE.convertLoanRechargeFileTaskDOList(loanRechargeTaskPos);
    }

    @Override
    public List<LoanRechargeTaskDO> findRechargeTaskList(String batchNo,
                                                         List<String> handleStatusList) {
        Condition<LoanRechargeTaskPo> condition = new Condition<>(LoanRechargeTaskPo.class);
        condition.and()
                .andEqual(LoanRechargeTaskPo::getBatchNo, batchNo);
        if (CollectionUtils.isNotEmpty(handleStatusList)){
            condition.and().andIn(LoanRechargeTaskPo::getHandleStatus, handleStatusList);
        }
        List<LoanRechargeTaskPo> loanRechargeTaskPos = baseMapper.findAllByCondition(condition);
        return LoanRechargeTaskConvert.INSTANCE.convertLoanRechargeFileTaskDOList(loanRechargeTaskPos);
    }

    @Override
    public void deleteAllByBatchNo(String batchNo) {
        Condition<LoanRechargeTaskPo> condition = new Condition<>(LoanRechargeTaskPo.class);
        condition.and()
                .andEqual(LoanRechargeTaskPo::getBatchNo, batchNo);
        baseMapper.delete(condition);
    }
}
