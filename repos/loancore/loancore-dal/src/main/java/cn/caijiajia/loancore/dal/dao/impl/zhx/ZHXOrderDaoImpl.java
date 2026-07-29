package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.IOrderDao;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsOrderEntity;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.OrderConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsOrderMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsOrderPo;
import cn.caijiajia.loancore.dal.dao.mapper.OrderMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 中禾信订单交易流水存储层实现
 *
 * @author zfl
 * @date 2025/3/19 20:57
 */
@Component
public class ZHXOrderDaoImpl extends CommonBaseMapper<ZHXClsOrderMapper, ClsOrderPo> implements IOrderDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(OrderDO orderDO) {
        final ClsOrderPo clsOrderPo = OrderConvert.INSTANCE.convertOrder(orderDO);
        super.saveOrUpdate(clsOrderPo);
    }

    @Override
    public void saveAll(List<OrderDO> orderDOList) {
        final List<ClsOrderPo> clsOrderPoList = OrderConvert.INSTANCE.convertOrderList(orderDOList);
        super.saveOrUpdate(clsOrderPoList);
    }

    @Override
    public List<OrderDO> findOrderList(String uid) {
        Condition<ClsOrderPo> condition = new Condition<>(ClsOrderPo.class);
        condition.and()
                .andEqual(ClsOrderPo::getUid, uid)
        ;
        final List<ClsOrderPo> clsLoanPoList = baseMapper.findAllByCondition(condition);
        return OrderConvert.INSTANCE.convertOrderDomainList(clsLoanPoList);
    }

    @Override
    public List<OrderDO> findOrderListByOrigOrderId(String uid, String origOrderId) {
        Condition<ClsOrderPo> condition = new Condition<>(ClsOrderPo.class);
        condition.and()
                .andEqual(ClsOrderPo::getUid, uid)
                .andEqual(ClsOrderPo::getOrigOrderId, origOrderId)
        ;
        final List<ClsOrderPo> clsLoanPoList = baseMapper.findAllByCondition(condition);
        return OrderConvert.INSTANCE.convertOrderDomainList(clsLoanPoList);
    }

    @Override
    public List<OrderDO> findOrderListByOrderId(String uid, String origOrderId, List<String> orderIdList) {
        Condition<ClsOrderPo> condition = new Condition<>(ClsOrderPo.class);
        condition.and()
                .andEqual(ClsOrderPo::getUid, uid)
                .andEqual(ClsOrderPo::getOrigOrderId, origOrderId)
                .andIn(ClsOrderPo::getOrderId, orderIdList)
        ;
        final List<ClsOrderPo> clsLoanPoList = baseMapper.findAllByCondition(condition);
        return OrderConvert.INSTANCE.convertOrderDomainList(clsLoanPoList);
    }

    @Override
    public List<OrderDO> findOrderListByIncomeSerials(String uid, List<String> incomeSerials) {
        Condition<ClsOrderPo> condition = new Condition<>(ClsOrderPo.class);
        condition.and()
                .andEqual(ClsOrderPo::getUid, uid)
                .andIn(ClsOrderPo::getExtBizOrderId, incomeSerials)
        ;
        final List<ClsOrderPo> clsLoanPoList = baseMapper.findAllByCondition(condition);
        return OrderConvert.INSTANCE.convertOrderDomainList(clsLoanPoList);
    }

    @Override
    public List<OrderDO> findOrderListByBillNo(String uid, List<String> billNoList) {
        Condition<ClsOrderPo> condition = new Condition<>(ClsOrderPo.class);
        condition.and()
                .andEqual(ClsOrderPo::getUid, uid)
                .andIn(ClsOrderPo::getBillNo, billNoList)
        ;
        final List<ClsOrderPo> clsLoanPoList = baseMapper.findAllByCondition(condition);
        return OrderConvert.INSTANCE.convertOrderDomainList(clsLoanPoList);
    }

    @Override
    public OrderDO findOrder(String uid, String orderId) {
        Condition<ClsOrderPo> condition = new Condition<>(ClsOrderPo.class);
        condition.and()
                .andEqual(ClsOrderPo::getUid, uid)
                .andEqual(ClsOrderPo::getOrderId, orderId)
        ;
        final List<ClsOrderPo> clsLoanPoList = baseMapper.findAllByCondition(condition);
        final ClsOrderPo clsOrderPo = super.findFirst(clsLoanPoList);
        return OrderConvert.INSTANCE.convertOrderDomain(clsOrderPo);
    }
}
