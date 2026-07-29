package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;

import java.util.List;

/**
 * 账务分期文件Dao
 *
 * @author wangzhicheng
 **/
public interface ILoanTermFileDao extends IBaseDao{

    /**
     * saveAll
     *
     * @param loanTermFileDOList loanTermFileDOList
     */
    void saveAll(List<LoanTermFileDO> loanTermFileDOList);

    /**
     * countByCondition
     *
     * @param batchNo batchNo
     * @return result
     */
    Long countByCondition(String batchNo);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @return List<LoanTermFileDO>
     */
    List<LoanTermFileDO> findAllByCondition(String batchNo);

    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @param billNo billNo
     * @param uid uid
     * @return List<LoanTermFileDO>
     */
    List<LoanTermFileDO> findAllByCondition(String batchNo, String billNo, String uid);


    /**
     * findAllByCondition
     *
     * @param batchNo batchNo
     * @param billNos billNos
     * @param uid uid
     * @return List<LoanTermFileDO>
     */
    List<LoanTermFileDO> findAllByCondition(String batchNo, List<String> billNos, String uid);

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
