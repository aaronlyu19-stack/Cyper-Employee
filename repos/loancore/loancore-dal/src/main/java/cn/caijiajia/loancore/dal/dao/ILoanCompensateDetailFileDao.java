package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateDetailFileDO;

import java.util.List;

/**
 * 
 * 账务代偿文件明细Dao
 * @description: ILoanCompensateDetailFileDao
 * @author: zfl
 * @create: 2025-09-05 10:39
 **/

public interface ILoanCompensateDetailFileDao extends IBaseDao {

    /**
     * saveAll
     *
     * @param loanCompensateDetailFileDOList loanCompensateDetailFileDOList
     */
    void saveAll(List<LoanCompensateDetailFileDO> loanCompensateDetailFileDOList);

    /**
     * countByCondition
     *
     * @param batchNo batchNo
     * @return Long
     */
    Long countByCondition(String batchNo);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @return List<LoanCompensateDetailFileDO>
     */
    List<LoanCompensateDetailFileDO> findAllByCondition(String batchNo);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @param bizKey bizKey
     * @param uid uid
     * @return List<LoanCompensateDetailFileDO>
     */
    List<LoanCompensateDetailFileDO> findAllByCondition(String batchNo, String bizKey, String uid);

    /**
     * findIdsByBatchNo
     *
     * @param batchNo batchNo
     * @param limitSize limitSize
     * @return ids
     */
    List<Long> findIdsByBatchNo(String batchNo, Integer limitSize);

    /**
     * deleteByIds
     *
     * @param ids ids
     */
    void deleteAllByIds(List<Long> ids);

    /**
     * deleteAllByBatchNo
     *
     * @param batchNo batchNo
     */
    void deleteAllByBatchNo(String batchNo);
}

