package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.IOrderFundDao;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.OrderFundConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsOrderFundMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsOrderFundPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 中禾信资金订单交易流水存储层实现
 *
 * @author zfl
 * @date 2025/3/19 20:57
 */
@Component
public class ZHXOrderFundDaoImpl extends CommonBaseMapper<ZHXClsOrderFundMapper, ClsOrderFundPo> implements IOrderFundDao {
    @Autowired
    private ZHXClsOrderFundMapper orderFundMapper;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(OrderFundDO orderFundDO) {
        final ClsOrderFundPo clsOrderFundPo = OrderFundConvert.INSTANCE.convertOrderFund(orderFundDO);
        super.saveOrUpdate(clsOrderFundPo);
    }

    @Override
    public void saveAll(List<OrderFundDO> orderFundDOList) {
        final List<ClsOrderFundPo> clsOrderFundPoList = OrderFundConvert.INSTANCE.convertOrderFundList(orderFundDOList);
        super.saveOrUpdate(clsOrderFundPoList);
    }

    @Override
    public List<OrderFundDO> findOrderListByOrigOrderId(String uid, String origExtBizOrderId) {
        Condition<ClsOrderFundPo> condition = new Condition<>(ClsOrderFundPo.class);
        condition.and()
                .andEqual(ClsOrderFundPo::getUid, uid)
                .andEqual(ClsOrderFundPo::getOrigOrderId, origExtBizOrderId)
        ;
        final List<ClsOrderFundPo> clsOrderFundPoList = baseMapper.findAllByCondition(condition);
        return OrderFundConvert.INSTANCE.convertOrderFundDomainList(clsOrderFundPoList);
    }

    @Override
    public List<OrderFundDO> findOrderListByBillNo(String uid, List<String> billNoList) {
        Condition<ClsOrderFundPo> condition = new Condition<>(ClsOrderFundPo.class);
        condition.and()
                .andEqual(ClsOrderFundPo::getUid, uid)
                .andIn(ClsOrderFundPo::getBillNo, billNoList)
        ;
        final List<ClsOrderFundPo> clsOrderFundPoList = baseMapper.findAllByCondition(condition);
        return OrderFundConvert.INSTANCE.convertOrderFundDomainList(clsOrderFundPoList);
    }

    @Override
    public List<OrderFundDO> findOrderListByOrderId(String uid, String origExtBizOrderId, List<String> orderId) {
        Condition<ClsOrderFundPo> condition = new Condition<>(ClsOrderFundPo.class);
        condition.and()
                .andEqual(ClsOrderFundPo::getUid, uid)
                .andEqual(ClsOrderFundPo::getOrigOrderId, origExtBizOrderId)
                .andIn(ClsOrderFundPo::getOrderId, orderId)
        ;
        final List<ClsOrderFundPo> clsOrderFundPoList = baseMapper.findAllByCondition(condition);
        return OrderFundConvert.INSTANCE.convertOrderFundDomainList(clsOrderFundPoList);
    }
    public List<OrderFundDO> findByUid(String uid) {
        Condition<ClsOrderFundPo> condition = new Condition<>(OrderFundDO.class);
        condition.and().andEqual(ClsOrderFundPo::getUid, uid);
        List<ClsOrderFundPo> orderFundPos = orderFundMapper.findAllByCondition(condition);
        return OrderFundConvert.INSTANCE.convertOrderFundDomainList(orderFundPos);
    }
}
