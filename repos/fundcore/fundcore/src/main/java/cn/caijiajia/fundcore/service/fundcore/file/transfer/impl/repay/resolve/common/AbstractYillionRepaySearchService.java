package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.common;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.IntStream;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;
import static java.util.stream.Collectors.*;

/**
 * 亿联银行查询基类
 *
 * @Author wangjingyuan
 * @Date 2020/6/17 11:07 上午
 * @Version 1.0
 **/
@Slf4j
public abstract class AbstractYillionRepaySearchService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private TransLogMapper transLogMapper;

    private static final int NUM_PER_PAGE = 50;

    // 需要过滤掉的订单
    private static final List<String> assetId = Arrays.asList("YILLION_ZHX_YXDD","YLYXBANK_ZHX");

    /**
     * 获取提前结清还款结果
     *
     * @param execDt
     * @return
     */
    protected List<StagePlan> getAdvanceRepayPlan(Date execDt) {
        // 提前结清
        List<StagePlan> results = Lists.newArrayList();
        List<String> orderNos = getAdvanceRepayOrders(execDt);
        if (orderNos.size() > 0) {
            // 分页查询提前结清订单
            boolean hasRemaining = true;
            int curIdx = 0;
            while (hasRemaining) {
                // 计算索引及结束标识
                int nextIdx = curIdx + NUM_PER_PAGE;
                if (nextIdx >= orderNos.size()) {
                    nextIdx = orderNos.size();
                    hasRemaining = false;
                }
                // 获取本次查询的订单号列表
                List<String> subList = orderNos.subList(curIdx, nextIdx);
                results.addAll(getAdvanceRepayPlanInner(subList, execDt));
                // 将结尾索引设置为新的起始索引（翻页）
                curIdx = nextIdx;
            }
        }
        return results;
    }

    /**
     * 查询提前结清还款计划
     *
     * @param subList
     * @param execDt
     * @return
     */
    private List<StagePlan> getAdvanceRepayPlanInner(List<String> subList, Date execDt) {
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoIn(subList)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                // 实还日期在当前日期之后（未逾期或未到期）
                .andRepayDateGreaterThan(execDt)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andAssetIdNotIn(assetId);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExampleWithBLOBs(example);
        // 可用于提前结清的订单列表（已经获取到分账信息的还款计划）
        List<String> filterStageOrderNos = stagePlans.stream()
                .filter(stagePlan -> !Strings.isNullOrEmpty(stagePlan.getExtraParam()))
                .map(StagePlan::getStageOrderNo)
                // 判断存在已到期未结清订单
                .filter(stageOrderNo -> {
                    StagePlanExample example1 = new StagePlanExample();
                    example1.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                            .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                            // 实还日期在当前日期之前（逾期或到期未还）
                            .andRepayDateLessThanOrEqualTo(execDt)
                            .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                    List<StagePlan> unPayOffStagePlans = stagePlanMapper.selectByExample(example1);
                    log.info("订单{}{}已到期未结清期次", stageOrderNo, unPayOffStagePlans.size() <= 0 ? "不存在" : "存在");
                    return unPayOffStagePlans.size() <= 0;
                })
                .collect(toList());
        // 整合
        List<StagePlan> result = combineStagePlan(stagePlans, filterStageOrderNos);
        return result;
    }

    /**
     * 获取提前结清还款结果
     *
     * @param execDt
     * @return
     */
    private List<String> getAdvanceRepayOrders(Date execDt) {
        StageOrderExample orderExample = new StageOrderExample();
        StageOrderExample.Criteria criteria = orderExample.createCriteria()
                .andHbStatusEqualTo(StageOrderStatus.PAY_OFF.toString())
                .andFundStatusEqualTo(StageOrderStatus.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andAssetIdNotIn(assetId);
        // 亿联结清按照时间维度的开关
        if (Boolean.valueOf(configs.getLprSwitch().get(BankEnum.YILLION.name()))) {
            criteria.andSettleUpAtBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                    new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate());
        }
        List<StageOrder> stageOrders = stageOrderMapper.selectByExample(orderExample);
        List<String> orderNos = stageOrders.stream().map(StageOrder::getStageOrderNo).collect(toList());
        return orderNos;
    }

    /**
     * 获取正常还款&逾期
     *
     * @param execDt
     * @return
     */
    protected List<StagePlan> getNormalRepayPlan(Date execDt) {
        List<StagePlan> results = Lists.newArrayList();
        Integer repayGraceDay = configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal());
        // 超过理赔期的还款计划（逾期）
        StagePlanExample exampleOverDue = new StagePlanExample();
        exampleOverDue.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                // 已逾期还款（超过宽限期）
                .andRepayDateLessThan(new DateTime(execDt).minusDays(repayGraceDay).toDate())
                // 还呗还款日属于当天
                .andHbRepaidTimeBetween(execDt, new DateTime(execDt).plusDays(1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andAssetIdNotIn(assetId);
        List<StagePlan> stagePlansOverDue = stagePlanMapper.selectByExample(exampleOverDue);
        results.addAll(combineStagePlan(stagePlansOverDue, null, true));

        // 到期扣款或宽限期内的还款
        StagePlanExample example = new StagePlanExample();
        example.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                // 到期还款或宽限期内
                .andRepayDateBetween(new DateTime(execDt).minusDays(repayGraceDay).toDate(), execDt)
                // 还呗还款日早于当天日期
                .andHbRepaidTimeLessThan(new DateTime(execDt).plusDays(1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andAssetIdNotIn(assetId);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(example);
        results.addAll(combineStagePlan(stagePlans, null));
        return results;
    }

    /**
     * 整合并过滤还款计划
     *
     * @param stagePlans
     * @param orderNos
     * @return
     */
    private List<StagePlan> combineStagePlan(List<StagePlan> stagePlans, List<String> orderNos) {
        return combineStagePlan(stagePlans, orderNos, false);
    }

    /**
     * 整合并过滤还款计划
     *
     * @param stagePlans
     * @param orderNos   须保留的还款订单
     * @param isOverDue  是否逾期
     * @return
     */
    private List<StagePlan> combineStagePlan(List<StagePlan> stagePlans, List<String> orderNos, boolean isOverDue) {
        final List<String> finalOrderNos = orderNos;
        // 根据订单号汇总还款计划
        Map<String, List<StagePlan>> orderMap = stagePlans.stream().collect(groupingBy(StagePlan::getStageOrderNo));

        Set<StagePlan> facadeStagePlans = orderMap.entrySet().stream()
                // 过滤不需要创建的信息
                .filter(entry -> {
                    if (CollectionUtils.isEmpty(finalOrderNos)
                            || finalOrderNos.contains(entry.getKey())) {
                        return true;
                    } else {
                        log.warn("订单" + entry.getKey() + "被过滤，详情:" + JSON.toJSONString(entry.getValue()));
                        return false;
                    }
                })
                // 封装新的还款计划
                .map(entry -> {
                    String orderNo = entry.getKey();
                    List<Integer> stageNos = entry.getValue().stream().map(StagePlan::getStageNo).collect(toList());
                    // 非逾期的还款计划
                    if (!isOverDue) {
                        StagePlan stagePlan = encapsulateFacadePlan(orderNo, stageNos);
                        return Lists.newArrayList(stagePlan);
                    }
                    // 逾期的还款计划
                    else {
                        List<TransLog> transLogs = transLogMapper.selectByOrderNoAndStageNos(orderNo,
                                TransType.REPAY.name(), TransResultStatus.SUCCESS.name(), stageNos);
                        return transLogs.stream()
                                .map(transLog -> {
                                    List<Integer> curStageNos = IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                                            .boxed().collect(toList());
                                    return encapsulateFacadePlan(orderNo, curStageNos);
                                })
                                .collect(toList());
                    }
                })
                .flatMap(List::stream)
                .collect(toSet());
        return Lists.newArrayList(facadeStagePlans);
    }

    /**
     * 封装门面还款计划
     *
     * @param orderNo
     * @param curStageNos
     * @return
     */
    private StagePlan encapsulateFacadePlan(String orderNo, List<Integer> curStageNos) {
        String stageOrderWithStageList = Joiner.on(SPLIT_SYMBOL_2)
                .join(orderNo, Joiner.on(SPLIT_SYMBOL_2).join(curStageNos));
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo(stageOrderWithStageList);
        Integer maxStageNo = curStageNos.stream().max(Integer::compareTo).get();
        stagePlan.setStageNo(maxStageNo);
        return stagePlan;
    }

}
