package cn.caijiajia.fundcore.dockingmigration.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundcore.dockingmigration.bo.PushIncomeByRepayPlanBo;
import cn.caijiajia.fundcore.domain.RepayPlan;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.FundStrandIncomeNotifyPusher;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.fundcore.contract.fix.FixContractByDpService.BIGDATA_FLAG;

/**
 * 资方提前回购推送入账Job
 * 查询stage_order表中LENDING状态的订单，
 * 再按订单查询fund_status未结清(NOT_REPAY/PART_REPAY)的repayPlan，封装IncomeNotify直接推送资方
 */
@Slf4j
@JobInfo(jobName = "fundStandardPushIncomeByRepayPlanJob")
public class FundStandardPushIncomeByRepayPlanJob extends JobExecutor {

    private static final String PAYMENT_CHANNEL = "PAYMENT";
    private static final int DEFAULT_VALUE = 0;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FundStrandIncomeNotifyPusher fundStrandIncomeNotifyPusher;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    public JobResult execute(String externalData) {
        try {
            if (StringUtils.isBlank(externalData)) {
                log.warn("fundStandardPushIncomeByRepayPlanJob-param参数为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }

            PushIncomeByRepayPlanBo bo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), PushIncomeByRepayPlanBo.class);
            log.info("FundStandardPushIncomeByRepayPlanJob-externalData={}", externalData);

            if (StringUtils.isBlank(bo.getBank())) {
                log.warn("fundStandardPushIncomeByRepayPlanJob-bank参数为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }

            DbKeyThreadlocalStore.setBankThreadLocal(bo.getBank());

            Set<String> orderSet = new LinkedHashSet<>();

            if (CollectionUtils.isNotEmpty(bo.getOrderList())) {
                orderSet.addAll(bo.getOrderList());
            }

            if (StringUtils.isNotBlank(bo.getOssPath())) {
                orderSet.addAll(readOrdersFromOss(bo));
            }

            if (orderSet.isEmpty()) {
                log.warn("fundStandardPushIncomeByRepayPlanJob-未指定订单号(orderList和ossPath均为空), 不支持查全量");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "未指定订单号，不支持查全量");
            }

            processOrders(bo.getBank(), new ArrayList<>(orderSet));

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("fundStandardPushIncomeByRepayPlanJob执行异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 逐个订单号查询LENDING状态的订单并推送入账，不符合条件的直接跳过
     */
    private void processOrders(String bank, List<String> orderList) {
        log.info("fundStandardPushIncomeByRepayPlanJob-待处理订单数={}", orderList.size());
        for (String orderNo : orderList) {
            try {
                List<StageOrder> stageOrders = stageOrderService.queryLendingOrdersByFund(bank, Collections.singletonList(orderNo));
                if (CollectionUtils.isEmpty(stageOrders)) {
                    continue;
                }
                pushIncomeForOrder(stageOrders.get(0));
            } catch (Exception e) {
                log.warn("fundStandardPushIncomeByRepayPlanJob-处理订单异常, stageOrderNo={}", orderNo, e);
            }
        }
    }

    /**
     * 对单个订单查询repayPlan，按是否逾期拆分后分别推送入账
     * 逾期判断：agreedRepayDate < 当天00:00:00
     */
    private void pushIncomeForOrder(StageOrder stageOrder) {
        String stageOrderNo = stageOrder.getStageOrderNo();
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<RepayPlan> repayPlanList = repayPlanService.listUnsettledByOrder(bank, stageOrderNo);

        if (CollectionUtils.isEmpty(repayPlanList)) {
            return;
        }

        // 当天00:00:00，agreedRepayDate在此之前视为逾期
        Date todayStart = DateUtils.stringToDate(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD));

        Map<Boolean, List<RepayPlan>> grouped = repayPlanList.stream()
                .collect(Collectors.partitioningBy(p -> p.getAgreedRepayDate() != null && p.getAgreedRepayDate().before(todayStart)));
        List<RepayPlan> overduePlans = grouped.get(true);
        List<RepayPlan> normalPlans = grouped.get(false);

        Integer maxStageNo = Collections.max(repayPlanList.stream()
                .map(RepayPlan::getStageNo).collect(Collectors.toList()));
        boolean isSettle = Objects.equals(maxStageNo, stageOrder.getTotalStage());

        // 先推逾期（逐期单独推送），再推正常（合并推送）；settle标记放在最后一批
        if (CollectionUtils.isNotEmpty(overduePlans)) {
            for (int i = 0; i < overduePlans.size(); i++) {
                boolean lastOverdue = (i == overduePlans.size() - 1) && CollectionUtils.isEmpty(normalPlans);
                buildAndPushIncomeNotify(stageOrder, Collections.singletonList(overduePlans.get(i)), isSettle && lastOverdue);
            }
        }
        if (CollectionUtils.isNotEmpty(normalPlans)) {
            buildAndPushIncomeNotify(stageOrder, normalPlans, isSettle);
        }
    }

    /**
     * 构建IncomeNotify并推送入账
     */
    private void buildAndPushIncomeNotify(StageOrder stageOrder, List<RepayPlan> planList, boolean settle) {
        Date now = new Date();
        String payFinishTime = DateUtils.dateToString(now, DateStyle.YYYY_MM_DD_HH_MM_SS);

        IncomeNotify incomeNotify = new IncomeNotify();
        incomeNotify.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        incomeNotify.setBizSerial(UUID.randomUUID().toString());
        incomeNotify.setCardBank(UUID.randomUUID().toString());
        incomeNotify.setCardNo(stageOrder.getLendCardNo());
        incomeNotify.setDeductChannel(PAYMENT_CHANNEL);

        JSONObject ext = new JSONObject();
        ext.put("payFinishTime", payFinishTime);
        ext.put("settle", settle);
        ext.put("online", false);
        ext.put("multiShare", false);
        incomeNotify.setExt(ext.toJSONString());

        incomeNotify.setRepaymentDate(now);
        incomeNotify.setStageOrderNo(stageOrder.getStageOrderNo());
        incomeNotify.setUid(stageOrder.getUid());

        List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
        for (RepayPlan v : planList) {
            IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
            notifyPlan.setStageNo(v.getStageNo());
            notifyPlan.setStageOrderNo(v.getStageOrderNo());
            notifyPlan.setPrinciple(v.getDuePrincipal());
            notifyPlan.setFee(v.getDueInterest());
            notifyPlan.setTotalAmount(v.getDueTotalAmount());
            notifyPlan.setLeftPrinciple(DEFAULT_VALUE);
            notifyPlan.setLeftAmount(DEFAULT_VALUE);
            notifyPlan.setLeftFee(DEFAULT_VALUE);
            notifyPlan.setStatus(StagePlanStatusEnum.PAY_OFF.name());
            notifyPlan.setInterest(DEFAULT_VALUE);
            notifyPlan.setWarrantyFee(DEFAULT_VALUE);
            notifyPlan.setLateFee(DEFAULT_VALUE);
            notifyPlan.setMerchantFee(DEFAULT_VALUE);
            notifyPlan.setPrepaymentFee(DEFAULT_VALUE);
            notifyPlan.setPrepaymentFeeFree(DEFAULT_VALUE);
            notifyPlan.setRealRepayAmount(v.getDueTotalAmount());
            notifyPlans.add(notifyPlan);
        }
        incomeNotify.setNotifyPlans(notifyPlans);

        log.info("fundStandardPushIncomeByRepayPlanJob-推送入账, stageOrderNo={}, settle={}, 期数={}", stageOrder.getStageOrderNo(), settle,
                planList.stream().map(p -> String.valueOf(p.getStageNo())).collect(Collectors.joining(",")));

        fundStrandIncomeNotifyPusher.pushIncomeNotify(incomeNotify, false);
    }

    /**
     * 从OSS文件中读取订单号列表
     */
    private List<String> readOrdersFromOss(PushIncomeByRepayPlanBo bo) {
        List<String> orders = new ArrayList<>();
        String ossBucket = StringUtils.isBlank(bo.getOssBucket()) ? bucketName : bo.getOssBucket();
        String ossPath = bo.getOssPath();

        // 可能会存在多个文件
        try {
            if (ossBucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.setAccount(BIGDATA_FLAG);
            }
            log.info("fundStandardPushIncomeByRepayPlanJob-开始读取OSS文件, bucket={}, path={}", ossBucket, ossPath);

            ListObjectsRequest objectsRequest = new ListObjectsRequest();
            objectsRequest.setBucketName(ossBucket);
            objectsRequest.setMaxKeys(1000);
            objectsRequest.setPrefix(ossPath);
            ObjectListing listing = s3Service.listObjects(objectsRequest);

            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("fundStandardPushIncomeByRepayPlanJob-OSS文件为空, bucket={}, path={}", ossBucket, ossPath);
                return orders;
            }

            int count = 0;
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try (InputStream in = s3Service.downloadFile(ossBucket, ossObjectSummary.getKey());
                     BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] split = line.split(",");
                        if (StringUtils.isNotBlank(split[0])) {
                            orders.add(split[0].trim());
                            count++;
                        }
                    }
                } catch (Exception e) {
                    log.warn("fundStandardPushIncomeByRepayPlanJob-下载文件异常, bucket={}, key={}", ossBucket, ossObjectSummary.getKey(), e);
                    throw new RuntimeException("fundStandardPushIncomeByRepayPlanJob，读取异常");
                }
            }
            log.info("fundStandardPushIncomeByRepayPlanJob-已读取订单总数={}", count);
        } catch (Exception e) {
            log.warn("fundStandardPushIncomeByRepayPlanJob-读取OSS文件异常", e);
        } finally {
            if (ossBucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.removeAccount();
            }
        }
        return orders;
    }
}