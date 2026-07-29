package cn.caijiajia.fundcore.repository;

import cn.caijiajia.fundcore.domain.EquityRepayPlan;
import cn.caijiajia.fundcore.domain.EquityRepayPlanExample;
import cn.caijiajia.fundcore.mapper.EquityRepayPlanMapper;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 权益订单分期 持久化操作
 *
 * @auth ：majc
 * @date ：2025/6/23
 **/
@Component
public class EquityRepayPlanRepository {

    @Autowired
    private EquityRepayPlanMapper equityRepayPlanMapper;

    /**
     * 获取权益订单分期
     * @param equityOrderNo 权益订单号
     * @param stageNo 分期编号
     * @return 权益订单分期
     */
    public EquityRepayPlan getEquityRepayPlanByStage(String equityOrderNo, Integer stageNo) {
        EquityRepayPlanExample example = new EquityRepayPlanExample();
        example.createCriteria().andEquityOrderNoEqualTo(equityOrderNo).andStageNoEqualTo(stageNo);
        List<EquityRepayPlan> equityRepayPlans = equityRepayPlanMapper.selectByExample(example);
        return CollectionUtils.isEmpty(equityRepayPlans) ? null : equityRepayPlans.get(0);
    }

    /**
     * 获取权益订单分期
     * @param equityOrderNo 权益订单号
     * @return 所有权益分期
     */
    public List<EquityRepayPlan> listEquityRepayPlanByStage(String equityOrderNo) {
        EquityRepayPlanExample example = new EquityRepayPlanExample();
        example.createCriteria().andEquityOrderNoEqualTo(equityOrderNo);
        List<EquityRepayPlan> equityRepayPlans = equityRepayPlanMapper.selectByExample(example);
        return equityRepayPlans;
    }

    /**
     * 保存权益订单分期
     * @param equityRepayPlan 权益分期
     */
    public void saveEquityRepayPlan(EquityRepayPlan equityRepayPlan) {
        equityRepayPlanMapper.insertSelective(equityRepayPlan);
    }

    /**
     * 更新权益订单分期
     * @param updateRepayPlan 更新权益订单分期
     * @param equityRepayPlan 待更新权益订单分期
     */
    public void updateEquityRepayPlan(EquityRepayPlan updateRepayPlan, EquityRepayPlan equityRepayPlan) {
        EquityRepayPlanExample example = new EquityRepayPlanExample();
        example.createCriteria().andIdEqualTo(equityRepayPlan.getId());
        equityRepayPlanMapper.updateByExampleSelective(updateRepayPlan, example);
    }
}
