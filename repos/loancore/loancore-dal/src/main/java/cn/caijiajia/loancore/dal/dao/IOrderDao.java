package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.OrderDO;

import java.util.List;

/**
 * <pre>
 * 订单交易数据访问层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface IOrderDao extends IBaseDao {

    /**
     * 保存订单交易记录
     *
     * @param orderDO order领域对象
     */
    void save(OrderDO orderDO);

    /**
     * 保存订单交易记录
     *
     * @param orderDOList order领域对象
     */
    void saveAll(List<OrderDO> orderDOList);

    /**
     * 查询订单交易记录
     *
     * @param uid uid
     * @return 订单交易记录
     */
    List<OrderDO> findOrderList(String uid);

    /**
     * 查询订单交易记录
     *
     * @param uid         uid
     * @param origOrderId 外部业务流水号
     * @return 订单交易记录
     */
    List<OrderDO> findOrderListByOrigOrderId(String uid, String origOrderId);

    /**
     * 查询订单交易记录
     *
     * @param uid         uid
     * @param origOrderId 外部业务流水号
     * @param orderIdList 订单交易记录id
     * @return 订单交易记录
     */
    List<OrderDO> findOrderListByOrderId(String uid, String origOrderId, List<String> orderIdList);

    /**
     * 基于还款入账流水号查询订单交易记录
     * @param uid           uid
     * @param incomeSerials 还款入账流水号
     * @return
     */
    List<OrderDO> findOrderListByIncomeSerials(String uid, List<String> incomeSerials);

    /**
     * 查询订单交易记录
     *
     * @param uid        uid
     * @param billNoList 订单号
     * @return 订单交易记录
     */
    List<OrderDO> findOrderListByBillNo(String uid, List<String> billNoList);

    /**
     * 查询订单交易记录
     *
     * @param uid     uid
     * @param orderId orderId
     * @return 订单交易记录
     */
    OrderDO findOrder(String uid, String orderId);

}
