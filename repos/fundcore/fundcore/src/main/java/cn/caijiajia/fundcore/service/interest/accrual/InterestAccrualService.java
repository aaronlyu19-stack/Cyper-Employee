package cn.caijiajia.fundcore.service.interest.accrual;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.InterestAccrualDetail;
import cn.caijiajia.fundcore.domain.InterestAccrualDetailExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.mapper.InterestAccrualDetailMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 应计利息业务服务
 * 负责应计利息的计算、保存和查询
 *
 * @author huchen
 * @date 2025/12/21
 */
@Slf4j
@Service
public class InterestAccrualService {

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private InterestAccrualDetailMapper interestAccrualDetailMapper;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Autowired
    private StageOrderService stageOrderService;

    private static final String LOCK_KEY = "InterestAccrual:%s:%s:%s";

    /**
     * 一年天数(按360天计算)
     */
    private static final int DAYS_PER_YEAR = 360;

    /**
     * 计算精度(保留小数点后15位用于中间计算)
     */
    private static final int CALCULATION_SCALE = 15;

    /**
     * 存储精度(四舍五入后存储)
     */
    private static final int STORAGE_SCALE = 2;

    /**
     * 放款成功后计算首日计提利息
     *
     * <p>业务规则：
     * <ul>
     *   <li>放款当日只对第1期计提利息</li>
     *   <li>其他期从上一期还款日次日开始计提，由定时任务触发</li>
     * </ul>
     *
     * @param stagePlans 分期计划列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void calculateLendDayAccrual(List<StagePlan> stagePlans) {
        // 查找第1期分期计划
        StagePlan firstStagePlan = stagePlans.stream()
                .filter(plan -> plan.getStageNo() != null && plan.getStageNo() == 1)
                .findFirst()
                .orElse(null);
        if (firstStagePlan == null) {
            log.warn("未找到第1期分期计划, stageOrderNo={}", stagePlans.get(0).getStageOrderNo());
            return;
        }
        // 获取借据号
        String loanReceiptNo = firstStagePlan.getLoanReceiptNo();
        // 只对第1期计提放款日利息
        try {
            calculateSingleStageAccrual(firstStagePlan, loanReceiptNo, LocalDate.now());
        } catch (Exception e) {
            log.warn("放款日计提失败, stageOrderNo={}, stageNo=1", firstStagePlan.getStageOrderNo(), e);
        }
    }

    /**
     * 计算单个分期的应计利息
     *
     * @param stagePlan 分期计划
     * @param loanReceiptNo 借据号
     * @param accrualDate 计提日期
     * @return 是否成功计算
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean calculateSingleStageAccrual(StagePlan stagePlan, String loanReceiptNo, LocalDate accrualDate) {
        try {
            // 1. 检查当日是否已计提
            if (isAccrualExist(stagePlan.getStageOrderNo(), stagePlan.getStageNo(), accrualDate)) {
                log.info("当日已计提，跳过, stageOrderNo={}, stageNo={}, accrualDate={}", stagePlan.getStageOrderNo(), stagePlan.getStageNo(), accrualDate);
                return false;
            }
            // 2. 获取资金成本年化利率
            BigDecimal fundInterestRate = getFundInterestRate(stagePlan.getStageOrderNo());
            if (fundInterestRate == null || fundInterestRate.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("资金成本年化利率无效，无法计提, stageOrderNo={}, fundInterestRate={}", stagePlan.getStageOrderNo(), fundInterestRate);
                return false;
            }
            // 3. 获取在贷余额（剩余本金）
            Integer outstandingPrincipal = calculateOutstandingPrincipal(stagePlan);
            if (outstandingPrincipal == null || outstandingPrincipal <= 0) {
                return false;
            }
            // 4. 获取前一日尾差
            BigDecimal previousTailDiff = getPreviousDayTailDiff(stagePlan.getStageOrderNo(), stagePlan.getStageNo(), accrualDate);
            // 5. 计算应计利息
            Integer accrualInterest = calculateAccrualInterest(stagePlan, outstandingPrincipal, fundInterestRate, previousTailDiff, accrualDate);
            // 6. 计算当日尾差
            BigDecimal currentTailDiff = calculateCurrentTailDiff(outstandingPrincipal, previousTailDiff, accrualInterest, fundInterestRate);
            // 7. 保存计提明细
            AccrualDetailBo bo = AccrualDetailBo.of(stagePlan, loanReceiptNo, accrualDate, outstandingPrincipal, accrualInterest, previousTailDiff, currentTailDiff, fundInterestRate);
            saveAccrualDetail(bo);
            return true;
        } catch (Exception e) {
            log.warn("计算单期计提利息异常, stageOrderNo={}, stageNo={}", stagePlan.getStageOrderNo(), stagePlan.getStageNo(), e);
            throw e;
        }
    }

    /**
     * 批量计算应计利息（定时任务调用）
     *
     * @param accrualDate 计提日期
     * @param fund 资方代码（可选，为空则查询所有郑州银行的分期）
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchCalculateAccrual(LocalDate accrualDate, String fund) {
        log.info("开始批量计算应计利息, accrualDate={}, fund={}", accrualDate, fund);
        try {
            // 1. 查询当月未结清的所有分期计划
            List<StagePlan> activeStagePlans = findActiveStagePlans(accrualDate, fund);
            if (CollectionUtils.isEmpty(activeStagePlans)) {
                log.info("未找到待计提的分期计划, accrualDate={}, fund={}", accrualDate, fund);
                return;
            }
            log.info("找到{}笔待计提分期, accrualDate={}, fund={}", activeStagePlans.size(), accrualDate, fund);
            // 2. 遍历每个分期进行计提
            int successCount = 0;
            int skipCount = 0;
            int failCount = 0;
            for (StagePlan stagePlan : activeStagePlans) {
                try {
                    // 获取借据号
                    String loanReceiptNo = stagePlan.getLoanReceiptNo();
                    if (StringUtils.isBlank(loanReceiptNo)) {
                        skipCount++;
                        continue;
                    }
                    boolean calculated = calculateSingleStageAccrual(stagePlan, loanReceiptNo, accrualDate);
                    if (calculated) {
                        successCount++;
                    } else {
                        skipCount++;
                    }
                } catch (Exception e) {
                    // 其他异常，记录并计入失败
                    log.warn("计算分期计提失败, stageOrderNo={}, stageNo={}", stagePlan.getStageOrderNo(), stagePlan.getStageNo(), e);
                    failCount++;
                }
            }
            log.info("批量计算应计利息完成, accrualDate={}, fund={}, 成功={}, 跳过={}, 失败={}", accrualDate, fund, successCount, skipCount, failCount);
        } catch (Exception e) {
            log.warn("批量计算应计利息异常, accrualDate={}, fund={}", accrualDate, fund, e);
            throw e;
        }
    }

    /**
     * 批量计算应计利息（分片模式）
     *
     * @param accrualDate 计提日期
     * @param fund 资方代码
     * @param shardingItem 当前分片序号（从0开始）
     * @param shardingTotal 总分片数
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchCalculateAccrualWithSharding(LocalDate accrualDate, String fund,
                                                   Integer shardingItem, Integer shardingTotal) {
        log.info("开始批量计算应计利息（分片模式）, accrualDate={}, fund={}, 分片={}/{}",
                accrualDate, fund, shardingItem, shardingTotal);
        try {
            // 1. 使用SQL层分片查询当月未结清的分期计划（直接在SQL层过滤分片）
            Date accrualDateAsDate = DateUtils.localDate2Date(accrualDate);
            List<StagePlan> shardingPlans = stagePlanMapper.selectActiveStagePlansForAccrualWithSharding(
                    fund, accrualDateAsDate, shardingItem, shardingTotal);

            if (CollectionUtils.isEmpty(shardingPlans)) {
                log.info("未找到待计提的分期计划, accrualDate={}, fund={}, 分片={}/{}",
                        accrualDate, fund, shardingItem, shardingTotal);
                return;
            }

            log.info("SQL层分片查询完成, 当前分片待计提数={}, accrualDate={}, fund={}, 分片={}/{}",
                    shardingPlans.size(), accrualDate, fund, shardingItem, shardingTotal);

            // 2. 遍历每个分期进行计提
            int successCount = 0;
            int skipCount = 0;
            int failCount = 0;
            int processedCount = 0;

            for (StagePlan stagePlan : shardingPlans) {
                try {
                    processedCount++;
                    // 每处理1000笔输出一次进度
                    if (processedCount % 1000 == 0) {
                        log.info("分片计提进度: {}/{}, 成功={}, 跳过={}, 失败={}, 分片={}/{}",
                                processedCount, shardingPlans.size(), successCount, skipCount, failCount,
                                shardingItem, shardingTotal);
                    }

                    // 获取借据号
                    String loanReceiptNo = stagePlan.getLoanReceiptNo();
                    if (StringUtils.isBlank(loanReceiptNo)) {
                        skipCount++;
                        continue;
                    }

                    boolean calculated = calculateSingleStageAccrual(stagePlan, loanReceiptNo, accrualDate);
                    if (calculated) {
                        successCount++;
                    } else {
                        skipCount++;
                    }
                } catch (Exception e) {
                    // 其他异常，记录并计入失败
                    log.warn("计算分期计提失败, stageOrderNo={}, stageNo={}, 分片={}/{}",
                            stagePlan.getStageOrderNo(), stagePlan.getStageNo(), shardingItem, shardingTotal, e);
                    failCount++;
                }
            }

            log.info("批量计算应计利息完成（分片模式）, accrualDate={}, fund={}, 分片={}/{}, 处理数={}, 成功={}, 跳过={}, 失败={}",
                    accrualDate, fund, shardingItem, shardingTotal, shardingPlans.size(), successCount, skipCount, failCount);
        } catch (Exception e) {
            log.error("批量计算应计利息异常（分片模式）, accrualDate={}, fund={}, 分片={}/{}",
                    accrualDate, fund, shardingItem, shardingTotal, e);
            throw e;
        }
    }

    /**
     * 查询活跃的分期计划（未结清）
     *
     * @param accrualDate 计提日期
     * @param fund 资方代码
     * @return 分期计划列表
     */
    private List<StagePlan> findActiveStagePlans(LocalDate accrualDate, String fund) {
        try {
            // 转换日期
            Date accrualDateAsDate = DateUtils.localDate2Date(accrualDate);
            // 调用Mapper查询
            List<StagePlan> stagePlans = stagePlanMapper.selectActiveStagePlansForAccrual(fund, accrualDateAsDate);
            log.info("查询到{}笔活跃分期, accrualDate={}, fund={}",
                    (stagePlans != null ? stagePlans.size() : 0), accrualDate, fund);
            return stagePlans;
        } catch (Exception e) {
            log.warn("查询活跃分期计划异常, accrualDate={}, fund={}", accrualDate, fund, e);
            throw e;
        }
    }

    /**
     * 获取资金成本年化利率
     *
     * @param stageOrderNo 分期订单号
     * @return 资金成本年化利率
     */
    private BigDecimal getFundInterestRate(String stageOrderNo) {
        try {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            if (stageOrder == null) {
                log.warn("订单不存在, stageOrderNo={}", stageOrderNo);
                return null;
            }
            return stageOrder.getFundInterestRate().divide(new BigDecimal("100"), CALCULATION_SCALE, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.warn("获取资金利率异常, stageOrderNo={}", stageOrderNo, e);
            return null;
        }
    }

    /**
     * 计算在贷余额
     *
     * <p>计算规则：
     * <ul>
     *   <li>累加当前期及之后所有未结清分期的本金</li>
     *   <li>已结清的分期（PAY_OFF状态）不计入</li>
     * </ul>
     *
     * @param currentStagePlan 当前分期计划
     * @return 在贷余额（单位：分）
     */
    private Integer calculateOutstandingPrincipal(StagePlan currentStagePlan) {
        try {
            String stageOrderNo = currentStagePlan.getStageOrderNo();
            Integer currentStageNo = currentStagePlan.getStageNo();

            // 获取所有分期计划
            List<StagePlan> allStagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
            if (CollectionUtils.isEmpty(allStagePlans)) {
                log.warn("未找到分期计划列表, stageOrderNo={}", stageOrderNo);
                return null;
            }
            // 计算在贷余额：累加当前期及之后所有未结清分期的本金
            int outstandingPrincipal = 0;
            for (StagePlan stagePlan : allStagePlans) {
                // 只计算当前期及之后的分期 | 跳过已结清的分期
                if (stagePlan.getStageNo() < currentStageNo || StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
                    continue;
                }
                // 累加本金
                int principal = stagePlan.getPrincipal() != null ? stagePlan.getPrincipal() : 0;
                outstandingPrincipal += principal;
            }
            return outstandingPrincipal;
        } catch (Exception e) {
            log.warn("计算在贷余额异常, stageOrderNo={}, stageNo={}", currentStagePlan.getStageOrderNo(), currentStagePlan.getStageNo(), e);
            return null;
        }
    }

    /**
     * 获取前一日尾差
     *
     * @param stageOrderNo 分期订单号
     * @param stageNo 期数
     * @param currentDate 当前日期
     * @return 前一日尾差
     */
    private BigDecimal getPreviousDayTailDiff(String stageOrderNo, Integer stageNo, LocalDate currentDate) {
        try {
            LocalDate previousDate = currentDate.minusDays(1);
            Date previousDateAsDate = DateUtils.localDate2Date(previousDate);
            InterestAccrualDetailExample example = new InterestAccrualDetailExample();
            example.createCriteria()
                    .andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoEqualTo(stageNo)
                    .andAccrualDateEqualTo(previousDateAsDate);
            List<InterestAccrualDetail> details = interestAccrualDetailMapper.selectByExample(example);
            if (CollectionUtils.isNotEmpty(details)) {
                BigDecimal tailDiff = details.get(0).getCurrentTailDiff();
                return tailDiff != null ? tailDiff : BigDecimal.ZERO;
            }
        } catch (Exception e) {
            log.warn("获取前一日尾差异常, stageOrderNo={}, stageNo={}, currentDate={}", stageOrderNo, stageNo, currentDate, e);
        }
        return BigDecimal.ZERO;
    }

    /**
     * 计算当日尾差
     *
     * @param outstandingPrincipal 在贷余额（单位：分）
     * @param previousTailDiff 前一日尾差（单位：分）
     * @param accrualInterestRound 四舍五入后的计提利息（单位：分）
     * @param annualRate 资金成本年化利率
     * @return 当日尾差（单位：分）
     */
    private BigDecimal calculateCurrentTailDiff(Integer outstandingPrincipal, BigDecimal previousTailDiff, Integer accrualInterestRound, BigDecimal annualRate) {
        // 1. 本金（分）
        BigDecimal principalInCents = new BigDecimal(outstandingPrincipal);

        // 2. 计算日利率 = 年利率 / 360
        BigDecimal dailyRate = annualRate.divide(new BigDecimal("360"), CALCULATION_SCALE, RoundingMode.HALF_UP);

        // 3. 计算理论计提利息（分）= 本金（分） × 日利率
        BigDecimal theoreticalInterest = principalInCents.multiply(dailyRate);

        // 4. 加上前一日尾差（分）
        BigDecimal totalInterest = theoreticalInterest.add(previousTailDiff);

        // 5. 四舍五入后的利息（分）
        BigDecimal accrualInterestInCents = new BigDecimal(accrualInterestRound);

        // 6. 当日尾差（分）= 总利息 - 四舍五入后的利息
        return totalInterest.subtract(accrualInterestInCents);
    }

    /**
     * 保存计提明细
     *
     * @param bo 应计利息明细BO
     */
    private void saveAccrualDetail(AccrualDetailBo bo) {
        InterestAccrualDetail detail = new InterestAccrualDetail();
        detail.setStageOrderNo(bo.stagePlan.getStageOrderNo());
        detail.setLoanReceiptNo(bo.loanReceiptNo);
        detail.setStageNo(bo.stagePlan.getStageNo());
        detail.setAccrualDate(DateUtils.localDate2Date(bo.accrualDate));
        detail.setPrincipalBalance(bo.outstandingPrincipal);
        detail.setAccrualInterestRound(bo.accrualInterest);
        detail.setPreviousTailDiff(bo.previousTailDiff);
        detail.setCurrentTailDiff(bo.currentTailDiff);
        detail.setFundInterestRate(bo.fundInterestRate);
        detail.setCreatedAt(new Date());
        detail.setUpdatedAt(new Date());
        interestAccrualDetailMapper.insertSelective(detail);
    }

    /**
     * 检查当日是否已计提
     */
    private boolean isAccrualExist(String stageOrderNo, Integer stageNo, LocalDate accrualDate) {
        try {
            Date accrualDateAsDate = DateUtils.localDate2Date(accrualDate);
            InterestAccrualDetailExample example = new InterestAccrualDetailExample();
            example.createCriteria()
                    .andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoEqualTo(stageNo)
                    .andAccrualDateEqualTo(accrualDateAsDate);
            int count = interestAccrualDetailMapper.countByExample(example);
            return count > 0;
        } catch (Exception e) {
            log.error("检查计提记录异常, stageOrderNo={}, stageNo={}, accrualDate={}",
                    stageOrderNo, stageNo, accrualDate, e);
            return false;
        }
    }

    /**
     * 查询某个分期的累计计提利息（包含今日）
     * 如果今日尚未计提，则自动触发当日计提
     *
     * @param stageOrderNo 分期订单号
     * @param stageNo 期数
     * @return 累计计提利息（单位：分，包含今日）
     */
    public Integer getAccumulatedInterest(String stageOrderNo, Integer stageNo) {
        try {
            LocalDate today = LocalDate.now();
            Date todayAsDate = DateUtils.localDate2Date(today);

            // 1. 首先检查今日是否已有计提记录
            InterestAccrualDetailExample todayExample = new InterestAccrualDetailExample();
            todayExample.createCriteria()
                    .andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoEqualTo(stageNo)
                    .andAccrualDateEqualTo(todayAsDate);  // 只查询今日的记录

            List<InterestAccrualDetail> todayDetails = interestAccrualDetailMapper.selectByExample(todayExample);

            // 2. 如果今日没有计提记录，触发当日计提
            if (CollectionUtils.isEmpty(todayDetails)) {
                log.warn("今日尚未计提，触发当日计提, stageOrderNo={}, stageNo={}", stageOrderNo, stageNo);
                boolean calculated = triggerTodayAccrual(stageOrderNo, stageNo);

                if (!calculated) {
                    log.error("触发当日计提失败, stageOrderNo={}, stageNo={}", stageOrderNo, stageNo);
                    throw new RuntimeException(String.format("触发当日计提失败, stageOrderNo=%s, stageNo=%s", stageOrderNo, stageNo));
                }
            }

            // 3. 查询包含今日在内的所有计提记录
            InterestAccrualDetailExample allExample = new InterestAccrualDetailExample();
            allExample.createCriteria()
                    .andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoEqualTo(stageNo)
                    .andAccrualDateLessThanOrEqualTo(todayAsDate);  // 包含今日的记录

            List<InterestAccrualDetail> allDetails = interestAccrualDetailMapper.selectByExample(allExample);
            if (CollectionUtils.isEmpty(allDetails)) {
                // 理论上不应该走到这里
                log.warn("未查询到任何计提记录, stageOrderNo={}, stageNo={}", stageOrderNo, stageNo);
                return 0;
            }

            // 4. 累加计提利息
            return allDetails.stream()
                    .map(InterestAccrualDetail::getAccrualInterestRound)
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();
        } catch (Exception e) {
            log.error("查询累计计提利息异常, stageOrderNo={}, stageNo={}", stageOrderNo, stageNo, e);
            throw new RuntimeException(String.format("查询累计计提利息失败, stageOrderNo=%s, stageNo=%s", stageOrderNo, stageNo), e);
        }
    }

    /**
     * 仅查询某个分期的累计计提利息（截止到指定日期之前），不触发计提
     * 用于计算还款日利息时，避免递归调用
     *
     * @param stageOrderNo 分期订单号
     * @param stageNo 期数
     * @param accrualDate 计提日期（查询此日期之前的累计）
     * @return 累计计提利息（单位：分，不包含accrualDate当日）
     */
    private Integer getAccumulatedInterestOnly(String stageOrderNo, Integer stageNo, LocalDate accrualDate) {
        try {
            // 查询条件：只查询accrualDate之前的计提记录
            Date accrualDateAsDate = DateUtils.localDate2Date(accrualDate);

            InterestAccrualDetailExample example = new InterestAccrualDetailExample();
            example.createCriteria()
                    .andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoEqualTo(stageNo)
                    .andAccrualDateLessThan(accrualDateAsDate);  // 只查询accrualDate之前的记录

            List<InterestAccrualDetail> details = interestAccrualDetailMapper.selectByExample(example);

            // 直接累加，不触发计提
            if (CollectionUtils.isEmpty(details)) {
                return 0;
            }

            return details.stream()
                    .map(InterestAccrualDetail::getAccrualInterestRound)
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();
        } catch (Exception e) {
            log.error("查询累计计提利息异常, stageOrderNo={}, stageNo={}, accrualDate={}",
                    stageOrderNo, stageNo, accrualDate, e);
            return 0;
        }
    }

    /**
     * 触发当日计提
     *
     * @param stageOrderNo 分期订单号
     * @param stageNo 期数
     * @return 是否成功
     */
    private boolean triggerTodayAccrual(String stageOrderNo, Integer stageNo) {
        try {
            // 1. 查询分期计划
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
            if (CollectionUtils.isEmpty(stagePlans)) {
                log.warn("未找到分期计划, stageOrderNo={}", stageOrderNo);
                return false;
            }

            // 2. 找到指定期数的分期计划
            StagePlan targetStagePlan = stagePlans.stream()
                    .filter(plan -> plan.getStageNo().equals(stageNo))
                    .findFirst()
                    .orElse(null);

            if (targetStagePlan == null) {
                log.warn("未找到指定期数的分期计划, stageOrderNo={}, stageNo={}", stageOrderNo, stageNo);
                return false;
            }

            // 3. 获取借据号
            String loanReceiptNo = targetStagePlan.getLoanReceiptNo();
            if (StringUtils.isBlank(loanReceiptNo)) {
                log.warn("借据号为空, stageOrderNo={}, stageNo={}", stageOrderNo, stageNo);
                return false;
            }

            // 4. 执行当日计提
            LocalDate today = LocalDate.now();
            log.info("自动触发当日计提, stageOrderNo={}, stageNo={}, accrualDate={}", stageOrderNo, stageNo, today);

            return calculateSingleStageAccrual(targetStagePlan, loanReceiptNo, today);
        } catch (Exception e) {
            log.error("触发当日计提异常, stageOrderNo={}, stageNo={}", stageOrderNo, stageNo, e);
            return false;
        }
    }

    /**
     * 查询某个分期在指定日期范围内的累计计提利息
     * 用于提前结清场景：从还款日次日到提前结清日的应计利息
     *
     * @param stageOrderNo 分期订单号
     * @param stageNo 期数
     * @param startDate 开始日期（包含）
     * @param endDate 结束日期（包含）
     * @return 累计计提利息（单位：分）
     */
    public Integer getAccumulatedInterestByDateRange(String stageOrderNo, Integer stageNo,
                                                     LocalDate startDate, LocalDate endDate) {
        try {
            Date startDateAsDate = DateUtils.localDate2Date(startDate);
            Date endDateAsDate = DateUtils.localDate2Date(endDate);

            InterestAccrualDetailExample example = new InterestAccrualDetailExample();
            example.createCriteria()
                    .andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoEqualTo(stageNo)
                    .andAccrualDateGreaterThanOrEqualTo(startDateAsDate)
                    .andAccrualDateLessThanOrEqualTo(endDateAsDate);

            List<InterestAccrualDetail> details = interestAccrualDetailMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(details)) {
                return 0;
            }

            // 使用long避免溢出，最后再转换
            long totalInterest = details.stream()
                    .map(InterestAccrualDetail::getAccrualInterestRound)
                    .filter(interest -> interest != null)
                    .mapToLong(Integer::longValue)
                    .sum();

            if (totalInterest > Integer.MAX_VALUE) {
                log.error("日期范围内累计计提利息超过Integer最大值, stageOrderNo={}, stageNo={}, startDate={}, endDate={}, total={}",
                        stageOrderNo, stageNo, startDate, endDate, totalInterest);
                throw new ArithmeticException("累计计提利息数值溢出: " + totalInterest);
            }

            log.debug("查询日期范围内累计计提利息, stageOrderNo={}, stageNo={}, startDate={}, endDate={}, totalInterest={}",
                    stageOrderNo, stageNo, startDate, endDate, totalInterest);

            return (int) totalInterest;
        } catch (Exception e) {
            log.error("查询日期范围内累计计提利息异常, stageOrderNo={}, stageNo={}, startDate={}, endDate={}",
                    stageOrderNo, stageNo, startDate, endDate, e);
            return 0;
        }
    }

    /**
     * 计算应计利息
     *
     * 计提规则:
     * 1. D日利息计提 = 当日在贷剩余本金 × 日利率(资金成本/360) + (D-1)日保留尾差
     * 2. 尾差 = D日利息计提 - D日计提记录金额(四舍五入结果)，尾差可能为负
     * 3. 当期还款计划利息 = 当期在贷剩余本金 × 月利率(初始还款计划利息)
     * 4. 当Dn日时，若Dn日利息 ≥ 当期还款计划利息-∑(D1利息计提，Dn-1日利息计提)，
     *    则Dn日计提利息 = 当期还款计划利息-∑(D1利息计提，Dn-1日利息计提)，当期Dn日后的天数利息计提为0
     * 5. 每日利息计提以单笔分期为维度进行计算
     * 6. 计提从放款当日开始，生成还款计划时就生成放款日计提利息
     * 7. 计算过程保留小数点后15位，最终落库四舍五入
     *
     * @param stagePlan 分期计划
     * @param leftAmount 在贷余额(剩余未还本金,单位:分)
     * @param annualRate 资金成本年化利率(从订单中获取)
     * @param previousTailDiff 前一日尾差
     * @param accrualDate 计提日期
     * @return 当日应计利息(单位:分)
     */
    private Integer calculateAccrualInterest(StagePlan stagePlan, Integer leftAmount, BigDecimal annualRate, BigDecimal previousTailDiff, LocalDate accrualDate) {
        String lockKey = String.format(LOCK_KEY, stagePlan.getStageOrderNo(), stagePlan.getStageNo(), accrualDate);

        if (!distributedLock.tryLock(lockKey)) {
            log.warn("获取计提锁失败, lockKey={}", lockKey);
            throw new RuntimeException("计提并发冲突，请稍后重试");
        }
        try {
            return doCalculateAccrualInterest(stagePlan, leftAmount, annualRate, previousTailDiff != null ? previousTailDiff : BigDecimal.ZERO, accrualDate);
        } catch (Exception e) {
            log.error("计算应计利息业务异常, lockKey={}, stagePlan={}, leftAmount={}", lockKey, stagePlan, leftAmount, e);
            throw e;
        } finally {
            try {
                distributedLock.unlock(lockKey);
            } catch (Exception unlockEx) {
                // 释放锁异常单独处理，避免覆盖业务异常和返回值
                log.error("释放计提锁失败, lockKey={}", lockKey, unlockEx);
            }
        }
    }

    /**
     * 执行应计利息计算
     */
    private Integer doCalculateAccrualInterest(StagePlan stagePlan, Integer leftAmount, BigDecimal annualRate, BigDecimal previousTailDiff, LocalDate accrualDate) {
        // 1. 判断是否是还款日
        boolean isRepayDate = isRepayDate(stagePlan);

        // 2. 如果是还款日，直接计算补差金额
        if (isRepayDate) {
            return calculateRepayDateInterest(stagePlan, accrualDate);
        }

        // 3. 非还款日：计算当日理论应计利息（含尾差，单位：分）
        BigDecimal totalInterestInCents = calculateTheoreticalInterest(leftAmount, annualRate, previousTailDiff);

        // 4. 四舍五入为整数（分）
        int roundedInterestInCents = totalInterestInCents.setScale(0, RoundingMode.HALF_UP).intValue();

        // 5. 检查是否达到当期还款计划利息上限

        // 6. 返回计提利息（分）
        return checkInterestCapInCents(stagePlan, roundedInterestInCents, accrualDate);
    }

    /**
     * 计算理论应计利息（含尾差）
     *
     * @param leftAmount 在贷余额（单位：分）
     * @param annualRate 资金成本年化利率
     * @param previousTailDiff 前一日尾差（单位：分）
     * @return 当日应计利息（单位：分）
     */
    private BigDecimal calculateTheoreticalInterest(Integer leftAmount, BigDecimal annualRate, BigDecimal previousTailDiff) {
        // 1. 本金（分）
        BigDecimal principalInCents = new BigDecimal(leftAmount);

        // 2. 计算日利率 = 年利率 / 360
        BigDecimal dailyRate = annualRate.divide(new BigDecimal(DAYS_PER_YEAR), CALCULATION_SCALE, RoundingMode.HALF_UP);

        // 3. 计算当日理论计提利息（分）= 本金（分） × 日利率
        BigDecimal theoreticalInterest = principalInCents.multiply(dailyRate);

        // 4. 计算当日应计提利息（含尾差，分）= 理论计提利息 + 前一日尾差
        return theoreticalInterest.add(previousTailDiff);
    }

    /**
     * 判断今天是否是还款日
     *
     * @param stagePlan 分期计划
     * @return 是否是还款日
     */
    private boolean isRepayDate(StagePlan stagePlan) {
        if (stagePlan.getRepayDate() == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate repayDate = DateUtils.date2LocalDate(stagePlan.getRepayDate());
        return today.equals(repayDate);
    }

    /**
     * 计算还款日的应计利息
     * 还款日逻辑：当日计提利息 = 应还利息 - 之前的累计计提利息
     *
     * @param stagePlan 分期计划
     * @param accrualDate 计提日期
     * @return 还款日应计利息（单位：分）
     */
    private Integer calculateRepayDateInterest(StagePlan stagePlan, LocalDate accrualDate) {
        try {
            // 1. 获取当期还款计划总利息（分）
            Integer plannedInterestInCents = stagePlan.getInterest();
            if (plannedInterestInCents == null || plannedInterestInCents <= 0) {
                log.warn("还款日计提利息失败：应还利息无效, stageOrderNo={}, stageNo={}, plannedInterest={}",
                    stagePlan.getStageOrderNo(), stagePlan.getStageNo(), plannedInterestInCents);
                return 0;
            }

            // 2. 获取已累计计提利息（分），只查询不触发计提，避免递归
            Integer accumulatedInterestInCents = getAccumulatedInterestOnly(stagePlan.getStageOrderNo(), stagePlan.getStageNo(), accrualDate);

            // 3. 计算差额：应还利息 - 已累计利息
            int remainingInterest = plannedInterestInCents - accumulatedInterestInCents;

            // 4. 确保不为负数
            int finalInterest = Math.max(0, remainingInterest);

            log.info("还款日计提利息, stageOrderNo={}, stageNo={}, 应还利息={}, 已累计={}, 补差={}",
                stagePlan.getStageOrderNo(), stagePlan.getStageNo(),
                plannedInterestInCents, accumulatedInterestInCents, finalInterest);

            return finalInterest;
        } catch (Exception e) {
            log.error("计算还款日利息异常, stageOrderNo={}, stageNo={}",
                stagePlan.getStageOrderNo(), stagePlan.getStageNo(), e);
            return 0;
        }
    }

    /**
     * 检查利息上限（以分为单位）
     * 规则: 若当日累计利息 ≥ 当期还款计划利息，则当日计提利息 = 当期还款计划利息 - 前期累计利息
     *
     * @param stagePlan 分期计划
     * @param currentInterestInCents 当日计提利息（单位：分）
     * @param accrualDate 计提日期
     * @return 封顶后的利息（单位：分）
     */
    private int checkInterestCapInCents(StagePlan stagePlan, int currentInterestInCents, LocalDate accrualDate) {
        try {
            // 1. 获取当期还款计划总利息（分）
            Integer plannedInterestInCents = stagePlan.getInterest();
            if (plannedInterestInCents == null || plannedInterestInCents <= 0) {
                return currentInterestInCents;
            }

            // 2. 获取已累计计提利息（分），只查询不触发，避免递归
            Integer accumulatedInterestInCents = getAccumulatedInterestOnly(stagePlan.getStageOrderNo(), stagePlan.getStageNo(), accrualDate);

            // 3. 判断是否需要封顶
            int totalWithCurrent = accumulatedInterestInCents + currentInterestInCents;
            if (totalWithCurrent >= plannedInterestInCents) {
                // 需要封顶：当日计提 = 计划利息 - 累计利息
                int cappedInterest = plannedInterestInCents - accumulatedInterestInCents;
                return Math.max(0, cappedInterest);
            }

            // 4. 无需封顶
            return currentInterestInCents;
        } catch (Exception e) {
            log.warn("检查利息封顶异常, stageOrderNo={}, stageNo={}", stagePlan.getStageOrderNo(), stagePlan.getStageNo(), e);
            return currentInterestInCents;
        }
    }

    /**
     * 应计利息明细BO
     */
    private static class AccrualDetailBo {
        /** 分期计划 */
        private final StagePlan stagePlan;
        /** 借据号 */
        private final String loanReceiptNo;
        /** 计提日期 */
        private final LocalDate accrualDate;
        /** 在贷余额（单位：分） */
        private final Integer outstandingPrincipal;
        /** 应计利息（单位：分） */
        private final Integer accrualInterest;
        /** 前一日尾差 */
        private final BigDecimal previousTailDiff;
        /** 当日尾差 */
        private final BigDecimal currentTailDiff;
        /** 资金成本年化利率 */
        private final BigDecimal fundInterestRate;

        private AccrualDetailBo(StagePlan stagePlan, String loanReceiptNo, LocalDate accrualDate,
                               Integer outstandingPrincipal, Integer accrualInterest,
                               BigDecimal previousTailDiff, BigDecimal currentTailDiff,
                               BigDecimal fundInterestRate) {
            this.stagePlan = stagePlan;
            this.loanReceiptNo = loanReceiptNo;
            this.accrualDate = accrualDate;
            this.outstandingPrincipal = outstandingPrincipal;
            this.accrualInterest = accrualInterest;
            this.previousTailDiff = previousTailDiff;
            this.currentTailDiff = currentTailDiff;
            this.fundInterestRate = fundInterestRate;
        }

        public static AccrualDetailBo of(StagePlan stagePlan, String loanReceiptNo, LocalDate accrualDate,
                                         Integer outstandingPrincipal, Integer accrualInterest,
                                         BigDecimal previousTailDiff, BigDecimal currentTailDiff,
                                         BigDecimal fundInterestRate) {
            return new AccrualDetailBo(stagePlan, loanReceiptNo, accrualDate,
                    outstandingPrincipal, accrualInterest, previousTailDiff, currentTailDiff, fundInterestRate);
        }
    }
}
