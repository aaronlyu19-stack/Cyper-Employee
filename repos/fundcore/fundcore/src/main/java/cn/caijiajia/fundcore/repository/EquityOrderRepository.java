package cn.caijiajia.fundcore.repository;

import cn.caijiajia.fundcore.domain.EquityOrder;
import cn.caijiajia.fundcore.domain.EquityOrderExample;
import cn.caijiajia.fundcore.mapper.EquityOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 权益订单 持久化操作
 *
 * @auth ：majc
 * @date ：2025/6/23
 **/
@Component
public class EquityOrderRepository {

    @Autowired
    private EquityOrderMapper equityOrderMapper;

    /**
     * 根据 stageOrderNo 查询 权益订单
     *
     * @param stageOrderNo 订单号
     * @return
     */
    public EquityOrder getEquityOrderByStageOrderNo(String stageOrderNo) {
        EquityOrderExample example = new EquityOrderExample();
        example.createCriteria().andBankEqualTo(getBank()).andStageOrderNoEqualTo(stageOrderNo);
        List<EquityOrder> equityOrders = equityOrderMapper.selectByExample(example);
        return CollectionUtils.isEmpty(equityOrders) ? null : equityOrders.get(0);
    }

    /**
     * 获取当前资方
     *
     * @return
     */
    private String getBank() {
        return DbKeyThreadlocalStore.getBankThreadLocal();
    }

    /**
     * 更新权益订单
     *
     * @param updateEquityOrder 更新信息
     * @param id
     */

    public void updateEquityOrder(EquityOrder updateEquityOrder, Long id) {
        EquityOrderExample example = new EquityOrderExample();
        example.createCriteria().andIdEqualTo(id);
        equityOrderMapper.updateByExampleSelective(updateEquityOrder, example);
    }

    /**
     * 根据 stageOrderNo 获取权益订单
     *
     * @param equityOrderNo 订单号
     * @return 权益订单
     */
    public EquityOrder getEquityOrderByEquityStageOrderNo(String equityOrderNo) {
        EquityOrderExample example = new EquityOrderExample();
        example.createCriteria().andBankEqualTo(getBank()).andEquityOrderNoEqualTo(equityOrderNo);
        List<EquityOrder> equityOrders = equityOrderMapper.selectByExampleWithBLOBs(example);
        return CollectionUtils.isEmpty(equityOrders) ? null : equityOrders.get(0);
    }

    /**
     * 创建权益订单
     * @param equityOrder 权益订单信息
     */
    public void initEquityOrder(EquityOrder equityOrder) {
        equityOrderMapper.insertSelective(equityOrder);
    }

    /**
     * 根据创建时间查询权益订单
     * @param date  时间
     * @return 权益订单列表
     */
    public List<EquityOrder> queryEquityOrderInfoByCreatedAt(Date date) {
        EquityOrderExample example = new EquityOrderExample();
        example.createCriteria().andBankEqualTo(getBank()).andCreatedAtBetween(new DateTime(date).withTimeAtStartOfDay().toDate(),
                new DateTime(date).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate());
        return equityOrderMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 根据 bankEquityOrderNo 获取权益订单
     *
     * @param bankEquityOrderNo 资方权益订单号
     * @return 权益订单
     */
    public EquityOrder getEquityOrderByBankEquityOrderNo(String bankEquityOrderNo) {
        EquityOrderExample example = new EquityOrderExample();
        example.createCriteria().andBankEqualTo(getBank()).andBankEquityOrderNoEqualTo(bankEquityOrderNo);
        List<EquityOrder> equityOrders = equityOrderMapper.selectByExampleWithBLOBs(example);
        return CollectionUtils.isEmpty(equityOrders) ? null : equityOrders.get(0);
    }
}
