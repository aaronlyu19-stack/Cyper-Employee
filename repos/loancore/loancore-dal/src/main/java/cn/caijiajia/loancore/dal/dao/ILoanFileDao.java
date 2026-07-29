package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;

import java.util.List;

/**
 * 账务文件Dao
 *
 * @author wangzhicheng
 **/
public interface ILoanFileDao extends IBaseDao{

    /**
     * 批量保存
     *
     * @param loanFileDOList loanFileDOList
     */
    void saveAll(List<LoanFileDO> loanFileDOList);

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
     * @param billNoList billNoList
     * @param uidList uidList
     * @return List<LoanFileDO>
     */
    List<LoanFileDO> findAllByCondition(String batchNo, List<String> billNoList, List<String> uidList);

    /**
     * findById
     *
     * @param id id
     * @param uid uid
     * @return LoanFileDO
     */
    LoanFileDO findById(Long id, String uid);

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
     * @param errorMsg errorMsg
     */
    void updateStatusAndMsg(Long id, String uid, String handleStatus, String errorMsg);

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
