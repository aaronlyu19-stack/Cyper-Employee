package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanRechargeTaskDO;

import java.util.List;

/**
 * 账务回灌文件任务Dao
 *
 * @author wangzhicheng
 **/
public interface ILoanRechargeTaskDao extends IBaseDao {

    /**
     * saveAll
     *
     * @param fileTaskDOList fileTaskDOList
     */
    void saveAll(List<LoanRechargeTaskDO> fileTaskDOList);

    /**
     * updateHandleStatus
     *
     * @param taskIds taskId
     * @param handleStatus handleStatus
     */
    void updateHandleStatus(List<Long> taskIds, String handleStatus);

    /**
     * updateHandleStatus
     *
     * @param batchNo batchNo
     * @param sourceStatus sourceStatus
     * @param targetStatus targetStatus
     */
    void updateHandleStatus(String batchNo, String sourceStatus, String targetStatus);

    /**
     * findRechargeTaskList
     *
     * @param batchNo batchNo
     * @return List<LoanRechargeTaskDO>
     */
    List<LoanRechargeTaskDO> findRechargeTaskList(String batchNo);

    /**
     * findRechargeTaskList
     *
     * @param batchNo batchNo
     * @param handleStatusList handleStatus
     * @return List<LoanRechargeTaskDO>
     */
    List<LoanRechargeTaskDO> findRechargeTaskList(String batchNo, List<String> handleStatusList);

    /**
     * deleteAllByBatchNo
     *
     * @param batchNo batchNo
     */
    void deleteAllByBatchNo(String batchNo);
}

