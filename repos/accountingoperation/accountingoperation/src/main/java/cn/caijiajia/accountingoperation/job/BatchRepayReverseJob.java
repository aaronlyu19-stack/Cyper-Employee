package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.service.RepayReverseService;
import cn.caijiajia.accountingoperation.service.repayreverse.LoanCoreReverseRepayService;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayDetail;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayOrder;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayPlan;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayReq;
import cn.caijiajia.loan.common.resp.repayreverse.ReverseRepayResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.feignclient.OrderClient;
import cn.sunline.feignclient.model.tnq.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tnq.IncomePlanTrialFeign;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 批量还款冲销Job
 * 根据入账流水号列表，自动查询关联订单和分期，执行LoanCore冲销并恢复额度
 * 流水号来源：Job参数(逗号分隔) + confplus配置，合并去重
 */
@Slf4j
@JobInfo
public class BatchRepayReverseJob extends JobExecutor {

    @Autowired
    private LoanCoreReverseRepayService loanCoreReverseRepayService;

    @Autowired
    private RepayReverseService repayReverseService;

    @Autowired
    private OrderClient orderClient;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalParameter) {
        // 1. 合并去重流水号
        Set<String> incomeSerials = new LinkedHashSet<>();
        if (StringUtils.isNotBlank(externalParameter)) {
            Arrays.stream(externalParameter.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .forEach(incomeSerials::add);
        }
        String confplusSerials = configs.getRepayReverseConfig().getBatchReverseIncomeSerials();
        if (StringUtils.isNotBlank(confplusSerials)) {
            Arrays.stream(confplusSerials.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .forEach(incomeSerials::add);
        }
        if (incomeSerials.isEmpty()) {
            log.info("批量还款冲销Job: 无流水号需要处理");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        log.info("批量还款冲销Job: 合并去重后流水号数量={}", incomeSerials.size());

        // 2. 逐条执行冲销
        int successCount = 0;
        int failCount = 0;
        for (String incomeSerial : incomeSerials) {
            try {
                doReverse(incomeSerial);
                successCount++;
            } catch (Exception e) {
                log.error("批量冲销异常: incomeSerial={}", incomeSerial, e);
                failCount++;
            }
        }
        log.info("批量还款冲销完成, 总数={}, 成功={}, 失败={}", incomeSerials.size(), successCount, failCount);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void doReverse(String incomeSerial) throws Exception {
        log.info("批量冲销处理: incomeSerial={}", incomeSerial);

        // 查TNQ获取关联订单
        TNQOrderReqFeign tnqOrderReq = new TNQOrderReqFeign();
        tnqOrderReq.setExBizOrderId(incomeSerial);
        TNQOrderRespFeign tnqOrderResp = orderClient.tnqOrder(tnqOrderReq);
        List<LoanOrderItemFeign> orderList = tnqOrderResp.getOrderList();
        if (CollectionUtils.isEmpty(orderList)) {
            log.warn("批量冲销跳过: incomeSerial={}, 未查到关联订单", incomeSerial);
            return;
        }

        // 构建请求并调用LoanCore冲销
        ReverseRepayReq reverseRepayReq = buildReverseRepayReq(incomeSerial, orderList);
        ReverseRepayResp reverseRepayResp = loanCoreReverseRepayService.reverseRepay(reverseRepayReq);
        log.info("批量冲销LoanCore结果: incomeSerial={}, result={}", incomeSerial, reverseRepayResp.getResult());

        if (!"SUCCESS".equals(reverseRepayResp.getResult())) {
            throw new RuntimeException("LoanCore冲销失败: " + reverseRepayResp.getMsg());
        }

        // 恢复额度
        repayReverseService.recoveryLimit(reverseRepayResp);
        log.info("批量冲销完成: incomeSerial={}", incomeSerial);
    }

    private ReverseRepayReq buildReverseRepayReq(String incomeSerial, List<LoanOrderItemFeign> orderList) {
        List<ReverseRepayOrder> reverseRepayOrders = Lists.newArrayList();
        for (LoanOrderItemFeign order : orderList) {
            IncomeOrderTrialFeign incomeOrderTrial = JSONObject.parseObject(order.getRepayInfo(), IncomeOrderTrialFeign.class);
            List<ReverseRepayPlan> reverseRepayPlans = Lists.newArrayList();
            if (incomeOrderTrial != null && CollectionUtils.isNotEmpty(incomeOrderTrial.getIncomePlanTrialList())) {
                for (IncomePlanTrialFeign planTrial : incomeOrderTrial.getIncomePlanTrialList()) {
                    reverseRepayPlans.add(ReverseRepayPlan.builder()
                            .stagePlanNo(planTrial.getTermId())
                            .build());
                }
            }
            reverseRepayOrders.add(ReverseRepayOrder.builder()
                    .orderNo(order.getBillNo())
                    .reverseRepayPlans(reverseRepayPlans)
                    .build());
        }

        ReverseRepayDetail reverseRepayDetail = new ReverseRepayDetail();
        reverseRepayDetail.setIncomeSerial(incomeSerial);
        reverseRepayDetail.setReverseRepayOrders(reverseRepayOrders);

        return ReverseRepayReq.builder()
                .reverseSerial("BR_" + incomeSerial)
                .ignoreLimit(true)
                .repayDetails(Lists.newArrayList(reverseRepayDetail))
                .build();
    }
}
