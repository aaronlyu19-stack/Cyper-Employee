package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;

import java.util.List;

/**
 * 账务回灌文件明细Dao
 *
 * @author wangzhicheng
 **/
public interface ILoanRepayFileDao extends IBaseDao {

    /**
     * saveAll
     *
     * @param loanRepayFileDOList loanRepayFileDOList
     */
    void saveAll(List<LoanRepayFileDO> loanRepayFileDOList);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @param repaySerialNoList repaySerialNoList
     * @param uidList uidList
     * @return List<LoanRepayFileDO>
     */
    List<LoanRepayFileDO> findAllByCondition(String batchNo, List<String> repaySerialNoList, List<String> uidList);

    /**
     * findById
     *
     * @param id id
     * @param uid uid
     * @return LoanRepayFileDO
     */
    LoanRepayFileDO findById(Long id, String uid);

    /**
     * findAllByUid
     *
     * @param batchNo batchNo
     * @param uid uid
     * @return List<LoanRepayFileDO>
     */
    List<LoanRepayFileDO> findAllByUid(String batchNo, String uid);

    /**
     * findIdsByBatchNo
     *
     * @param batchNo batchNo
     * @param limitSize limitSize
     * @return ids
     */
    List<Long> findIdsByBatchNo(String batchNo, Integer limitSize);

    /**
     * updateStatusAndMsg
     *
     * @param id id
     * @param uid uid
     * @param handleStatus handleStatus
     * @param handleStatus handleStatus
     */
    void updateStatusAndMsg(Long id,
                            String uid,
                            String handleStatus,
                            String errorMsg);

    /**
     * deleteAllByBatchNo
     *
     * @param batchNo batchNo
     */
    void deleteAllByBatchNo(String batchNo);

    /**
     * deleteByIds
     *
     * @param ids ids
     */
    void deleteAllByIds(List<Long> ids);
}

