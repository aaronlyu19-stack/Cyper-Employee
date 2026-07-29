package cn.sunline.cls.own.facility.query;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.LoanInfoQueryCopyConfig;
import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractResp;
import cn.sunline.cls.own.facility.query.constant.LoanInfoQueryMethod;
import cn.sunline.cls.own.service.api.logmonitor.LoanInfoCopyCheckLogInfo;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Supplier;

/**
 * <pre>
 * 订单查询双写验证
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/14
 */
@Service
public class LoanInfoQueryCheckService implements InitializingBean, DisposableBean {

    public Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 主线程TRACE_ID
     */
    private static final String TRACE_ID = "traceId";

    @Value("${loan.query.check.pool.task.executor.corePoolSize:10}")
    private Integer corePoolSize;
    @Value("${loan.query.check.pool.task.executor.maxPoolSize:20}")
    private Integer maxPoolSize;
    @Value("${loan.query.check.pool.task.executor.queueCapacity:1000}")
    private Integer queueCapacity;
    @Value("${loan.query.check.pool.task.executor.keepAliveSeconds:300}")
    private Integer keepAliveSeconds;

    private ThreadPoolTaskExecutor taskExecutor;
    @Autowired
    private TnqBillQueryService tnqBillQueryService;
    @Autowired
    private TnqContractQueryService tnqContractQueryService;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private LogMonitorUtils logMonitorUtils;

    /**
     * 校验合同查询
     *
     * @param req
     * @param resp
     */
    public void checkTnqBill(TNQBillReq req, TNQBillResp resp) {
        this.asyncCheck(() -> {
            TNQBillResp tnqBillResp = tnqBillQueryService.tnqBillQuery(req);
            LoanInfoCopyCheckLogInfo logInfo = new LoanInfoCopyCheckLogInfo();
            logInfo.setMethod(LoanInfoQueryMethod.TNQ_BILL.name());
            logInfo.setCheckCount(this.checkCount(resp.getLoanCount(), tnqBillResp.getLoanCount()));
            logInfo.setCheckData(this.checkResp(resp.getLoanList(), tnqBillResp.getLoanList()));
            logInfo.setUid(req.getUid());
            logInfo.setBillNos(req.getBillNos());
            logInfo.setCusOrderNos(req.getCusOrderNos());
            return logInfo;
        });
    }

    /**
     * 校验合同查询
     *
     * @param req
     * @param resp
     */
    public void checkTnqContract(TNQContractReq req, TNQContractResp resp) {
        this.asyncCheck(() -> {
            TNQContractResp tnqContractResp = tnqContractQueryService.tnqContractQuery(req);
            LoanInfoCopyCheckLogInfo logInfo = new LoanInfoCopyCheckLogInfo();
            logInfo.setMethod(LoanInfoQueryMethod.TNQ_CONTRACT.name());
            logInfo.setCheckCount(this.checkCount(resp.getLoanCount(), tnqContractResp.getLoanCount()));
            logInfo.setCheckData(this.checkResp(resp.getContrList(), tnqContractResp.getContrList()));
            logInfo.setUid(req.getUid());
            logInfo.setBillNos(req.getBillNos());
            logInfo.setCusOrderNos(req.getCusOrderNos());
            return logInfo;
        });
    }

    /**
     * 校验返回条数是否一致
     *
     * @param loanCount
     * @param loanCount2
     * @return
     */
    private boolean checkCount(Long loanCount, Long loanCount2) {
        return loanCount == null || loanCount.equals(loanCount2);
    }

    /**
     * 校验响应是否一致
     *
     * @param sourceResp
     * @param targetResp
     * @return
     */
    private boolean checkResp(Object sourceResp, Object targetResp) {
        if (sourceResp != null) {
            String source = JSONObject.toJSONString(sourceResp);
            String target = JSONObject.toJSONString(targetResp);
            boolean check = source.equals(target);
            LoanInfoQueryCopyConfig loanInfoQueryCopyConfig = loanCoreAppConfig.getLoanInfoQueryCopyConfig();
            if (!check && loanInfoQueryCopyConfig.isLogCopyCheckError()) {
                logger.info(String.format("checkResp inconformity by source %s and target %s", source, target));
            }
            return check;
        }
        return true;
    }

    /**
     * 异步校验流程
     * 按比例随机命中后异步提交双写对比
     *
     * @param supplier
     */
    private void asyncCheck(Supplier<LoanInfoCopyCheckLogInfo> supplier) {
        if (hitSample()) {
            LoanInfoQueryCopyConfig loanInfoQueryCopyConfig = loanCoreAppConfig.getLoanInfoQueryCopyConfig();
            String traceId = MDC.get(TRACE_ID);
            if (loanInfoQueryCopyConfig.isAsyncCheck()) {
                taskExecutor.submit(() -> doCheck(supplier, traceId));
            } else {
                doCheck(supplier, traceId);
            }
        }
    }

    private void doCheck(Supplier<LoanInfoCopyCheckLogInfo> supplier, String traceId) {
        try {
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            MDC.put(TRACE_ID, traceId);
            LoanInfoCopyCheckLogInfo logInfo = supplier.get();
            logInfo.setBizKey(LogMonitorKey.LOAN_INFO_COPY_CHECK.getKey());
            logInfo.setDesc(LogMonitorKey.LOAN_INFO_COPY_CHECK.getDesc());
            logMonitorUtils.logMonitor(logInfo);
        } catch (Exception e) {
            logger.warn("asyncCheck loan info error", e);
        }
    }

    /**
     * 是否采样
     *
     * @return
     */
    private boolean hitSample() {
        try {
            LoanInfoQueryCopyConfig loanInfoQueryCopyConfig = loanCoreAppConfig.getLoanInfoQueryCopyConfig();
            if (!loanInfoQueryCopyConfig.isCheckCopy()){
                return false;
            }
            //分布概率
            int probability = loanInfoQueryCopyConfig.getProbability();
            //权重总数
            int weight = loanInfoQueryCopyConfig.getWeight();
            //在总权重中抽取随机样本
            int random = (int) Math.floor(Math.random() * weight);
            return random <= probability;
        } catch (Exception e) {
            return true;
        }
    }

    @Override
    public void afterPropertiesSet() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setQueueCapacity(queueCapacity);
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix("LoanInfoQueryCheck-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        executor.initialize();
        logger.info("LoanInfoQueryCheck taskExecutor initialize");
        this.taskExecutor = executor;
    }

    @Override
    public void destroy() {
        this.taskExecutor.shutdown();
        logger.info("LoanInfoQueryCheck taskExecutor shutdown");
    }
}
