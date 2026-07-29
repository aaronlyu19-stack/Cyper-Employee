package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;

import java.util.List;

/**
 * <pre>
 * 资金订单交易数据访问层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface IOrderFundDao extends IBaseDao {

    /**
     * 保存资金订单交易记录
     *
     * @param orderFundDO order领域对象
     */
    void save(OrderFundDO orderFundDO);

    /**
     * 保存资金订单交易记录
     *
     * @param orderFundDOList order领域对象
     */
    void saveAll(List<OrderFundDO> orderFundDOList);

    /**
     * 查询资金订单交易记录
     *
     * @param uid               uid
     * @param origExtBizOrderId 外部业务流水号
     * @return 资金订单交易记录列表
     */
    List<OrderFundDO> findOrderListByOrigOrderId(String uid, String origExtBizOrderId);

    /**
     * 查询订单交易记录
     *
     * @param uid        uid
     * @param billNoList 订单号
     * @return 订单交易记录
     */
    List<OrderFundDO> findOrderListByBillNo(String uid, List<String> billNoList);

    /**
     * 查询订单交易记录
     *
     * @param uid               uid
     * @param origExtBizOrderId 外部业务流水号
     * @param orderId           订单交易记录id
     * @return 订单交易记录
     */
    List<OrderFundDO> findOrderListByOrderId(String uid, String origExtBizOrderId, List<String> orderId);

    /**
     * 根据uid查询
     * @param uid
     * @return
     */
    List<OrderFundDO> findByUid(String uid);
}
