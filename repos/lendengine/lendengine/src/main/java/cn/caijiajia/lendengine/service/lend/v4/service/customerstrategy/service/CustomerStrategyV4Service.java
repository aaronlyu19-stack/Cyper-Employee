package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.feignclient.CampaignLoanFeignClient;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.LendPlanResp;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LendRouteCacheStatusEnum;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.LeBizActionCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.LogMonitorConstant;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.ICustomerStrategyV4CacheOperation;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req.CustomerStrategyV4CacheFetchReq;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req.CustomerStrategyV4CacheSaveReq;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitorLendRouteV4;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.TnqBillGatherReq;
import cn.caijiajia.lendengine.lendcommonservice.service.middleware.logmonitor.lendfirstbarrier.LendFirstNodeCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.LendEngineTrackingProducer;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v4.constants.LendPhaseConstants;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.constants.CustomerStrategyConstants;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lendplan.LendPlanOptimizationManage;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendfacade.common.constans.ErrorCode;
import cn.caijiajia.lendfacade.common.util.LendExceptionUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.tradecommon.logmonitor.service.barriertrack.StepBarrierTracker;
import cn.sunline.feignclient.constants.AssetTagEnum;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.util.CustomerStrategyV4Builder.*;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class CustomerStrategyV4Service {

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private CampaignLoanFeignClient planMatchFeignClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private ICustomerStrategyV4CacheOperation customerStrategyV4CacheOperation;

    @Autowired
    private LendPlanOptimizationManage lendPlanOptimizationManage;

    @Autowired
    private LendEngineTrackingProducer trackingProducer;


    /**
     * 借款营销方案使用 uid + bizType + bizSerial 做缓存，用于提高性能
     */
    public CustomerStrategyV4RpcResp doFetchCustomerStrategyV2ForLendRoute(CustomerStrategyV4Req req) {
        req.setPhase(LendPhaseConstants.KEY_LEND_ROUTE);
        LendRouteV4Config.CustomerStrategy customerStrategy = configFunctions.lendRouteV4Config().fetchCustomerStrategy();
        return doFetchCustomerStrategyV2(req, customerStrategy);
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LOAN_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public CustomerStrategyV4Resp fetchCustomerStrategyV2ForLendMatchV2(@FlowNodeBizData(type = ContextBizDataType.PROXY) CustomerStrategyV4Req req, LendRouteV4Config lendRouteV4Config) {
        req.setPhase(LendPhaseConstants.KEY_LEND_MATCH_V2);
        CustomerStrategyV4RpcResp customerStrategyV4RpcResp = doFetchCustomerStrategyV2(req, lendRouteV4Config.getCustomerStrategy());
        CommonResp commonResp = customerStrategyV4RpcResp.getCommonResp();
        CustomerStrategyV4Resp customerStrategyV4Resp = parseCustomerStrategyV4Resp(commonResp);
        customerStrategyV4Resp.setServiceFuseInfo(customerStrategyV4RpcResp.getServiceFuseInfo());
        customerStrategyV4Resp.setCustomerLimitSupport(req.getCustomerLimitSupport());
        return customerStrategyV4Resp;
    }


    private CustomerStrategyV4Resp parseCustomerStrategyV4Resp(CommonResp commonResp) {
        if (commonResp.getCode() == CustomerStrategyConstants.SUCCESS && !ObjectUtils.isEmpty(commonResp.getData())) {
            return buildCustomerStrategyV4RespNormal(commonResp);

        } else if (commonResp.getCode() == CustomerStrategyConstants.FAIL_NO_LIMIT) {
            return buildCustomerStrategyV4RespNoLimit(commonResp);

        } else if (commonResp.getCode() == CustomerStrategyConstants.FAIL_NO_CONFIG) {
            return buildCustomerStrategyV4RespNoConfig();
        }
        throw ExceptionUtils.newClientException(ErrorRspCode.CUSTOMER_STARTEGY_PARSE_ERROR);
    }

    public void checkForCustomerStrategy(String uid, Integer availableLimit, CustomerStrategyV4Resp strategyV2Resp, LendTypeCode lendType) {
        if (strategyV2Resp.getResultStatus() == CustomerStrategyV4Resp.ResultStatus.FAIL_NO_CONFIG) {
            throw LendExceptionUtils.newClientException(ErrorCode.CUSTOMER_STRATEGY_NO_CONFIG);
        }
        // 非预借款校验额度
        if (!LendTypeCode.isPreLoan(lendType)) {
            if ((strategyV2Resp.getMinLend() != null && availableLimit < strategyV2Resp.getMinLend()) ||
                    strategyV2Resp.getResultStatus() == CustomerStrategyV4Resp.ResultStatus.FAIL_NO_LIMIT) {
                StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_limitCheck_barrier);
                // 判断用户有无再借订单，如果无，返回一个错误码
                if (!validateLendingOrder(uid)) {
                    throw LendExceptionUtils.newClientException(ErrorCode.USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS);
                }
                throw LendExceptionUtils.newClientException(ErrorCode.USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT);
            }
        }
    }

    public void checkForCustomerStrategyHeavy(String uid, Integer availableLimit, CustomerStrategyV4Resp strategyV2Resp, LendTypeCode lendType, Integer customerAvailableLimit) {
        if (strategyV2Resp.getResultStatus() == CustomerStrategyV4Resp.ResultStatus.FAIL_NO_CONFIG) {
            throw LendExceptionUtils.newClientException(ErrorCode.CUSTOMER_STRATEGY_NO_CONFIG);
        }
        // 预借款不校验额度
        if (LendTypeCode.isPreLoan(lendType)) {
            return;
        }
        // 真实可用额度是否小于借款方案最小借款额度
        boolean checkMinLendLimit = checkMinLendLimit(strategyV2Resp.getMinLend(), availableLimit);
        // 借款方案额度校验
        boolean haveNoLimit = checkLendPlanMinLimit(strategyV2Resp.getResultStatus());
        // 额度不足校验
        if (checkMinLendLimit || haveNoLimit) {
            StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_limitCheck_barrier);
            // 如果额度不足，查询API_ASSET在贷订单
            boolean haveNoAPIOrder = validateLendingOrder(uid);
            if (haveNoAPIOrder) {
                // 如果有非 API_ASSET 在贷订单，返回有在贷订单错误，前端提示用户还款
                throw LendExceptionUtils.newClientException(ErrorCode.USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT);
            } else {
                // 否则返回额度不足错误
                throw LendExceptionUtils.newClientException(ErrorCode.USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS);

            }
        }
    }

    //可用额度是否小于借款方案最小借款额度
    public boolean checkMinLendLimit(Integer minLend, Integer availableLimit) {
        return minLend != null && availableLimit < minLend;
    }


    //借款方案里所有还款方式下所有期限中最小的金额下限全部大于可用额度
    private boolean checkLendPlanMinLimit(CustomerStrategyV4Resp.ResultStatus resultStatus) {
        return resultStatus == CustomerStrategyV4Resp.ResultStatus.FAIL_NO_LIMIT;
    }


    /**
     * 判断用户是否有再借订单
     * 核心订单数据中排除businessType=API_ASSET的订单，且订单的状态为放款中（LENDING）或逾期中（EXCEED）
     *
     * @param uid
     * @return ture 有代表非API_ASSET在贷订单 false 代表无
     */
    public boolean validateLendingOrder(String uid) {
        TnqBillRespFeignV2 respFeign = loanCoreService.queryTnqBillV2(TnqBillGatherReq.builder()
                .uid(uid)
                .statusList(Lists.newArrayList("N", "O"))
                .build());
        if (respFeign == null || CollectionUtils.isEmpty(respFeign.getLoanList())) {
            return false;
        }

        return respFeign.getLoanList().stream()
                .filter(item -> !AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(item.getProcessTagType()))
                .filter(item -> !BusinessTypeEnum.API_ASSET.name().equals(item.getBusinessType()))
                .count() > 0;
    }

    /**
     * 借款营销方案使用 uid + bizType + bizSerial 做缓存，用于提高性能
     */
    public CustomerStrategyV4RpcResp doFetchCustomerStrategyV2(CustomerStrategyV4Req req, LendRouteV4Config.CustomerStrategy customerStrategy) {
        //记录起始时间
        long start = System.currentTimeMillis();
        //处理新借款方案
        try {
            return lendPlanOptimizationManage.heavyLendPlanRun(req, start);
        } catch (Exception e) {
            log.warn("新借款方案异常");
            return customerStrategyV4DownGrade(req, e, start);
        }
    }

    public CustomerStrategyV4RpcResp customerStrategyV4DownGrade(CustomerStrategyV4Req req, Exception e, long start) {
        try {
            CustomerStrategyV4CacheFetchResp cacheFetchResp = customerStrategyV4CacheOperation.fetch(CustomerStrategyV4CacheFetchReq.builder()
                    .uid(req.getUid())
                    .bizType(req.getBizType())
                    .lendType(req.getLendType())
                    .build());
            LendRouteCacheStatusEnum routeCacheStatusEnum = cacheFetchResp.getCacheResp().getCacheStatus();
            if (routeCacheStatusEnum == LendRouteCacheStatusEnum.VALID) {
                LELog.warn(log, e, () -> "借款营销方案接口调用发生异常，降级到Redis缓存成功");
                LeLogMonitorLendRouteV4.customerStrategyDownGrade(req, "redis");
                CommonResp data = cacheFetchResp.getCacheResp().getData();
                //发送借款方案日志
                lendPlanOptimizationManage.syncRecordLendPlanLog(req, data, start, LogMonitorConstant.NUMBER_ONE, null, LogMonitorConstant.NUMBER_ZERO, LogMonitorConstant.NUMBER_ZERO, true);
                return buildCustomerStrategyV2RpcRespFuse(data, e);
            }
            LELog.warn(log, e, () -> LogPayLoad.of("借款营销方案降级到redis失败 : " + cacheFetchResp.getCacheResp().getStatusDesc(), cacheFetchResp));
        } catch (Exception ex) {
            LELog.warn(log, ex, () -> LogPayLoad.of("借款营销方案降级到redis时发生异常", req));
        }
        LeLogMonitorLendRouteV4.customerStrategyDownGrade(req, "config");
        CommonResp commonResp = fetchFromConfiguration(req);
        //发送借款方案日志
        lendPlanOptimizationManage.syncRecordLendPlanLog(req, commonResp, start, LogMonitorConstant.NUMBER_ONE, null, LogMonitorConstant.NUMBER_ZERO, LogMonitorConstant.NUMBER_ZERO, true);
        return buildCustomerStrategyV2RpcRespFuse(commonResp, e);
    }

    public void saveRedis(CommonResp commonResp, CustomerStrategyV4Req req) {
        CustomerStrategyV4CacheSaveReq cacheSaveReq = CustomerStrategyV4CacheSaveReq.builder()
                .bizSerial(req.getBizSerial())
                .bizType(req.getBizType())
                .uid(req.getUid())
                .commonResp(commonResp)
                .lendType(req.getLendType())
                .build();
        try {
            if (commonResp.getCode() == CustomerStrategyConstants.SUCCESS && !ObjectUtils.isEmpty(commonResp.getData())) {
                customerStrategyV4CacheOperation.save(cacheSaveReq);
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("执行Redis缓存借款营销方案操作时发生异常", cacheSaveReq));
        }
    }

    private CommonResp fetchFromConfiguration(CustomerStrategyV4Req req) {
        return configFunctions.fetchCustomerStrategyV2Local(req);
    }

    /**
     * 借款方案兜底逻辑
     *
     * @param req   入参
     * @param e     异常
     * @param start 起始时间
     * @return SystemPlanExecBo 经营计划参数
     */
    public CustomerStrategyV4RpcResp lendPlanDownGrade(CustomerStrategyV4Req req, Exception e, long start) {
        try {
            CustomerStrategyV4CacheFetchResp cacheFetchResp = customerStrategyV4CacheOperation.fetch(CustomerStrategyV4CacheFetchReq.builder()
                    .uid(req.getUid())
                    .bizType(req.getBizType())
                    .lendType(req.getLendType())
                    .build());
            LendRouteCacheStatusEnum routeCacheStatusEnum = cacheFetchResp.getCacheResp().getCacheStatus();
            if (routeCacheStatusEnum == LendRouteCacheStatusEnum.VALID) {
                LELog.warn(log, e, () -> "借款营销方案接口调用发生异常，降级到Redis缓存成功");
                LeLogMonitorLendRouteV4.customerStrategyDownGrade(req, "redis");
                CommonResp data = cacheFetchResp.getCacheResp().getData();
                //发送借款方案日志
                lendPlanOptimizationManage.syncRecordLendPlanLog(req, data, start, LogMonitorConstant.NUMBER_ONE, null, LogMonitorConstant.NUMBER_ZERO, LogMonitorConstant.NUMBER_ONE, true);
                return buildCustomerStrategyV2RpcRespFuse(data, e);
            }
            LELog.warn(log, e, () -> LogPayLoad.of("借款营销方案降级到redis失败 : " + cacheFetchResp.getCacheResp().getStatusDesc(), cacheFetchResp));
        } catch (Exception ex) {
            LELog.warn(log, ex, () -> LogPayLoad.of("借款营销方案降级到redis时发生异常", req));
        }

        LeLogMonitorLendRouteV4.customerStrategyDownGrade(req, "config");
        CommonResp commonResp = fetchFromConfiguration(req);
        //发送借款方案日志
        lendPlanOptimizationManage.syncRecordLendPlanLog(req, commonResp, start, LogMonitorConstant.NUMBER_ONE, null, LogMonitorConstant.NUMBER_ZERO, LogMonitorConstant.NUMBER_ONE, true);
        return buildCustomerStrategyV2RpcRespFuse(commonResp, e);
    }

    /**
     * 打印借款方案结果埋点信息
     *
     * @param resp 借款方案获取结果
     * @param req  借款方案请求参数
     */
    public void trackingCustomerStrategyResult(LendPlanResp resp, CustomerStrategyV4Req req) {
        try {
            Map<String, Object> custDataMap = Maps.newHashMap();
            custDataMap.put("req", req);
            custDataMap.put("resp", resp);
            // 构建埋点参数信息
            TrackingMessage message = TrackingMessage.builder()
                    .uid(req.getUid())
                    .eventCode(TrackingEventCode.TRADE_SERVER_TRIALPLAN)
                    .bizActionCode(LeBizActionCode.TRADE_LEND_TRAIL_CUSTOMER_STRATEGY.getBizActionCode())
                    .eventVersion(1)  // 设置事件版本号
                    .eventTime(new Date().getTime())  // 设置事件发生时间
                    .eventHierarchy(TrackingHierarchy.SERVER)  // 设置事件层次
                    .cjjId(ParameterThreadLocal.getCjjId())  // 设置CJJ ID，从线程局部变量中获取
                    .bizBehaviorId(req.getBizSerial())  // 设置业务行为ID
                    .status(TrackingStatus.SUCCESS)  // 设置追踪状态为真
                    .duration(new Date().getTime())  // 设置业务持续时间，从业务上下文中获取
                    .ext1(req.getAssetType())
                    .ext2(Objects.isNull(req.getBizType()) ? "" : req.getBizType().name())
                    .ext3(Objects.isNull(req.getLendType()) ? "" : req.getLendType().name())
                    .ext4(req.getLendStep())
                    .ext5(req.getScene())
                    .ext6(req.getBizSerial())
                    .custData(JSON.toJSONString(custDataMap))
                    .build();
            // 发送埋点信息
            trackingProducer.calc(message);
        } catch (Exception e) {
            // 日志记录异常
            LELog.warn(log, e, () -> "trackingCustomerStrategyResult error");
        }
    }


}
