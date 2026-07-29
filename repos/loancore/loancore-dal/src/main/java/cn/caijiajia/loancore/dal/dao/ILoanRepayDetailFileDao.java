package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;

import java.util.List;

/**
 * 账务回灌文件明细Dao
 *
 * @author wangzhicheng
 **/
/**
 * 账务回灌文件明细Dao
 *
 * @author wangzhicheng
 **/
public interface ILoanRepayDetailFileDao extends IBaseDao {

    /**
     * saveAll
     *
     * @param loanRepayDetailDOList loanRepayDetailDOList
     */
    void saveAll(List<LoanRepayDetailDO> loanRepayDetailDOList);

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
     * @return List<LoanRepayDetailDO>
     */
    List<LoanRepayDetailDO> findAllByCondition(String batchNo);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @param repaySerialNo repaySerialNo
     * @param uid uid
     * @return List<LoanRepayDetailDO>
     */
    List<LoanRepayDetailDO> findAllByCondition(String batchNo, String repaySerialNo, String uid);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @param repaySerialNoList repaySerialNoList
     * @param uid uid
     * @return List<LoanRepayDetailDO>
     */
    List<LoanRepayDetailDO> findAllByCondition(String batchNo, List<String> repaySerialNoList, String uid);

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

