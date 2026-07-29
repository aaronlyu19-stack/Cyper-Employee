package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateFileDO;

import java.util.List;

/**
 *
 * 账务代偿文件Dao
 * @description: ILoanCompensateFileDao
 * @author: zfl
 * @create: 2025-09-05 10:39
 **/

public interface ILoanCompensateFileDao  extends IBaseDao {

    /**
     * saveAll
     *
     * @param loanCompensateFileDOList loanCompensateFileDOList
     */
    void saveAll(List<LoanCompensateFileDO> loanCompensateFileDOList);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @param bizKeyList bizKeyList
     * @param uidList uidList
     * @return List<LoanCompensateFileDO>
     */
    List<LoanCompensateFileDO> findAllByCondition(String batchNo, List<String> bizKeyList, List<String> uidList);

    /**
     * findById
     *
     * @param id id
     * @param uid uid
     * @return LoanCompensateFileDO
     */
    LoanCompensateFileDO findById(Long id, String uid);

    /**
     * findByBillNo
     *
     * @param billNo billNo
     * @param uid uid
     * @param handleStatus handleStatus
     * @return LoanCompensateFileDO
     */
    List<LoanCompensateFileDO>  findByBillNo(String billNo, String uid ,List<String> handleStatus);

    /**
     * updateStatusAndMsg
     *
     * @param id id
     * @param uid uid
     * @param handleStatus handleStatus
     * @param errorMsg errorMsg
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
     * findIdsByBatchNo
     *
     * @param batchNo batchNo
     * @param limitSize limitSize
     * @return List<Long>
     */
    List<Long> findIdsByBatchNo(String batchNo, Integer limitSize);

    /**
     * deleteByIds
     *
     * @param ids ids
     */
    void deleteAllByIds(List<Long> ids);


}

