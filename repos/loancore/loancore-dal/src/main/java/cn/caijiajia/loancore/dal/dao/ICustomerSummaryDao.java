package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;

import java.util.List;

/**
 * <pre>
 * 客户汇总存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ICustomerSummaryDao extends IBaseDao {

    /**
     * 保存客户汇总
     *
     * @param customerSummary 客户汇总
     */
    void save(CustomerSummaryDO customerSummary);

    /**
     * 查询客户汇总列表
     *
     * @param uid 用户ID
     * @return 客户汇总列表
     */
    List<CustomerSummaryDO> findCustomerSummaryList(String uid);

    /**
     * 根据客户号查询客户汇总
     *
     * @param uid        用户ID
     * @param customerNo 客户号
     * @return 客户汇总
     */
    CustomerSummaryDO findCustomerSummaryByCustomerNo(String uid, String customerNo);


}
