package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.IOrderDao;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsOrderEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.OrderRepository;
import cn.caijiajia.loancore.dal.dao.mapper.OrderMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 借据交易流水相关持久层服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/1
 */
@Component
public class OrderDaoImpl implements IOrderDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private OrderRepository orderRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(OrderDO orderDO) {
        final ClsOrderEntity clsOrderEntity = OrderMapper.INSTANCE.convertOrder(orderDO);
        if (clsOrderEntity.getId() != null) {
            orderRepository.updateEntity(em, clsOrderEntity, ClsOrderEntity.class);
        } else {
            orderRepository.save(clsOrderEntity);
        }
    }

    @Override
    public void saveAll(List<OrderDO> orderDOList) {
        final List<ClsOrderEntity> clsOrderEntityList = OrderMapper.INSTANCE.convertOrder(orderDOList);
        // 更新
        clsOrderEntityList.stream()
                .filter(clsOrderEntity -> clsOrderEntity.getId() != null)
                .forEach(clsOrderEntity -> orderRepository.updateEntity(em, clsOrderEntity, ClsOrderEntity.class));
        // 新增
        final List<ClsOrderEntity> insertOrderList = clsOrderEntityList.stream().filter(clsOrderEntity -> clsOrderEntity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(insertOrderList)) {
            orderRepository.saveAll(insertOrderList);
        }
    }

    @Override
    public List<OrderDO> findOrderList(String uid) {
        final List<ClsOrderEntity> clsOrderEntityList = orderRepository.findByUid(uid);
        return OrderMapper.INSTANCE.convertOrderDomain(clsOrderEntityList);
    }

    @Override
    public List<OrderDO> findOrderListByOrigOrderId(String uid, String origOrderId) {
        final List<ClsOrderEntity> clsOrderEntityList = orderRepository.findOrderListByOrigOrderId(uid, origOrderId);
        return OrderMapper.INSTANCE.convertOrderDomain(clsOrderEntityList);
    }

    @Override
    public List<OrderDO> findOrderListByOrderId(String uid, String origOrderId, List<String> orderIdList) {
        final List<ClsOrderEntity> clsOrderEntityList = orderRepository.findOrderListByOrderId(uid, origOrderId, orderIdList);
        return OrderMapper.INSTANCE.convertOrderDomain(clsOrderEntityList);
    }

    @Override
    public List<OrderDO> findOrderListByIncomeSerials(String uid, List<String> incomeSerials) {
        final List<ClsOrderEntity> clsOrderEntityList = orderRepository.findOrderListByIncomeSerials(uid, incomeSerials);
        return OrderMapper.INSTANCE.convertOrderDomain(clsOrderEntityList);
    }


    @Override
    public List<OrderDO> findOrderListByBillNo(String uid, List<String> billNoList) {
        final List<ClsOrderEntity> clsOrderEntityList = orderRepository.findOrderListByBillNo(uid, billNoList);
        return OrderMapper.INSTANCE.convertOrderDomain(clsOrderEntityList);
    }

    @Override
    public OrderDO findOrder(String uid, String orderId) {
        final ClsOrderEntity clsOrderEntity = orderRepository.findByOrderId(uid, orderId);
        return OrderMapper.INSTANCE.convertOrderDomain(clsOrderEntity);
    }
}
