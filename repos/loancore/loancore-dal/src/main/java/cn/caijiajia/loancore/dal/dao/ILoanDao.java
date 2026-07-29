package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;

import java.util.List;

/**
 * <pre>
 * 借据相关数据访问层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ILoanDao extends IBaseDao {

    /**
     * 保存借据
     *
     * @param loan 借据对象
     */
    void save(LoanDO loan);

    /**
     * 保存借据
     *
     * @param loanList 借据对象
     */
    void saveAll(List<LoanDO> loanList);

    /**
     * 保存借据（包含空值字段）
     *
     * @param loan 借据对象
     */
    void saveWithNull(LoanDO loan);

    /**
     * 查询用户所有借据
     *
     * @param uid 用户id
     * @return 借据列表
     */
    List<LoanDO> findLoanList(String uid);

    /**
     * 查询用户指定借据
     *
     * @param uid    用户id
     * @param billNo 借据号
     * @return 借据对象
     */
    LoanDO findLoan(String uid, String billNo);

    /**
     * 查询用户指定id
     *
     * @param uid 用户id
     * @param id  唯一键
     * @return 借据对象
     */
    LoanDO findLoanById(String uid, Long id);

    /**
     * 按状态查询信贷账户下的所有借据
     *
     * @param uid
     * @param loanAcctNo
     * @param loanStatusList
     * @return
     */
    List<LoanDO> findLoanList(String uid, String loanAcctNo, List<LoanStatus> loanStatusList);

    /**
     * 按订单号查询信贷账户下的所有借据
     *
     * @param uid
     * @param billNoList
     * @return
     */
    List<LoanDO> findLoanList(String uid, List<String> billNoList);

    /**
     * 按条件分页查询
     *
     * @param uid
     * @param billNos
     * @param statuses
     * @param exBizOrderId
     * @return
     */
    List<LoanDO> findAll(String uid, List<String> billNos, List<LoanStatus> statuses, String exBizOrderId);

    /**
     * 根据业务订单号查询
     *
     * @param uid           用户id
     * @param extBizOrderId 业务订单号
     * @return LoanDO
     */
    LoanDO findLoanByUidAndExtBizOrderId(String uid, String extBizOrderId);

    /**
     * 根据业务订单号查询
     *
     * @param uid        用户id
     * @param loanAcctNo 信贷账户号
     * @return LoanDO
     */
    List<LoanDO> findLoanByUidAndLoanAcctNo(String uid, String loanAcctNo);

    /**
     * 分页查询借据
     * @param uid 用户id
     * @param pageNo 当前页数
     * @param pageSize 分页条数
     * @return 分页数据
     */
    PaginationResp<LoanDO> findAllByPage(String uid, Integer pageNo, Integer pageSize);
}
