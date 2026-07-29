package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;

import java.util.List;

/**
 * 账务回灌文件明细Dao
 *
 * @author wangzhicheng
 **/
public interface ILoanLendFileDao extends IBaseDao{

    /**
     * saveAll
     *
     * @param loanLendFileDOList loanLendFileDOList
     */
    void saveAll(List<LoanLendFileDO> loanLendFileDOList);

    /**
     * countByCondition
     *
     * @param batchNo batchNo
     * @return count
     */
    Long countByCondition(String batchNo);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @return List<LoanLendFileDO>
     */
    List<LoanLendFileDO> findAllByCondition(String batchNo);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @param billNoList billNoList
     * @param uidList uidList
     * @return List<LoanLendFileDO>
     */
    List<LoanLendFileDO> findAllByCondition(String batchNo, List<String> billNoList, List<String> uidList);

    /**
     * findById
     *
     * @param id id
     * @param uid uid
     * @return LoanLendFileDO
     */
    LoanLendFileDO findById(Long id, String uid);

    /**
     * findIdsByBatchNo
     *
     * @param batchNo batchNo
     * @param limitSize limitSize
     * @return ids
     */
    List<Long> findIdsByBatchNo(String batchNo, Integer limitSize);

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
