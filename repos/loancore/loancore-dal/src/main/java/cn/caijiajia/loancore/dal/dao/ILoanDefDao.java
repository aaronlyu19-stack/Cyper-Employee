package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanDefDO;

import java.util.List;

/**
 * <pre>
 * 借据定义存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ILoanDefDao extends IBaseDao {

    /**
     * 保存借据定义
     *
     * @param loanDef 借据定义对象
     */
    void save(LoanDefDO loanDef);

    /**
     * 查询借据定义列表
     *
     * @param uid 用户ID
     * @return 借据定义列表
     */
    List<LoanDefDO> findLoanDefList(String uid);

    /**
     * 查询借据定义
     *
     * @param uid
     * @param loanRegId
     * @return
     */
    LoanDefDO findLoanDef(String uid, String loanRegId);

    /**
     * 查询所有借据定义
     *
     * @param uid
     * @param billNoList
     * @param loanRegIdList
     * @return
     */
    List<LoanDefDO> findAll(String uid, List<String> billNoList, List<String> loanRegIdList);
}
