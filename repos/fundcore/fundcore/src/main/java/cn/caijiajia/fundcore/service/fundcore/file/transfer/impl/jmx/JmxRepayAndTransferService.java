package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 待扣文件
 */
@Slf4j
@Service
public class JmxRepayAndTransferService {

    private static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();
    private static final String SPLIT_SYMBOL = "|+|";
    private static final String REPAY_SUCCEED = "1";
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    protected FileTransferConfigs fileTransferConfigs;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    private StagePlanService stagePlanService;

    public Map<String, List<String>> getGenInfos(String bank, Date execDt) {


        Map<String, List<String>> resultList = new HashMap<>();
        //还款成功
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.or().andHbRepaidTimeGreaterThanOrEqualTo(new DateTime(execDt).withTimeAtStartOfDay().toDate())
                .andHbRepaidTimeLessThan(new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().toDate())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name()).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.or().andRepayDateEqualTo(new DateTime(execDt).withTimeAtStartOfDay().toDate())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name()).andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("stage_no asc");
        List<StagePlan> planList = stagePlanMapper.selectByExample(stagePlanExample);
        List<StagePlan> newPlanList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(planList)) {
            planList.stream().forEach(stagePlan -> {
                newPlanList.add(stagePlan);
                //第一期
            });
            if (CollectionUtils.isNotEmpty(newPlanList)) {
                Map<String, List<StagePlan>> orders = newPlanList.stream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo));
                resultList.putAll(getGenStagePlanInfo(orders, execDt));
            }
        } else {
            resultList.put("REPAY", Lists.newArrayList());
            resultList.put("OVERDUE", Lists.newArrayList());
        }
        return resultList;
    }

    private Map<String, List<String>> getGenStagePlanInfo(Map<String, List<StagePlan>> orders, Date execDt) {
        List<String> resultList = new ArrayList<>();
        List<String> overdueList = new ArrayList<>();

        Map<String, List<String>> repaymentLists = new HashMap<>();
        for (Map.Entry<String, List<StagePlan>> order : orders.entrySet()) {
            Map<StageOrder, List<StagePlan>> repayPlan = Maps.newHashMap();
            Map<StageOrder, List<StagePlan>> payPlan = Maps.newHashMap();
            Map<StageOrder, List<StagePlan>> firstPlan = Maps.newHashMap();
            Map<StageOrder, List<StagePlan>> twoPlan = Maps.newHashMap();
            Map<StageOrder, List<StagePlan>> othersPlan = Maps.newHashMap();
            Map<StageOrder, List<StagePlan>> overduePlan = Maps.newHashMap();
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(order.getKey());
            List<StagePlan> stagePlans = order.getValue();
            StagePlanExample example = new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(order.getKey())
                    .andStageNoLessThan(Collections.min(stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList())))
                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            //判断小于当期的还款计划是否还有未结清的
            if (stagePlanMapper.countByExample(example) > 0) {
                continue;
            }
            if (stagePlans.size() > 1) {
                if (!stageOrder.getHbStatus().equals(StageOrderStatus.PAY_OFF.toString())) {
                    log.warn("订单号:{}存在多条还款记录", order.getKey());
                    continue;
                }
                //提前结清（实际还款日小于等于应还款日）
                boolean flag = stagePlans.stream().findFirst().filter(stagePlan -> DateUtils.compareDate(execDt, stagePlan.getRepayDate()) <= 0 && null == (stagePlan.getIsMargin())).
                        isPresent();
                //判断当前还款第一期与还款日做对比 1、还款日在应还日后0、同一天 -1、还款日在应还日前
                int days = (int) ((execDt.getTime() - stagePlans.get(0).getRepayDate().getTime()) / (1000 * 3600 * 24));

                if (flag) {
                    StagePlan stagePlan = stagePlanService.getLastStagePlan(stagePlans.get(0));
                    //当期未进入计息日 1、上一期还清，当期处于第一期的应还日内，剩余期数未有利息，直接一条记录：提前结清
                    if (stagePlan != null && DateUtils.compareDate(execDt, stagePlan.getRepayDate()) < 0) {
                        othersPlan.put(stageOrder, stagePlans);
                        //为逾期
                    } else if (days == 0 || days == -1) {
                        //同一天或者应还日前一天
                        repayPlan.put(stageOrder, Lists.newArrayList(stagePlans.get(0)));
                        othersPlan.put(stageOrder, stagePlans.subList(1, order.getValue().size()));
                    } else {
                        //实际还款日小于应还款日前一天
                        //实际还款日等于小于应还款日和应还款日前一天
                        firstPlan.put(stageOrder, Lists.newArrayList(stagePlans.get(0)));
                        othersPlan.put(stageOrder, stagePlans.subList(1, order.getValue().size()));
                    }
                }
                flag = stagePlans.stream().findFirst().filter(stagePlan -> DateUtils.compareDate(execDt, new DateTime(stagePlan.getRepayDate())
                        .plusDays(configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal())).toDate()) <= 0 &&
                        DateUtils.compareDate(execDt, stagePlan.getRepayDate()) > 0 && null == (stagePlan.getIsMargin())).isPresent();
                if (flag) {
                    if (stagePlans.size() == 2) {
                        payPlan.put(stageOrder, stagePlans.subList(0, 1));
                        repayPlan.put(stageOrder, stagePlans.subList(1, 2));
                    } else {
                        repayPlan.put(stageOrder, stagePlans.subList(0, 1));
                        twoPlan.put(stageOrder, stagePlans.subList(1, 2));
                        if (stagePlans.size() > 2) {
                            othersPlan.put(stageOrder, stagePlans.subList(2, order.getValue().size()));
                        }
                    }
                }
                flag = stagePlans.stream().findFirst().filter(stagePlan -> DateUtils.compareDate(execDt, new DateTime(stagePlan.getRepayDate())
                        .plusDays(configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal())).toDate()) > 0).isPresent();
                if (flag) {
                    overduePlan.put(stageOrder, Lists.newArrayList(stagePlans.get(0)));
                    firstPlan.put(stageOrder, Lists.newArrayList(stagePlans.get(1)));
                    if (stagePlans.size() > 2) {
                        othersPlan.put(stageOrder, stagePlans.subList(2, order.getValue().size()));
                    }
                }
            } else {
                boolean flag = stagePlans.stream().findFirst().filter(stagePlan -> DateUtils.compareDate(execDt, new DateTime(stagePlan.getRepayDate())
                        .plusDays(configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal())).toDate()) > 0).isPresent();
                if (flag) {
                    overduePlan.put(stageOrder, Lists.newArrayList(stagePlans.get(0)));
                } else {
                    StagePlan stagePlan = stagePlans.get(0);
                    StagePlan lastStagePlan = stagePlanService.getLastStagePlan(stagePlan);
                    if (lastStagePlan != null && DateUtils.compareDate(execDt, lastStagePlan.getRepayDate()) <= 0) {
                        continue;
                    } else if (DateUtils.compareDate(stagePlan.getHbRepaidTime(), execDt) > 0) {
                        continue;
                    }
                    repayPlan.put(stageOrder, Lists.newArrayList(stagePlans.get(0)));
                }
            }
            if (!payPlan.isEmpty()) {
                resultList.add(createList(payPlan, execDt, 1));

            }
            if (!firstPlan.isEmpty()) {
                resultList.add(createList(firstPlan, execDt, 0));

            }
            if (!repayPlan.isEmpty()) {
                resultList.add(createList(repayPlan, execDt, 1));

            }
            if (!twoPlan.isEmpty()) {
                resultList.add(createList(twoPlan, execDt, 0));

            }
            if (!othersPlan.isEmpty()) {
                resultList.add(createList(othersPlan, execDt, 0));

            }
            if (!overduePlan.isEmpty()) {
                overdueList.add(createList(overduePlan, execDt, 0));
            }
        }
        repaymentLists.put("REPAY", resultList);
        repaymentLists.put("OVERDUE", overdueList);
        return repaymentLists;
    }

    /**
     * 创建文件生成和上传的流程
     *
     * @param execDt
     * @param bank
     * @param fgType
     */
    public void genAndTransfer(String execDt, String bank, FileGenTypeEnum fgType) {
        try {
            DATE_STR.set(execDt);
            // 创建文件生成及上传的决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, execDt);
            bizFlowFactory.runBizFlow(bank, param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());

        } finally {
            DATE_STR.remove();
        }
    }


    @Autowired
    private SequenceUtil sequenceUtil;

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    protected BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, String execDate) {
        String dateStr = DATE_STR.get();
        if (StringUtils.isEmpty(dateStr)) {
            dateStr = execDate;
        }
        String bsKey = "jmx_repay_file";
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s", bank, fgType, seqNo);
        String fileName = "JMX_" + fgType;
        FileTransferBo fileTransferBo = FileTransferBo.builder()
                .fileName(fileName).contentType("txt").bank(bank)
                .fileGenType(fgType).execDate(DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyyMMdd")).toDate()).build();
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileTransferBo).build();
    }

    public String createList(Map<StageOrder, List<StagePlan>> stagePlanList, Date execDt, int num) {
        if (stagePlanList != null) {
            StagePlan lastStagePlan = null;
            StringBuffer stringBuffer = new StringBuffer();
            for (Map.Entry<StageOrder, List<StagePlan>> stageOrder : stagePlanList.entrySet()) {
                String flag = "LENDING";
                if (CollectionUtils.isNotEmpty(stageOrder.getValue()) && stageOrder.getKey() != null) {
                    //判断当list个数为1时,获取上一期还款计划
                    if (stageOrder.getValue().size() == 1) {
                        lastStagePlan = stagePlanService.getLastStagePlan(stageOrder.getValue().get(0));
                    }
                    //通过订单号确定是否是结清状态
                    if (stageOrder.getKey() != null && stageOrder.getKey().getHbStatus().equals(StageOrderStatus.PAY_OFF.toString())) {
                        flag = "PAY_OFF";
                    }
                    //如果是还款期数是1期，满足以下三点为1，否则是0，如果期数大于1则为1
                    //1、上期不为空
                    //2、当前期数等于总期数
                    //3、实际还款日小于等于应还款日
                    int repayType = stageOrder.getValue().size() == 1 ? lastStagePlan != null
                            && stageOrder.getValue().get(0).getTotalStage().equals(stageOrder.getValue().get(0).getStageNo())
                            && DateUtils.compareDate(lastStagePlan.getRepayDate(), execDt) >= 0 ? 1 : 0 : 1;
                    stringBuffer.append(new StringBuilder(stageOrder.getKey().getTransSerial())
                            .append(SPLIT_SYMBOL)
                            .append(stageOrder.getKey().getLoanReceiptNo())
                            .append(SPLIT_SYMBOL)
                            .append(REPAY_SUCCEED)
                            .append(SPLIT_SYMBOL)
                            //提前结清1，不需要填充应还款和利息
                            .append(repayType)
                            .append(SPLIT_SYMBOL)
                            .append(stageOrder.getValue().stream().findFirst().get().getStageNo())
                            .append(SPLIT_SYMBOL)
                            //提前结清，应还金额填充0
                            .append(num == 0 ? repayType != 1 ? flag.equals("LENDING") ? new BigDecimal(stageOrder.getValue().stream().mapToInt(StagePlan::getTotalAmount).sum()).divide(new BigDecimal(100))
                                    : 0 : 0 : new BigDecimal(stageOrder.getValue().stream().mapToInt(StagePlan::getTotalAmount).sum()).divide(new BigDecimal(100)))
                            .append(SPLIT_SYMBOL)
                            .append(new BigDecimal(stageOrder.getValue().stream().mapToInt(StagePlan::getPrincipal).sum()).divide(new BigDecimal(100)))
                            .append(SPLIT_SYMBOL)
                            //提前结清，应还金额填充0
                            .append(num == 0 ? repayType != 1 ? flag.equals("LENDING") ? new BigDecimal(stageOrder.getValue().stream().mapToInt(StagePlan::getInterest).sum()).divide(new BigDecimal(100))
                                    : 0 : 0 : new BigDecimal(stageOrder.getValue().stream().mapToInt(StagePlan::getInterest).sum()).divide(new BigDecimal(100)))
                            .append(SPLIT_SYMBOL)
                            .append(DateUtils.dateToString(execDt, DateStyle.YYYYMMDD))
                            .append(System.getProperty("line.separator"))
                            .toString());
                }
            }
            return stringBuffer.toString();
        }
        return null;
    }
}
