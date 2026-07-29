package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanExtDO;

import java.util.List;

/**
 * <pre>
 * 借据扩展存储接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ILoanExtDao extends IBaseDao {

    /**
     * 保存借据扩展
     *
     * @param loanExt 借据扩展对象
     */
    void save(LoanExtDO loanExt);

    /**
     * 保存借据扩展列表
     *
     * @param loanExtList 借据扩展对象列表
     */
    void saveAll(List<LoanExtDO> loanExtList);

    /**
     * 查询用户所有借据扩展
     *
     * @param uid 用户id
     * @return 借据扩展列表
     */
    List<LoanExtDO> findLoanExtList(String uid);

    /**
     * 查询用户指定借据扩展
     *
     * @param uid    用户id
     * @param billNo 借据号
     * @return 借据扩展对象
     */
    LoanExtDO findLoanExt(String uid, String billNo);

    /**
     * 查询用户指定借据扩展
     * @param uid
     * @param billNoList
     * @return
     */
    List<LoanExtDO> findAll(String uid, List<String> billNoList);
}
