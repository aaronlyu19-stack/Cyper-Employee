package cn.caijiajia.lendengine.service.lendplan;

import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.campaignconf.common.vo.PeriodVo;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.campaignloan.common.resp.RepaymentMethodResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.*;
import cn.caijiajia.lendengine.common.constant.LendRouteCacheStatusEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.LogMonitorConstant;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitorLendRouteV4;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.constants.CustomerStrategyConstants;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.logmonitor.LendPlanRecordDetailInfo;
import cn.caijiajia.lendengine.service.logmonitor.LendPlanRecordInfo;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.lendengine.util.MoneyUtil;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.util.CustomerStrategyV4Builder.buildCustomerStrategyV2RpcRespNormal;

/**
 * 借款方案升级管理类
 *
 * @author gyk
 * @date 2022/11/17 4:54 PM
 */
@Service
@Slf4j
public class LendPlanOptimizationManage {

    private static final String PROCESS_NAME_KEY = "PF-customerLoanPlan2022-11-251669365077177";
    private static final int SPARKING_EXECUTE_FAILED_ERROR_CODE = 9553;
    private static final String SPARKING_EXECUTE_FAILED_ERROR_MSG = "经营计划执行失败";
    private static final String SUCCESS = "SUCCESS";
    private static final String SUCCESS_TEXT = "成功";
    @Autowired
    private Configs configs;
    @Autowired
    private LoanMapService loanMapService;
    @Autowired
    @Qualifier("asyncThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private CustomerStrategyV4Service customerStrategyV4DownGrade;
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private LendPlanCacheImpl lendPlanCache;
    @Autowired
    private AssetAccountClient assetAccountClient;
    @Autowired
    private CustomerStrategyV4Service customerStrategyV4Service;

    /**
     * 重资产借款方案
     *
     * @param req 借款请求
     * @return CustomerStrategyV4RpcResp
     */
    public CustomerStrategyV4RpcResp heavyLendPlanRun(CustomerStrategyV4Req req, long start) {
        try {
            return doLendPlan(req, start);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "重资产新借款方案异常");
            logMonitorService.recordTimesException(LogMonitorConstant.LEND_PLAN_COMMON_TIMES_EXCEPTION);
            return customerStrategyV4DownGrade.lendPlanDownGrade(req, e, start);
        }
    }

    /**
     * 调用借款方案 - 有返回
     *
     * @param req   借款请求
     * @param start 开始请求的时间
     * @return CustomerStrategyV4RpcResp
     */
    private CustomerStrategyV4RpcResp doLendPlan(CustomerStrategyV4Req req, long start) {
        //先从缓存获取
        CustomerStrategyV4RpcResp cacheStrategyRpcResp = queryLendPlanRedis(req);
        if (null != cacheStrategyRpcResp
                && null != cacheStrategyRpcResp.getCommonResp()
                && checkLimitChangeForCustomerStrategy(cacheStrategyRpcResp.getCommonResp(), req)) {
            LeLogMonitorLendRouteV4.customerStrategyNormal(req);
            //发送借款方案日志
            sendLendPlanCache(req, start);
            return cacheStrategyRpcResp;
        }
        //实时获取
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        Callable<CustomerStrategyV4RpcResp> lendPlanTask = () -> {
            CommonResp commonResp;
            if (req.getLendPlanRespFuture() != null) {
                // 如果在异步执行借款方案，则等待方案执行完成
                LendPlanResp lendPlanResp = req.getLendPlanRespFuture().get(configs.getHeavyLendPlanTimeOutConfig(), TimeUnit.MILLISECONDS);
                // 同额度撮合
                commonResp = matchLendPlanAmountLimit(req, lendPlanResp);
            } else {
                //参数赋值
                commonReqParams.applyToCurrentThread();
                String requestChannel = ParameterThreadLocal.getRequestChannel();
                Integer borrowVersion = ParameterThreadLocal.getBorrowVersion();
                Integer appVersion = ParameterThreadLocal.getIv();
                // 调用借款方案
                commonResp = callLendPlanAndMatch(req, requestChannel, borrowVersion, appVersion, start);
            }
            //为兜底方案缓存
            customerStrategyV4DownGrade.saveRedis(commonResp, req);
            //为整体借款方案缓存
            saveLendPlanRedis(commonResp, req);
            LeLogMonitorLendRouteV4.customerStrategyNormal(req);
            return buildCustomerStrategyV2RpcRespNormal(commonResp);
        };
        CustomerStrategyV4RpcResp customerStrategyV4RpcResp;
        try {
            Future<CustomerStrategyV4RpcResp> lendPlanFuture = threadPoolTaskExecutor.submit(lendPlanTask);
            customerStrategyV4RpcResp = lendPlanFuture.get(configs.getHeavyLendPlanTimeOutConfig(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            LELog.warn(log, e, () -> "重资产获取借款方案超时");
            logMonitorService.recordTimesException(LogMonitorConstant.LEND_PLAN_TIMEOUT_TIMES_EXCEPTION);
            return customerStrategyV4DownGrade.lendPlanDownGrade(req, e, start);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "重资产获取借款方案异常");
            logMonitorService.recordTimesException(LogMonitorConstant.LEND_PLAN_COMMON_TIMES_EXCEPTION);
            return customerStrategyV4DownGrade.lendPlanDownGrade(req, e, start);
        }
        return customerStrategyV4RpcResp;
    }

    /**
     * 构建经营计划参数
     *
     * @param req     入参
     * @param channel 渠道
     * @return SystemPlanExecBo 经营计划参数
     */
    private SystemPlanExecBo buildSystemPlanReq(CustomerStrategyV4Req req, String channel, Integer borrowVersion, Integer appVersion) {
        String uid = req.getUid();
        String bizType = req.getBizType().name();
        String lendType = req.getLendType().name();
        Map<String, Object> heavyLendPlanConfig = configs.getHeavyLendPlanConfig();
        String processNameKey = String.valueOf(heavyLendPlanConfig.get("processNameKey"));
        SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
        String bizSerialId = UUID.randomUUID().toString();
        systemPlanExecBo.setBizSerial(bizSerialId);
        loanMapService.addUnStatusBizFlowKey(bizSerialId);
        systemPlanExecBo.setBizKey(StringUtils.isEmpty(processNameKey) ? PROCESS_NAME_KEY : processNameKey);
        Map<String, Object> facts = Maps.newHashMap();
        facts.put("uid", uid);
        facts.put("bizType", bizType);
        facts.put("lendType", lendType);
        facts.put("requestChannel", channel);
        facts.put("borrowVersion", borrowVersion);
        facts.put("appVersion", appVersion);
        facts.put("bizTypeTag", req.getBizTypeTagCodeSet());
        facts.put("stage", req.getStage());
        facts.put("lendAmount", req.getLendAmount());
        facts.put("productCd", req.getProductCd());
        facts.put("scene", req.getScene());
        facts.put("loanlifetoken", req.getBizSerial());
        systemPlanExecBo.setFacts(facts);
        return systemPlanExecBo;
    }

    /**
     * 调用经营计划获取借款方案并和额度进行撮合
     *
     * @param req     入参
     * @param channel 渠道
     * @return CommonResp 借款方案
     */
    private CommonResp callLendPlanAndMatch(CustomerStrategyV4Req req, String channel, Integer borrowVersion, Integer appVersion, long start) {
        //调用经营计划1.5
        LendPlanResp lendPlanResp = callLendPlan(req, channel, borrowVersion, appVersion, start);
        //借款方案撮合
        return matchLendPlanAmountLimit(req, lendPlanResp);
    }

    /**
     * 调用经营计划获取借款方案
     *
     * @param req
     * @param channel
     * @param borrowVersion
     * @param appVersion
     * @param start
     * @return
     */
    public LendPlanResp callLendPlan(CustomerStrategyV4Req req, String channel, Integer borrowVersion, Integer appVersion, long start) {
        // 获取缓存
        LendPlanRespCache lendPlanRespCache = lendPlanCache.queryBusiness(req.getUid(), req.getBizSerial());
        // 如果缓存存在，则直接返回
        if (lendPlanRespCache != null && lendPlanRespCache.getLendPlanResp() != null) {
            log.info("命中缓存:loanLifeToken-{}，uid-{}", req.getBizSerial(), req.getUid());
            return lendPlanRespCache.getLendPlanResp();
        }
        //调用经营计划1.5
        BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(buildSystemPlanReq(req, channel, borrowVersion, appVersion));
        if (null != bizSystemBo) {
            BizflowResp bizflowResp = bizSystemBo.getBizflowResp();
            log.info("经营计划执行返回:loanLifeToken-{},返回bizflow流水号-{}", req.getBizSerial(), bizflowResp.getBizSerial());
            if (MapUtils.isEmpty(bizflowResp.getFacts()) || bizflowResp.getResult() == BizFlowStatus.ERROR) {
                log.warn(SPARKING_EXECUTE_FAILED_ERROR_MSG);
                logMonitorService.recordTimesException(LogMonitorConstant.LEND_PLAN_MISS_TIMES_EXCEPTION);
                throw new CjjClientException(SPARKING_EXECUTE_FAILED_ERROR_CODE, SPARKING_EXECUTE_FAILED_ERROR_MSG);
            }
            LendPlanResp lendPlanResp = JSON.parseObject(JSON.toJSONString(bizflowResp.getFacts().get("OUTPUT"), SerializerFeature.DisableCircularReferenceDetect), LendPlanResp.class);
            //缓存经营计划返回
            lendPlanCache.saveBusiness(lendPlanResp, req, bizflowResp);
            // 打印借款方案执行埋点日志
            customerStrategyV4Service.trackingCustomerStrategyResult(lendPlanResp, req);
            //发送借款方案日志
            LendPlanResp recordLendPlanResp = JSON.parseObject(JSON.toJSONString(lendPlanResp, SerializerFeature.DisableCircularReferenceDetect), LendPlanResp.class);
            syncRecordLendPlanLog(req, CommonResp.builder().data(recordLendPlanResp).build(), start, LogMonitorConstant.NUMBER_ZERO, bizflowResp, LogMonitorConstant.NUMBER_ZERO, LogMonitorConstant.NUMBER_ONE, false);

            //当借款方案遍历后未击中
            if (null == lendPlanResp) {
                logMonitorService.recordTimesException(LogMonitorConstant.LEND_PLAN_MISS_TIMES_EXCEPTION);
                throw new CjjClientException(SPARKING_EXECUTE_FAILED_ERROR_CODE, SPARKING_EXECUTE_FAILED_ERROR_MSG);
            }
            if (CollectionUtils.isEmpty(lendPlanResp.getRepaymethods()) && org.apache.commons.lang3.StringUtils.equals(CustomerStrategyV4Req.LEND_SCENE, req.getScene())) {
                logMonitorService.recordTimesException(LogMonitorConstant.LEND_PLAN_MISS_TIMES_EXCEPTION);
                throw new CjjClientException(SPARKING_EXECUTE_FAILED_ERROR_CODE, SPARKING_EXECUTE_FAILED_ERROR_MSG);
            }
            return lendPlanResp;
        }
        logMonitorService.recordTimesException(LogMonitorConstant.LEND_PLAN_MISS_TIMES_EXCEPTION);
        throw new CjjClientException(SPARKING_EXECUTE_FAILED_ERROR_CODE, SPARKING_EXECUTE_FAILED_ERROR_MSG);
    }

    private CommonResp dealPreLoanLendPlan(LendPlanResp lendPlanResp) {
        LoanPlanResp loanPlanResp = new LoanPlanResp();
        loanPlanResp.setLoanPlan(convertLoanPlanRepaymentMethodList(lendPlanResp.getRepaymethods()));
        return CommonResp.builder().code(200).data(loanPlanResp).message(SUCCESS_TEXT).build();
    }

    /**
     * 借款方案撮合(额度相关)
     *
     * @param req          入参
     * @param lendPlanResp 借款方案
     * @return CommonResp 借款方案
     */
    private CommonResp matchLendPlanAmountLimit(CustomerStrategyV4Req req, LendPlanResp lendPlanResp) {
        //预借款不需要撮合
        if (LendTypeCode.isPreLoan(req.getLendType())) {
            return dealPreLoanLendPlan(lendPlanResp);
        }
        Integer limit = req.getAvailableLimitSupplier();
        //转成LoanPlanResp
        LoanPlanResp loanPlanResp = new LoanPlanResp();
        loanPlanResp.setAvailableLimit(Long.valueOf(String.valueOf(limit)));
        List<RepaymethodBo> repayMethodBoList = lendPlanResp.getRepaymethods();
        //若全部还款方式下可用额度<所有期限中最小的金额下限，需返回额度不足
        List<Boolean> checkLimitList = Lists.newArrayList();
        List<PeriodBo> minAmountPeriodBoList = Lists.newArrayList();
        List<PeriodBo> convertMinAmountPeriodBoList = Lists.newArrayList();
        for (RepaymethodBo repaymethodBo : repayMethodBoList) {
            List<PeriodBo> recommendedPeriodList = repaymethodBo.getRecommendedPeriodList();
            if (CollectionUtils.isEmpty(recommendedPeriodList)) {
                continue;
            }
            PeriodBo minAmountPeriodBo = recommendedPeriodList.stream().min(Comparator.comparingInt(PeriodBo::getLoanAmountLimitMin)).orElse(new PeriodBo());
            convertMinAmountPeriodBoList.add(minAmountPeriodBo);
            if (null != minAmountPeriodBo.getLoanAmountLimitMin() && limit < minAmountPeriodBo.getLoanAmountLimitMin()) {
                checkLimitList.add(true);
                minAmountPeriodBoList.add(minAmountPeriodBo);
            } else {
                checkLimitList.add(false);
            }
        }
        //转成LoanPlanResp
        PeriodBo convertMinAmountPeriodBo = convertMinAmountPeriodBoList.stream().min(Comparator.comparingInt(PeriodBo::getLoanAmountLimitMin)).orElse(new PeriodBo());
        loanPlanResp.setMinLoanAmount(Long.valueOf(String.valueOf(convertMinAmountPeriodBo.getLoanAmountLimitMin())));
        //额度拦截
        if (CollectionUtils.isNotEmpty(checkLimitList) && checkLimitList.stream().allMatch(BooleanUtils::isTrue)) {
            PeriodBo minAmountPeriodBo = minAmountPeriodBoList.stream().min(Comparator.comparingInt(PeriodBo::getLoanAmountLimitMin)).orElse(new PeriodBo());
            Map<String, Object> data = Maps.newHashMap();
            data.put("minLoanAmount", minAmountPeriodBo.getLoanAmountLimitMin());
            String minLimitCheckMessage = String.valueOf(configs.getHeavyLendPlanConfig().get("minLimitCheckMessage"));
            return CommonResp.builder()
                    .message(String.format(minLimitCheckMessage, MoneyUtil.decimalFormatForYuan(minAmountPeriodBo.getLoanAmountLimitMin())))
                    .data(data)
                    .code(CustomerStrategyConstants.FAIL_NO_LIMIT)
                    .build();
        }
        //若可用额度<金额下限（每期的金额下限），则对应期限方案直接过滤
        List<RepaymethodBo> resultRepayMethodBoList = Lists.newArrayList();
        for (RepaymethodBo repaymethodBo : repayMethodBoList) {
            List<PeriodBo> recommendedPeriodList = repaymethodBo.getRecommendedPeriodList();
            //需要剔除的分期列表
            List<Integer> toBeRejectedPeriodList = recommendedPeriodList.stream().filter(x -> limit < x.getLoanAmountLimitMin()).map(PeriodBo::getPeriodCode).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(toBeRejectedPeriodList)) {
                resultRepayMethodBoList.add(repaymethodBo);
                continue;
            }
            //创建新的分期列表
            List<PeriodBo> resultPeriodList = Lists.newArrayList();
            recommendedPeriodList.forEach(x -> {
                if (BooleanUtils.isNotTrue(toBeRejectedPeriodList.contains(x.getPeriodCode()))) {
                    resultPeriodList.add(x);
                }
            });
            //说明当前还款方式下，所有分期都已经剔除，则当前还款方式需要剔除
            if (CollectionUtils.isEmpty(resultPeriodList)) {
                continue;
            }
            repaymethodBo.setRecommendedPeriodList(resultPeriodList);
            resultRepayMethodBoList.add(repaymethodBo);
        }
        //用户可用额度和金额上限取小
        for (RepaymethodBo repaymethodBo : resultRepayMethodBoList) {
            List<PeriodBo> recommendedPeriodList = repaymethodBo.getRecommendedPeriodList();
            recommendedPeriodList.forEach(y -> y.setLoanAmountLimitMax(NumberArithmeticUtils.minAmount(y.getLoanAmountLimitMax(), limit)));
        }
        //转成LoanPlanResp
        loanPlanResp.setLoanPlan(convertLoanPlanRepaymentMethodList(resultRepayMethodBoList));
        return CommonResp.builder().code(200).data(loanPlanResp).message(SUCCESS).build();
    }

    /**
     * 记录借款方案(额度撮合前)
     *
     * @param exeLastPlan     是否走兜底方案
     * @param req             入参
     * @param recordDetailKey 详情表唯一标识
     * @param startTime       起始时间
     * @param lendPlanResp    借款方案
     * @param bizFlowResp     经营计划返回
     */
    public void recordLendPlan(String exeLastPlan, CustomerStrategyV4Req req, String recordDetailKey, long startTime, LendPlanResp lendPlanResp, BizflowResp bizFlowResp, String cacheTag, String isNewTag) {
        LendPlanRecordInfo recordInfo = new LendPlanRecordInfo();
        String strategyKey = lendPlanResp.getStrategyKey();
        Map<String, Object> heavyLendPlanConfig = configs.getHeavyLendPlanConfig();
        String strategyName = String.valueOf(heavyLendPlanConfig.get(lendPlanResp.getStrategyKey()));
        recordInfo.setUid(req.getUid());
        recordInfo.setLoanlifetoken(req.getBizSerial());
        recordInfo.setCreatedate(DateUtil.convert2Str(new Date(), DateUtil.ALL));
        recordInfo.setBiztype(req.getBizType().name());
        recordInfo.setExecost(String.valueOf(System.currentTimeMillis() - startTime));
        recordInfo.setFinallendplankey(strategyKey);
        recordInfo.setFinallendplanname(strategyName);
        recordInfo.setPlankey(null == bizFlowResp ? null : bizFlowResp.getBizKey());
        recordInfo.setPlanversion(null == bizFlowResp ? null : bizFlowResp.getVersionNo());
        recordInfo.setNewstrategies(isNewTag);
        //还款方式列表
        List<String> repayList = lendPlanResp.getRepaymethods().stream().map(RepaymethodBo::getRepaymentMethodCode).collect(Collectors.toList());
        recordInfo.setRepaywaylist(JSON.toJSONString(repayList));
        //推荐还款方式
        RepaymethodBo recommendRepayWayBo = lendPlanResp.getRepaymethods().stream().min(Comparator.comparingInt(RepaymethodBo::getPriority)).orElse(null);
        recordInfo.setRecommendrepayway(null == recommendRepayWayBo ? null : recommendRepayWayBo.getRepaymentMethodCode());
        //推荐还款方式下的分期列表
        if (null != recommendRepayWayBo && CollectionUtils.isNotEmpty(recommendRepayWayBo.getRecommendedPeriodList())) {
            List<Integer> stageList = recommendRepayWayBo.getRecommendedPeriodList().stream().map(PeriodBo::getPeriodCode).collect(Collectors.toList());
            recordInfo.setStagelist(JSON.toJSONString(stageList));
            Integer recommendStage = recommendRepayWayBo.getRecommendedPeriodList().stream().min(Comparator.comparing(PeriodBo::getPriority)).map(PeriodBo::getPeriodCode).orElse(null);
            recordInfo.setRecommendstage(String.valueOf(recommendStage));
        }
        //全局金额上下限
        List<PeriodBo> minAmountPeriodBoList = Lists.newArrayList();
        List<PeriodBo> maxAmountPeriodBoList = Lists.newArrayList();
        for (RepaymethodBo repaymethodBo : lendPlanResp.getRepaymethods()) {
            PeriodBo minAmountPeriodBo = repaymethodBo.getRecommendedPeriodList().stream().min(Comparator.comparingInt(PeriodBo::getLoanAmountLimitMin)).orElse(null);
            PeriodBo maxAmountPeriodBo = repaymethodBo.getRecommendedPeriodList().stream().max(Comparator.comparingInt(PeriodBo::getLoanAmountLimitMax)).orElse(null);
            minAmountPeriodBoList.add(minAmountPeriodBo);
            maxAmountPeriodBoList.add(maxAmountPeriodBo);
        }
        Integer minAmount = minAmountPeriodBoList.stream().min(Comparator.comparingInt(PeriodBo::getLoanAmountLimitMin)).map(PeriodBo::getLoanAmountLimitMin).orElse(null);
        Integer maxAmount = maxAmountPeriodBoList.stream().min(Comparator.comparingInt(PeriodBo::getLoanAmountLimitMax)).map(PeriodBo::getLoanAmountLimitMax).orElse(null);
        recordInfo.setMinlendamount(String.valueOf(minAmount));
        recordInfo.setMaxlendamount(String.valueOf(maxAmount));
        recordInfo.setAvailablelimit((Optional.ofNullable(req.getAvailableLimitSupplier())
                .map(String::valueOf)
                .orElse("0")));
        recordInfo.setLendplandetailkey(recordDetailKey);
        recordInfo.setExelastplan(exeLastPlan);
        recordInfo.setCachetag(cacheTag);
        //发送到SLS
        logMonitorService.recordEstablishTable(LogMonitorConstant.LEND_PLAN_LENDENGINE_RECORD_INFO, recordInfo);
    }

    /**
     * 记录借款方案详情(额度撮合前)
     *
     * @param lendPlanResp 借款方案
     * @return String 详情唯一标识
     */
    public String recordLendPlanDetail(LendPlanResp lendPlanResp) {
        String key = UUID.randomUUID().toString();
        List<RepaymethodBo> repayList = lendPlanResp.getRepaymethods();
        if (CollectionUtils.isNotEmpty(repayList)) {
            for (RepaymethodBo repaymethodBo : repayList) {
                repaymethodBo.getRecommendedPeriodList().forEach(x -> {
                    LendPlanRecordDetailInfo detailInfo = new LendPlanRecordDetailInfo();
                    detailInfo.setLendplandetailkey(key);
                    //还款方式
                    detailInfo.setRepayway(repaymethodBo.getRepaymentMethodCode());
                    //推荐还款方式
                    detailInfo.setIsrecommendrepayway(repaymethodBo.getPriority() == 1 ? LogMonitorConstant.NUMBER_ONE : LogMonitorConstant.NUMBER_ZERO);
                    //推荐语句
                    detailInfo.setRepaywayremark(repaymethodBo.getRemark());
                    //处理分期
                    detailInfo.setStage(String.valueOf(x.getPeriodCode()));
                    detailInfo.setIsrecommendstage(x.getPriority() == 1 ? LogMonitorConstant.NUMBER_ONE : LogMonitorConstant.NUMBER_ZERO);
                    detailInfo.setStageremark(x.getRecommendRemark());
                    detailInfo.setMinlendamount(String.valueOf(x.getLoanAmountLimitMin()));
                    detailInfo.setMaxlendamount(String.valueOf(x.getLoanAmountLimitMax()));
                    //发送到SLS
                    logMonitorService.recordEstablishTable(LogMonitorConstant.LEND_PLAN_LENDENGINE_RECORD_DETAIL_INFO, detailInfo);
                });
            }
        }
        return key;
    }

    /**
     * 异步记录借款方案日志
     *
     * @param req         借款方案请求参数
     * @param commonResp  借款方案返回
     * @param start       请求起始时间
     * @param exeLastPlan 是否走兜底方案
     * @param bizFlowResp 经营计划返回
     * @param isNewTag    新老借款方案
     */
    public void syncRecordLendPlanLog(CustomerStrategyV4Req req, CommonResp commonResp, long start, String exeLastPlan, BizflowResp bizFlowResp, String cacheTag, String isNewTag, boolean isLoanPlan) {
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        threadPoolTaskExecutor.execute(() -> {
            //参数赋值
            commonReqParams.applyToCurrentThread();
            try {
                if (null == commonResp || null == commonResp.getData()) {
                    return;
                }
                log.debug("开始异步记录借款方案日志:loanLifeToken-{},内容-{}", req.getBizSerial(), JSON.toJSONString(commonResp));
                LendPlanResp lendPlanResp;
                if (isLoanPlan) {
                    LoanPlanResp loanPlanResp = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect), LoanPlanResp.class);
                    lendPlanResp = convertToLendPlanResp(loanPlanResp);
                } else {
                    lendPlanResp = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect), LendPlanResp.class);
                }
                //记录借款方案详情表
                String recordDetailKey = recordLendPlanDetail(lendPlanResp);
                //记录借款方案表
                recordLendPlan(exeLastPlan, req, recordDetailKey, start, lendPlanResp, bizFlowResp, cacheTag, isNewTag);
            } catch (Exception e) {
                LELog.warn(log, e, () -> "异步记录借款方案日志发生异常");
            }
        });
    }

    /**
     * 缓存整体借款方案
     *
     * @param req        借款方案请求参数
     * @param commonResp 借款方案返回
     */
    public void saveLendPlanRedis(CommonResp commonResp, CustomerStrategyV4Req req) {
        LendPlanCacheSaveReq cacheSaveReq = LendPlanCacheSaveReq.builder()
                .commonResp(commonResp)
                .loanLifeToken(req.getBizSerial())
                .uid(req.getUid())
                .build();
        try {
            if (commonResp.getCode() == CustomerStrategyConstants.SUCCESS && !ObjectUtils.isEmpty(commonResp.getData())) {
                lendPlanCache.save(cacheSaveReq);
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("执行Redis缓存借款营销方案操作时发生异常", cacheSaveReq));
        }
    }

    /**
     * 获取缓存中的借款方案
     *
     * @param req 借款请求
     * @return CustomerStrategyV4RpcResp 返回
     */
    public CustomerStrategyV4RpcResp queryLendPlanRedis(CustomerStrategyV4Req req) {
        try {
            LendPlanCacheQueryReq cacheQueryReq = LendPlanCacheQueryReq.builder()
                    .uid(req.getUid())
                    .loanLifeToken(req.getBizSerial())
                    .build();
            CustomerStrategyV4CacheFetchResp cacheFetchResp = lendPlanCache.fetch(cacheQueryReq);
            log.info("从缓存获取的借款方案结果,uid:{},loanLifeToken:{}", cacheQueryReq.getUid(), cacheQueryReq.getLoanLifeToken());
            LendRouteCacheStatusEnum routeCacheStatusEnum = cacheFetchResp.getCacheResp().getCacheStatus();
            if (routeCacheStatusEnum == LendRouteCacheStatusEnum.VALID) {
                return buildCustomerStrategyV2RpcRespNormal(cacheFetchResp.getCacheResp().getData());
            }
        } catch (Exception ex) {
            LELog.warn(log, ex, () -> LogPayLoad.of("经营计划-从缓存获取借款营销方案发生异常", req));
        }
        CustomerStrategyV4RpcResp customerStrategyV4RpcResp = new CustomerStrategyV4RpcResp();
        customerStrategyV4RpcResp.setCommonResp(null);
        customerStrategyV4RpcResp.setServiceFuseInfo(null);
        return customerStrategyV4RpcResp;
    }

    /**
     * 转化loanPlanRepaymentMethodList
     *
     * @param resultRepayMethodBoList 经营计划返回格式
     * @return List<RepaymentMethodResp>     兼容老经营计划格式
     */
    private List<RepaymentMethodResp> convertLoanPlanRepaymentMethodList(List<RepaymethodBo> resultRepayMethodBoList) {
        List<RepaymentMethodResp> repaymentMethodRespList = Lists.newArrayList();
        resultRepayMethodBoList.forEach(x -> {
            RepaymentMethodResp methodResp = new RepaymentMethodResp();
            methodResp.setCornerMark(x.getCornerMark());
            methodResp.setPriority(x.getPriority());
            methodResp.setRemark(x.getRemark());
            methodResp.setProductCd(x.getProductCd());
            methodResp.setRepaymentMethodCode(x.getRepaymentMethodCode());
            methodResp.setRepaymentMethodName(x.getRepaymentMethodName());
            List<PeriodVo> periodVoList = Lists.newArrayList();
            x.getRecommendedPeriodList().forEach(periodBo -> {
                PeriodVo periodVo = new PeriodVo();
                periodVo.setCornerMark(periodBo.getCornerMark());
                periodVo.setPeriodCode(periodBo.getPeriodCode());
                periodVo.setPeriodName(periodBo.getPeriodName());
                periodVo.setPriority(Byte.parseByte(String.valueOf(periodBo.getPriority())));
                periodVo.setPattern(Byte.parseByte(String.valueOf(periodBo.getPattern())));
                periodVo.setLoanAmountLimitMin(Long.parseLong(String.valueOf(periodBo.getLoanAmountLimitMin())));
                periodVo.setLoanAmountLimitMax(Long.parseLong(String.valueOf(periodBo.getLoanAmountLimitMax())));
                periodVo.setRecommendRemark(periodBo.getRecommendRemark());
                periodVo.setPreferredMethod(periodBo.getPreferredMethod());
                periodVoList.add(periodVo);
            });
            methodResp.setRecommendedPeriodList(periodVoList);
            methodResp.setOptionalPeriodList(Lists.newArrayList());
            repaymentMethodRespList.add(methodResp);
        });
        return repaymentMethodRespList;
    }

    private LendPlanResp convertToLendPlanResp(LoanPlanResp loanPlanResp) {
        LendPlanResp lendPlanResp = new LendPlanResp();
        lendPlanResp.setStrategyKey(null);
        List<RepaymethodBo> repayMethodList = Lists.newArrayList();
        List<RepaymentMethodResp> loanPlan = loanPlanResp.getLoanPlan();
        if (CollectionUtils.isNotEmpty(loanPlan)) {
            for (RepaymentMethodResp repaymentMethodResp : loanPlan) {
                RepaymethodBo repaymethodBo = new RepaymethodBo();
                repaymethodBo.setPriority(repaymentMethodResp.getPriority());
                repaymethodBo.setProductCd(repaymentMethodResp.getProductCd());
                repaymethodBo.setRepaymentMethodCode(repaymentMethodResp.getRepaymentMethodCode());
                repaymethodBo.setRepaymentMethodName(repaymentMethodResp.getRepaymentMethodName());
                repaymethodBo.setRemark(repaymentMethodResp.getRemark());
                repaymethodBo.setCornerMark(repaymentMethodResp.getCornerMark());
                repaymethodBo.setOptionalPeriodList(Lists.newArrayList());
                List<PeriodBo> recommendedPeriodList = Lists.newArrayList();
                repaymentMethodResp.getRecommendedPeriodList().forEach(x -> {
                    PeriodBo periodBo = new PeriodBo();
                    periodBo.setLoanAmountLimitMin(Integer.parseInt(String.valueOf(x.getLoanAmountLimitMin())));
                    periodBo.setLoanAmountLimitMax(Integer.parseInt(String.valueOf(x.getLoanAmountLimitMax())));
                    periodBo.setPattern(Integer.parseInt(String.valueOf(x.getPattern())));
                    periodBo.setPeriodCode(x.getPeriodCode());
                    periodBo.setPriority(Integer.parseInt(String.valueOf(x.getPriority())));
                    periodBo.setPeriodName(x.getPeriodName());
                    periodBo.setPreferredMethod(x.getPreferredMethod());
                    periodBo.setRecommendRemark(x.getRecommendRemark());
                    periodBo.setCornerMark(x.getCornerMark());
                    recommendedPeriodList.add(periodBo);
                });
                repaymethodBo.setRecommendedPeriodList(recommendedPeriodList);
                repayMethodList.add(repaymethodBo);
            }
        }
        lendPlanResp.setRepaymethods(repayMethodList);
        return lendPlanResp;
    }

    /**
     * 从缓存获取的借款方案，发送日志
     *
     * @param req   借款请求
     * @param start 开始请求的时间
     */
    private void sendLendPlanCache(CustomerStrategyV4Req req, long start) {
        try {
            LendPlanRespCache lendPlanRespCache = lendPlanCache.queryBusiness(req.getUid(), req.getBizSerial());
            CommonResp commonResp = CommonResp.builder().data(lendPlanRespCache.getLendPlanResp()).code(200).message(SUCCESS).build();
            BizflowResp bizflowResp = BizflowResp.builder().bizKey(lendPlanRespCache.getBizKey()).versionNo(lendPlanRespCache.getVersionNo()).build();
            //发送日志
            syncRecordLendPlanLog(req, commonResp, start, LogMonitorConstant.NUMBER_ZERO, bizflowResp, LogMonitorConstant.NUMBER_ONE, LogMonitorConstant.NUMBER_ONE, false);
        } catch (Exception e) {
            log.warn("从缓存获取的借款方案，发送日志异常:loanLifeToken-{}", req.getBizSerial());
        }
    }

    /**
     * 检查客户的借款额度是否发生变化
     *
     * @param commonResp 从服务端获取的通用响应对象，包含借款方案信息
     * @param req        客户借款策略请求对象，包含当前客户的可用额度信息
     * @return 如果客户的借款额度未发生变化，则返回true；否则返回false。
     */
    private boolean checkLimitChangeForCustomerStrategy(CommonResp commonResp, CustomerStrategyV4Req req) {
//        log.info("调用借款方案-从缓存获取的结果:{}",JSON.toJSONString(commonResp));
        if (commonResp.getCode() == 200 && !ObjectUtils.isEmpty(commonResp.getData())) {
            LoanPlanResp loanPlanResp = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect), LoanPlanResp.class);
            Long cacheAvailableLimit = loanPlanResp.getAvailableLimit();
            if (null == cacheAvailableLimit || null == req.getAvailableLimitSupplier()) {
                return true;
            }
            // 额度是否发生变化
            return cacheAvailableLimit.equals(Long.parseLong(String.valueOf(req.getAvailableLimitSupplier())));
        }
        return false;
    }

}
