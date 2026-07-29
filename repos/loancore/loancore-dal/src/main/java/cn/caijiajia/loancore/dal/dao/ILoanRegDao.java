package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanRegDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanRegEntity;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * <pre>
 * 借据注册相关数据访问层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ILoanRegDao extends IBaseDao {

    /**
     * 保存贷款记录
     *
     * @param loanRegDO loanReg领域对象
     */
    void save(LoanRegDO loanRegDO);

    /**
     * 根据用户ID查找贷款记录列表
     *
     * @param uid 用户id
     * @return loanReg领域对象列表
     */
    List<LoanRegDO> findLoanRegList(String uid);

    /**
     * 根据外部业务订单ID查找贷款记录
     *
     * @param uid           用户id
     * @param extBizOrderId 外部业务订单ID
     * @return loanReg领域对象
     */
    LoanRegDO findByExtBizOrderId(String uid, String extBizOrderId);

    void remove(LoanRegDO loanRegDO);

    /**
     * 根据外部业务订单ID查找贷款记录
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return loanReg领域对象
     */
    LoanRegDO findAddByBillNo(String uid, String billNo);

    /**
     * 按条件分页查询
     *
     * @param uid
     * @param billNos
     * @param statuses
     * @param exBizOrderId
     * @param page
     * @param pageSize
     * @return
     */
    Page<ClsLoanRegEntity> findAll(String uid, List<String> billNos, List<String> statuses, String exBizOrderId, int page, int pageSize);

    /**
     * 按条件查询
     * @param uid
     * @param billNoList
     * @param exBizOrderIdList
     * @return
     */
    List<LoanRegDO> findAll(String uid, List<String> billNoList, List<String> exBizOrderIdList);
}
