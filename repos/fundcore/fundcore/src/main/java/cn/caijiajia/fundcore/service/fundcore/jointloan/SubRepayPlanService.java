package cn.caijiajia.fundcore.service.fundcore.jointloan;

import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.domain.SubRepayPlan;
import cn.caijiajia.fundcore.domain.SubRepayPlanExample;
import cn.caijiajia.fundcore.mapper.SubRepayPlanMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 子借据还款计划服务类，提供子借据还款计划的查询、插入和更新等功能。
 *
 * @author 黄士民
 * @date 2025/5/21 14:21
 */
@Slf4j
@Service
public class SubRepayPlanService {

    @Autowired
    private SubRepayPlanMapper subRepayPlanMapper;

    public SubRepayPlanItemBo querySubRepayPlanByLoanNoAndStageNo(String subLoanReceiptNo, String subFund, Integer stageNo) {
        List<SubRepayPlanItemBo> subRepayPlanItemBos = querySubRepayPlanBySubLoanNoAndSubFund(subLoanReceiptNo, subFund);
        if (!CollectionUtils.isEmpty(subRepayPlanItemBos)) {
            return subRepayPlanItemBos.stream()
                    .filter(repayPlanItem -> repayPlanItem.getStageNo().equals(stageNo)).findFirst().orElse(null);
        }
        return null;
    }

    /**
     * 按订单号和期数查询子还款计划
     *
     * @param orderNo orderNo
     * @param fund fund
     * @param stageNo stageNo
     * @return {@link SubRepayPlanItemBo }
     */
    public SubRepayPlanItemBo querySubRepayPlanByOrderNoAndStageNo(String orderNo, String fund, Integer stageNo) {
        List<SubRepayPlanItemBo> subRepayPlanItemBos = querySubRepayPlanByOrderNo(orderNo, fund);
        if (!CollectionUtils.isEmpty(subRepayPlanItemBos)) {
            return subRepayPlanItemBos.stream()
                    .filter(repayPlanItem -> repayPlanItem.getStageNo().equals(stageNo)).findFirst().orElse(null);
        }
        return null;
    }

    /**
     * 根据子借据编号和子资金方查询子借据还款计划。
     *
     * @param subLoanReceiptNo 子借据编号
     * @param subFund          子资金方
     * @return 子借据还款计划业务对象列表
     */
    public List<SubRepayPlanItemBo> querySubRepayPlanBySubLoanNoAndSubFund(String subLoanReceiptNo, String subFund) {
        // 创建子借据还款计划查询条件对象
        SubRepayPlanExample subRepayPlanExample = new SubRepayPlanExample();
        // 设置查询条件：子资金方等于传入的子资金方，子借据编号等于传入的子借据编号
        subRepayPlanExample.createCriteria().andSubFundEqualTo(subFund).andSubLoanReceiptNoEqualTo(subLoanReceiptNo);
        // 设置查询结果按分期期号排序
        subRepayPlanExample.setOrderByClause("stage_no");
        // 执行查询，获取子借据还款计划持久化对象列表
        List<SubRepayPlan> subRepayPlans = subRepayPlanMapper.selectByExampleWithBLOBs(subRepayPlanExample);
        // 将持久化对象列表转换为业务对象列表并返回
        return subRepayPlans.stream().map(this::plan2ItemBo).collect(Collectors.toList());
    }

    /**
     * 根据订单编号和资金方查询子借据还款计划。
     *
     * @param orderNo 订单编号
     * @param fund    资金方
     * @return 子借据还款计划业务对象列表
     */
    public List<SubRepayPlanItemBo> querySubRepayPlanByOrderNo(String orderNo, String fund) {
        // 创建子借据还款计划查询条件对象
        SubRepayPlanExample subRepayPlanExample = new SubRepayPlanExample();
        // 设置查询条件：分期订单编号等于传入的订单编号，资金方等于传入的资金方
        subRepayPlanExample.createCriteria().andStageOrderNoEqualTo(orderNo).andFundEqualTo(fund);
        // 执行查询，获取子借据还款计划持久化对象列表
        List<SubRepayPlan> subRepayPlans = subRepayPlanMapper.selectByExampleWithBLOBs(subRepayPlanExample);
        // 将持久化对象列表转换为业务对象列表并返回
        return subRepayPlans.stream().map(this::plan2ItemBo).collect(Collectors.toList());
    }

    /**
     * 将子借据还款计划持久化对象转换为业务对象。
     *
     * @param repayPlan 子借据还款计划持久化对象
     * @return 子借据还款计划业务对象
     */
    private SubRepayPlanItemBo plan2ItemBo(SubRepayPlan repayPlan) {
        // 创建子借据还款计划业务对象
        SubRepayPlanItemBo subRepayPlanItemBo = new SubRepayPlanItemBo();
        // 将持久化对象的属性复制到业务对象
        BeanUtils.copyProperties(repayPlan, subRepayPlanItemBo);
        return subRepayPlanItemBo;
    }

    /**
     * 批量插入子借据分期计划。
     *
     * @param subRepayPlanItemBos 子借据分期计划业务对象列表
     */
    public void batchInsertSubRepayPlan(List<SubRepayPlanItemBo> subRepayPlanItemBos) {
        try {
            // 将业务对象列表转换为持久化对象列表
            List<SubRepayPlan> repayPlanList = subRepayPlanItemBos.stream().map(this::itemBo2Plan).collect(Collectors.toList());
            // 调用映射器的批量插入方法
            subRepayPlanMapper.batchInsertSubRepayPlan(repayPlanList);
        } catch (Exception e) {
            // 记录子借据分期落数处理异常日志
            log.warn("子借据分期落数处理异常", e);
            throw e;
        }
    }

    /**
     * 将子借据分期计划业务对象转换为持久化对象。
     *
     * @param itemBo 子借据分期计划业务对象
     * @return 子借据分期计划持久化对象
     */
    private SubRepayPlan itemBo2Plan(SubRepayPlanItemBo itemBo) {
        // 创建子借据分期计划持久化对象
        SubRepayPlan repayPlan = new SubRepayPlan();
        // 将业务对象的属性复制到持久化对象
        BeanUtils.copyProperties(itemBo, repayPlan);
        return repayPlan;
    }

    /**
     * 变更还款计划。
     *
     * @param repayPlanItemList 还款计划业务对象列表
     */
    public void updateRepayPlan(List<SubRepayPlanItemBo> repayPlanItemList) {
        try {
            // 将业务对象列表转换为持久化对象列表
            List<SubRepayPlan> repayPlanList = repayPlanItemList.stream().map(this::itemBo2Plan).collect(Collectors.toList());
            // 遍历持久化对象列表，逐个更新还款计划
            for (SubRepayPlan repayPlan : repayPlanList) {
                // 创建子借据还款计划查询条件对象
                SubRepayPlanExample example = new SubRepayPlanExample();
                // 设置更新条件：子借据编号等于当前持久化对象的子借据编号，子资金方等于当前持久化对象的子资金方
                example.createCriteria()
                        .andSubLoanReceiptNoEqualTo(repayPlan.getSubLoanReceiptNo())
                        .andSubFundEqualTo(repayPlan.getSubFund())
                        .andStageNoEqualTo(repayPlan.getStageNo());
                // 调用映射器的选择性更新方法
                subRepayPlanMapper.updateByExampleSelective(repayPlan, example);
            }
        } catch (Exception e) {
            // 记录二清处理异常日志
            log.warn("二清处理异常", e);
            throw e;
        }
    }
}
