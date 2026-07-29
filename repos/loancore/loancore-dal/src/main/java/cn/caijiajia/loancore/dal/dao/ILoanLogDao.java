package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;

import java.util.List;

/**
 * <pre>
 * 借据日志存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ILoanLogDao extends IBaseDao {

    /**
     * 保存借据日志
     *
     * @param loanLog 借据日志对象
     */
    void save(LoanLogDO loanLog);

    /**
     * 保存借据日志
     *
     * @param loanLogList 借据日志对象
     */
    void saveAll(List<LoanLogDO> loanLogList);

    /**
     * 查询借据日志列表
     *
     * @param uid 用户id
     * @return 借据日志列表
     */
    List<LoanLogDO> findLoanLogList(String uid);

    /**
     * 查询借据日志列表
     *
     * @param uid 用户id
     * @param adjustId 借据调整id
     * @return 借据日志列表
     */
    List<LoanLogDO> findLoanLogList(String uid, String adjustId);

    /**
     * 查询借据日志
     *
     * @param uid    用户id
     * @param billNo 借据号
     * @return 借据日志
     */
    LoanLogDO findLoanLog(String uid, String billNo);

    /**
     * 查询借据日志
     *
     * @param uid    用户id
     * @param billNo 借据号
     * @param adjustId 借据调整id
     * @return 借据日志
     */
    LoanLogDO findLoanLog(String uid, String billNo,String adjustId);

}
