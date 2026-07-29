package cn.caijiajia.fundcore.service.fundcore.clearing;

import cn.caijiajia.fundcore.bo.clearing.ClearingFixJobBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.RepayPlan;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.mapper.RepayPlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/9
 * @desc 还款计划表  统计原始应还、优惠、应还、已还/应结、未还/剩余、实结、减免
 * <p>
 * 【注意】所有修改操作 见ClearingRepayRepository
 * 修改操作统一入口，请勿直接侵入到当前service
 **/
@Slf4j
@Service
public class RepayPlanService {


    @Autowired
    private RepayPlanMapper repayPlanMapper;

    /**
     * 保存原始应还（本金、利息、保费、手续费）
     * 保存应还（本金、利息、保费、手续费）
     *
     * @param repayPlanItemList
     */
    public void initRepayPlan(List<RepayPlanItemBo> repayPlanItemList) {
        try {
            List<RepayPlan> repayPlanList = repayPlanItemList.stream().map(repayPlanItem -> itemBo2Plan(repayPlanItem)).collect(Collectors.toList());

            repayPlanMapper.batchInsertRepayPlan(repayPlanList);
        } catch (Exception e) {
            log.warn("二清处理异常", e);
            e.printStackTrace();
        }
    }


    /**
     * 变更还款计划
     *
     * @param repayPlanItemList
     */
    public void updateRepayPlan(List<RepayPlanItemBo> repayPlanItemList) {

        try {
            List<RepayPlan> repayPlanList = repayPlanItemList.stream().map(repayPlanItem -> itemBo2Plan(repayPlanItem)).collect(Collectors.toList());

            for (RepayPlan repayPlan : repayPlanList) {
                RepayPlanExample example = new RepayPlanExample();
                example.createCriteria()
                        .andOrderIdEqualTo(repayPlan.getOrderId())
                        .andStageOrderNoEqualTo(repayPlan.getStageOrderNo())
                        .andStagePlanNoEqualTo(repayPlan.getStagePlanNo());
                repayPlanMapper.updateByExampleSelective(repayPlan, example);
            }
        } catch (Exception e) {
            log.warn("二清处理异常", e);
            e.printStackTrace();
        }

    }


    /**
     * 根据订单ID 获取最新的还款计划信息
     *
     * @param orderId
     * @return
     */
    public List<RepayPlanItemBo> listRepayPlan(Long orderId) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andOrderIdEqualTo(orderId);
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return Lists.newArrayList();
        }
        return repayPlanList.stream().map(repayPlan -> plan2ItemBo(repayPlan)).collect(Collectors.toList());
    }

    /**
     * 根据订单号 获取最新的还款计划信息
     *
     * @param stageOrderNo
     * @param bank
     * @return
     */
    public List<RepayPlanItemBo> listRepayPlan(String stageOrderNo, String bank) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andFundEqualTo(bank);
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return Lists.newArrayList();
        }
        return repayPlanList.stream().map(repayPlan -> plan2ItemBo(repayPlan)).collect(Collectors.toList());
    }


    /**
     * 变更还款计划
     *
     * @param repayPlanItemBo
     */
    public void updateRepayPlan(RepayPlanItemBo repayPlanItemBo) {
        try {
            RepayPlan repayPlan = itemBo2Plan(repayPlanItemBo);
            RepayPlanExample example = new RepayPlanExample();
            example.createCriteria()
                    .andOrderIdEqualTo(repayPlan.getOrderId())
                    .andStagePlanNoEqualTo(repayPlan.getStagePlanNo());
            repayPlanMapper.updateByExampleSelective(repayPlan, example);
        } catch (Exception e) {
            log.warn("二清处理异常", e);
            e.printStackTrace();
        }

    }


    /**
     * 变更还款计划
     *
     * @param repayPlanItemBo
     */
    public void updateRepayPlanNotSelective(RepayPlanItemBo repayPlanItemBo) {
        try {
            RepayPlan repayPlan = itemBo2Plan(repayPlanItemBo);
            RepayPlanExample example = new RepayPlanExample();
            example.createCriteria()
                    .andOrderIdEqualTo(repayPlan.getOrderId())
                    .andStagePlanNoEqualTo(repayPlan.getStagePlanNo());
            repayPlanMapper.updateNotSelectiveByExample(repayPlan, example);
        } catch (Exception e) {
            throw e;

        }

    }


    /**
     * 根据订单号 获取最新的还款计划信息
     *
     * @param stageOrderNo
     * @param bank
     * @return
     */
    public List<RepayPlanItemBo> listRepayPlanByStage(String stageOrderNo, String bank, Integer stageNo) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andFundEqualTo(bank)
                .andStageNoEqualTo(stageNo);
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return Lists.newArrayList();
        }
        return repayPlanList.stream().map(repayPlan -> plan2ItemBo(repayPlan)).collect(Collectors.toList());
    }

    /**
     * 根据借据号和期数 获取最新的还款计划信息
     *
     * @param orderNo
     * @param stageNo
     * @return
     */
    public RepayPlanItemBo getRepayPlanByOrderNo(String orderNo, Integer stageNo) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(stageNo);
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return null;
        }
        return plan2ItemBo(repayPlanList.get(0));
    }


    /**
     * 根据借据号和期数 获取最新的还款计划信息
     *
     * @param orderNo
     * @param stageNos
     * @return
     */
    public List<RepayPlanItemBo> listRepayPlanByOrderNo(String orderNo, List<Integer> stageNos) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoIn(stageNos);
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return null;
        }
        return repayPlanList.stream().map(repayPlan -> plan2ItemBo(repayPlan)).collect(Collectors.toList());
    }


    /**
     * 根据订单ID和期数 获取最新的还款计划信息
     *
     * @param orderId
     * @param stageNo
     * @return
     */
    public RepayPlanItemBo getRepayPlan(Long orderId, Integer stageNo) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andOrderIdEqualTo(orderId).andStageNoEqualTo(stageNo);
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return null;
        }
        return plan2ItemBo(repayPlanList.get(0));
    }

    /**
     * 清除  还款计划记录
     *
     * @param orderId
     * @return
     */
    public int clearRepayPlan(long orderId) {
        RepayPlanExample example = new RepayPlanExample();
        example.createCriteria().andOrderIdEqualTo(orderId);
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return 0;
        }
        return repayPlanMapper.deleteByExample(example);
    }

    private RepayPlan itemBo2Plan(RepayPlanItemBo itemBo) {
        RepayPlan repayPlan = new RepayPlan();
        BeanUtils.copyProperties(itemBo, repayPlan);
        repayPlan.setRsv1(itemBo.getLastReconDate());
        repayPlan.setRsv2(itemBo.getRepaidDate());
        // 针对hold账的订单，打一个应推送日期
        repayPlan.setRsv3(itemBo.getDuePushDate());
        return repayPlan;
    }

    private RepayPlanItemBo plan2ItemBo(RepayPlan repayPlan) {
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(repayPlan, repayPlanItemBo);
        repayPlanItemBo.setLastReconDate(repayPlan.getRsv1());
        repayPlanItemBo.setRepaidDate(repayPlan.getRsv2());
        repayPlanItemBo.setRepayPlanId(repayPlan.getId());
        repayPlanItemBo.setDuePushDate(repayPlan.getRsv3());
        return repayPlanItemBo;
    }

    public List<RepayPlanItemBo> listRepayPlanByBo(ClearingFixJobBo clearingFixJobBo) {

        RepayPlanExample repayPlanExample = new RepayPlanExample();
        RepayPlanExample.Criteria criteria = repayPlanExample.createCriteria();
        if (!CollectionUtils.isEmpty(clearingFixJobBo.getStageOrderNoList())) {
            criteria.andStageOrderNoIn(clearingFixJobBo.getStageOrderNoList());
        }
        criteria.andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        if (clearingFixJobBo.getFundStatus() != null) {
            criteria.andFundStatusEqualTo(clearingFixJobBo.getFundStatus().byteValue());
        } else {
            criteria.andFundStatusNotEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
        }
        if (!StringUtils.isEmpty(clearingFixJobBo.getStartDate())) {
            criteria.andFundRepaidTimeGreaterThanOrEqualTo(DateUtils.stringToDate(clearingFixJobBo.getStartDate(), DateStyle.YYYY_MM_DD));
        }
        if (!StringUtils.isEmpty(clearingFixJobBo.getEndDate())) {
            criteria.andFundRepaidTimeGreaterThanOrEqualTo(DateUtils.stringToDate(clearingFixJobBo.getEndDate(), DateStyle.YYYY_MM_DD));
        }
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return Lists.newArrayList();
        }
        return repayPlanList.stream().map(repayPlan -> plan2ItemBo(repayPlan)).collect(Collectors.toList());
    }

    public void deletePlansByOrderNo(String stageOrderNo) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo);
        repayPlanMapper.deleteByExample(repayPlanExample);
    }

    public List<RepayPlanItemBo> getActualAmountDiffPlan(String fund, Date fundRepayDateStart, Date fundRepayDateEnd, List<String> stageOrderNos) {
        Map<String, Object> parameterMap = new HashMap<>(4);
        parameterMap.put("fund", fund);
        parameterMap.put("fundRepayDateStart", fundRepayDateStart);
        parameterMap.put("fundRepayDateEnd", fundRepayDateEnd);
        if (!CollectionUtils.isEmpty(stageOrderNos)) {
            parameterMap.put("stageOrdersNos", stageOrderNos);
        }

        List<RepayPlan> repayPlanList = repayPlanMapper.getActualAmountDiffRepayPlan(parameterMap);
        if (!CollectionUtils.isEmpty(repayPlanList)) {
            return repayPlanList.stream().map(plan -> plan2ItemBo(plan)).collect(Collectors.toList());
        }
        return null;
    }

    /**
     * 根据借据号和期数 获取最新的还款计划信息
     *
     * @param repayPlanExample
     * @return
     */
    public List<RepayPlanItemBo> listBlobByExample(RepayPlanExample repayPlanExample) {
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return null;
        }
        return repayPlanList.stream().map(repayPlan -> plan2ItemBo(repayPlan)).collect(Collectors.toList());
    }



    /**
     * 根据借据号和期数 获取最新的还款计划信息
     *
     * @param repayPlanExample
     * @return
     */
    public List<RepayPlanItemBo> listByExample(RepayPlanExample repayPlanExample) {
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExample(repayPlanExample);
        if (CollectionUtils.isEmpty(repayPlanList)) {
            return null;
        }
        return repayPlanList.stream().map(repayPlan -> plan2ItemBo(repayPlan)).collect(Collectors.toList());
    }



    /**
     * 根据订单号获取代偿回购订单
     *
     * @param orders
     * @param bank
     * @return
     */
    public List<RepayPlan> listByOrders(List<String> orders, String bank) {
        ArrayList<String> markings = new ArrayList<>();
        markings.add(ClearingRepayLabelEnum.COMPENSATORY.getCode());
        markings.add(ClearingRepayLabelEnum.BUYBACK.getCode());
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andStageOrderNoIn(orders).andFundEqualTo(bank).andActualLabelIn(markings);
        return repayPlanMapper.selectByExample(repayPlanExample);
    }

    /**
     * 根据资方还款时间获取代偿回购订单
     *
     * @param strDate
     * @param endDate
     * @param bank
     * @return
     */
    public List<RepayPlan> listByDateAndActualLabel(Date strDate, Date endDate, String bank) {
        ArrayList<String> markings = new ArrayList<>();
        markings.add(ClearingRepayLabelEnum.COMPENSATORY.getCode());
        markings.add(ClearingRepayLabelEnum.BUYBACK.getCode());
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andFundRepaidTimeBetween(strDate, endDate).andActualLabelIn(markings).andFundEqualTo(bank);
        return repayPlanMapper.selectByExample(repayPlanExample);
    }

    /**
     * 根据资方还款时间获取代偿回购订单增加资金包维度
     * @param strDate
     * @param endDate
     * @param bank
     * @return
     */
    public List<RepayPlan> listByDateAndActualLabel(Date strDate, Date endDate, String bank,String assetId) {
        ArrayList<String> markings = new ArrayList<>();
        markings.add(ClearingRepayLabelEnum.COMPENSATORY.getCode());
        markings.add(ClearingRepayLabelEnum.BUYBACK.getCode());
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andFundRepaidTimeBetween(strDate,endDate).andActualLabelIn(markings).andFundEqualTo(bank).andAssetIdEqualTo(assetId);
        return repayPlanMapper.selectByExample(repayPlanExample);
    }

    /**
     * 获取代偿的还款计划列表
     *
     * @param bank
     * @param stageOrderNo
     * @return
     */
    public List<RepayPlan> listByDateAndActualLabel(String bank, List<String> stageOrderNo) {
        ArrayList<String> markings = new ArrayList<>();
        markings.add(ClearingRepayLabelEnum.COMPENSATORY.getCode());
        markings.add(ClearingRepayLabelEnum.BUYBACK.getCode());
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria()
                .andActualLabelIn(markings)
                .andFundEqualTo(bank)
                .andStageOrderNoIn(stageOrderNo);
        return repayPlanMapper.selectByExample(repayPlanExample);
    }


    /**
     * 根据订单号和期数查询代偿的还款计划
     *
     * @param bank
     * @param stageOrderNo
     * @param stageNo
     * @return
     */
    public List<RepayPlan> selectRepayPlanByParams(String bank, String stageOrderNo, Integer stageNo) {
        ArrayList<String> markings = new ArrayList<>();
        markings.add(ClearingRepayLabelEnum.COMPENSATORY.getCode());
        markings.add(ClearingRepayLabelEnum.BUYBACK.getCode());
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria()
                .andActualLabelIn(markings)
                .andFundEqualTo(bank)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andStageNoEqualTo(stageNo);
        return repayPlanMapper.selectByExample(repayPlanExample);
    }

    public int repayPlanAdvanceCount(Date date) {
        return repayPlanMapper.countByExample(createRepayPlanExample(date));
    }

    public List<RepayPlan> getRepayPlanAdvanceList(Date date, Integer begin, Integer limit) {
        RepayPlanExample repayPlanExample = createRepayPlanExample(date);
        if (begin != null && limit != null) {
            repayPlanExample.setOrderByClause("id limit " + begin + "," + limit);
        }
        return repayPlanMapper.selectByExample(repayPlanExample);
    }

    public void clearDebtInfo(String fund, Long id) {
        repayPlanMapper.clearDebtInfo(fund, id);
    }


    private RepayPlanExample createRepayPlanExample(Date realDate) {
        String dateStr = DateUtils.dateToString(realDate, DateStyle.YYYY_MM_DD);
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andRsv3EqualTo(dateStr)
                .andFundStatusEqualTo(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        return repayPlanExample;
    }

    /**
     * 根据stageOrderNo列表，查询分期计划
     * @param stageOrderNoList 订单号列表
     * @return List<StagePlan> 分期计划列表
     */
    public List<RepayPlan> listRepayPlanByStageOrderNoList(List<String> stageOrderNoList) {
        if (stageOrderNoList == null || stageOrderNoList.isEmpty()) {
            return new ArrayList<>();
        }
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria().andStageOrderNoIn(stageOrderNoList);
        return repayPlanMapper.selectByExample(repayPlanExample);
    }

    /**
     * 查询订单下fund_status未结清(NOT_REPAY/PART_REPAY)的还款计划
     */
    public List<RepayPlan> listUnsettledByOrder(String bank, String stageOrderNo) {
        List<Byte> unsettledCodes = Arrays.asList(
                ClearingRepayPlanStatusEnum.NOT_REPAY.getCode(),
                ClearingRepayPlanStatusEnum.PART_REPAY.getCode());
        RepayPlanExample example = new RepayPlanExample();
        example.createCriteria()
                .andFundEqualTo(bank)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andFundStatusIn(unsettledCodes);
        return repayPlanMapper.selectByExample(example);
    }

}
