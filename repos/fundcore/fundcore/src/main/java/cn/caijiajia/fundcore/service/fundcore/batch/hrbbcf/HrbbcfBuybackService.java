package cn.caijiajia.fundcore.service.fundcore.batch.hrbbcf;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonBuyBackService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.hrbbcf.HrbbcfRepaySuccessMqService;
import cn.caijiajia.fundcore.util.BuyBackCutUtil;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@SupportBank(BankEnum.HRBBCF)
public class HrbbcfBuybackService extends CommonBuyBackService {

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private HrbbcfRepaySuccessMqService hrbbcfRepaySuccessMqService;

    @Autowired
    protected StagePlanMapper stagePlanMapper;

    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(buildBuyBackExample(date));
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = buildBuyBackExample(date);
        stagePlanExample.setOrderByClause("id asc limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.forEach(stagePlan -> handleTaskByOrderNo(stagePlan.getStageOrderNo(), date));
    }

    /**
     * 回购捞单（REQ-34927，仿 MarginService.getMarginPlanList）。
     * repay_date 区间 = [执行日 - buyBackPeriod - maxCompensateDay, 执行日 - buyBackPeriod]，多天回查防某天 JOB 没跑漏单。
     * 分支①：未还款（hb=LENDING、fund=LENDING）。
     * 分支②：客户在信息流推送截止后还款、被拦，资方仍未结清（hb=PAY_OFF、fund=LENDING、hb_repaid_time≥执行日-1）；
     *        漏这支会导致截止后还的款回购捞不到、资方一直挂账 LENDING 结不掉。
     */
    private StagePlanExample buildBuyBackExample(Date date) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Integer buyBackDay = repayConfigs.getBuyBackPeriod().get(bank);
        Date calculateRepayDate = new DateTime(date).plusDays(0 - buyBackDay).withTimeAtStartOfDay().toDate();
        // 多天回查：扩到 [calculateRepayDate - maxCompensateDay, calculateRepayDate]，防某天 JOB 没跑漏单（仿 MarginService）
        Date startRepayDate = DateUtils.addDay(calculateRepayDate, 0 - configs.getMaxCompensateDay());
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andRepayDateBetween(startRepayDate, calculateRepayDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(bank);
        stagePlanExample.or().andRepayDateBetween(startRepayDate, calculateRepayDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbRepaidTimeGreaterThanOrEqualTo(DateUtils.addDay(date, -1))
                .andFundEqualTo(bank);
        return stagePlanExample;
    }

    @Override
    public void handleTaskByOrderNo(String orderNo) {
        handleTaskByOrderNo(orderNo, null);
    }

    public void handleTaskByOrderNo(String orderNo, Date date) {
        if (date == null) {
            date = new Date();
        }
        // 切量：只回购 X 日起放款的新订单；非回购订单(老/现订单)直接不回购，防止启用当天误回购漏代偿的老单
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (stageOrder == null || !BuyBackCutUtil.isBuyBackOrder(configs, stageOrder)) {
            return;
        }
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        List<StagePlan> filterStagePlan = stagePlans.stream().filter(stagePlan ->
                StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())).collect(Collectors.toList());
        Integer buyBackDay = repayConfigs.getBuyBackPeriod().get(DbKeyThreadlocalStore.getBankThreadLocal());
        if (CollectionUtils.isNotEmpty(filterStagePlan)) {
            filterStagePlan.sort(Comparator.comparingInt(StagePlan::getStageNo));
            filterStagePlan.get(0).getRepayDate();
            if (DateUtils.getIntervalDays(date, filterStagePlan.get(0).getRepayDate()) >= buyBackDay) {
                Map<String, Integer> resultMap = Maps.newHashMap();
                resultMap.put(RepayCheckEnum.BUY_BACK.name(), 1);
                hrbbcfRepaySuccessMqService.createAndRunRepayBizFlowTask(hrbbcfRepaySuccessMqService.buildRepaySuccessInfo(filterStagePlan.get(0)), null, filterStagePlan, resultMap, TransType.BUY_BACK.name());
            }
        }
    }

    /**
     * 哈银消费临时回购24%以上订单采用
     * 20220720 lh REQ-19217
     */
    public void handleTaskByOrderNoTemp(String orderNo, Date date) {
        if (date == null) {
            date = new Date();
        }
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        List<StagePlan> filterStagePlan = stagePlans.stream().filter(stagePlan ->
                StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())).collect(Collectors.toList());
        Integer buyBackDay = repayConfigs.getBuyBackPeriod().get(DbKeyThreadlocalStore.getBankThreadLocal());
        if (CollectionUtils.isNotEmpty(filterStagePlan)) {
            filterStagePlan.sort(Comparator.comparingInt(StagePlan::getStageNo));
            filterStagePlan.get(0).getRepayDate();
            Map<String, Integer> resultMap = Maps.newHashMap();
            resultMap.put(RepayCheckEnum.BUY_BACK.name(), 1);
            //分三种情况 逾期:1超过配置85天,传01 2.未超过配置85天 传02. 3.未逾期 传02
            if (((DateUtils.getIntervalDays(date, filterStagePlan.get(0).getRepayDate())) >= buyBackDay)
                    && (filterStagePlan.get(0).getRepayDate().before(date))) {
                resultMap.put(RepayCheckEnum.BUY_BACK_EARLIER.name(), 1);  //01
            }
            hrbbcfRepaySuccessMqService.createAndRunRepayBizFlowTask(hrbbcfRepaySuccessMqService.buildRepaySuccessInfo(filterStagePlan.get(0)), null, filterStagePlan, resultMap, TransType.BUY_BACK.name());
        }
    }
}
