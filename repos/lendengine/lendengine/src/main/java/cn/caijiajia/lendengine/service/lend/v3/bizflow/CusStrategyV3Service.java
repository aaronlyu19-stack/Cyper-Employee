package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.campaignloan.common.resp.RepaymentMethodResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.bo.CustomerStrategyBoV3;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants.MARKETING_STRATEGY;

@Slf4j
@Service
public class CusStrategyV3Service extends BizFlowLendService {

    public static final int SUCCESS = 200;
    //public static final int FAIL_WITHOUT_STRATEGY = 2001;
    public static final int FAIL_NO_LIMIT = 2002;
    public static final int FAIL_NO_CONFIG = 2003;


    @Autowired
    LendRouteV3FunctionService functionService;

    @Autowired
    private CustomerStrategyV4Service customerStrategyV4Service;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    @Qualifier("asyncLogThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor executor;

    @Override
    public String getBizNodeName() {
        return "客群策略节点";
    }

    @Override
    @FlowOrder
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_EXCUTE_LOAN_PLAN, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 context) {
        getCustomerStrategy(context);
        TraceMonitor.addStep(context.getLendRouteBoV3().getTraceSerial(), MARKETING_STRATEGY);
        return createSuccessProcessResult();
    }

    /**
     * 获取营销策略
     *
     * @param context   借款路由上下文
     */
    public void getCustomerStrategy(LendRouteContextV3 context) {
        LendRouteV3Bo lendRouteV3Bo = context.getLendRouteBoV3();
        //获取营销策略
        CommonResp commonResp = customerStrategyV2(lendRouteV3Bo, context);
        if (commonResp.getCode() == SUCCESS & !ObjectUtils.isEmpty(commonResp.getData())) {
            LoanPlanResp loanPlanResp = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect), LoanPlanResp.class);
            processPlanResp(loanPlanResp);
            CustomerStrategyBoV3 customerStrategy = Optional.ofNullable(context.getCustomerStrategyV3Bo())
                    .orElseGet(CustomerStrategyBoV3::new);
            customerStrategy.setSourceLoanPlanResp(loanPlanResp);
            context.setCustomerStrategyV3Bo(customerStrategy);
        } else if (commonResp.getCode() == FAIL_NO_LIMIT) {
            JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect));
            LoanPlanResp loanPlanResp = JSON.toJavaObject(jsonObject, LoanPlanResp.class);
            LendRouteV3Resp lendRouteV3esp = new LendRouteV3Resp();
            lendRouteV3esp.setMinLend(loanPlanResp.getMinLoanAmount().intValue());
            context.setLendRouteV3Resp(lendRouteV3esp);
            //对客额度需求，2002拆分为900005，900006
            failNoLimitException(lendRouteV3Bo, context, loanPlanResp);
            //兜底原逻辑
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.USER_AMOUNT_UNDER_LIMIT);
        } else if (commonResp.getCode() == FAIL_NO_CONFIG) {
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.CUSTOMER_USER_NO_CONFIG);
        }

    }


    private void failNoLimitException(LendRouteV3Bo lendRouteV3Bo, LendRouteContextV3 context, LoanPlanResp loanPlanResp) {
        Integer availableMaxLimit = lendRouteV3Bo.getAvailableMaxLimit();
        boolean checkMinLendLimit = customerStrategyV4Service.checkMinLendLimit(loanPlanResp.getMinLoanAmount().intValue(), availableMaxLimit);
        boolean haveNoAPIOrder = customerStrategyV4Service.validateLendingOrder(lendRouteV3Bo.getUid());
        if (checkMinLendLimit) {
            if (haveNoAPIOrder) {
                BizFlowExceptionUtil.throwException(context, ErrorRspCode.USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT);
            }
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.USER_AVAILABLE_LESS_MIN_AMOUNT_NO_LENDING_ORDERS);
        }
    }

    /**
     * 营销方案结果处理
     *
     * @param loanPlanResp
     */
    private void processPlanResp(LoanPlanResp loanPlanResp) {
        // 灵活还款需求还款方式过滤：如果同时存在灵活还款和随借随还，过滤掉随借随还
        List<RepaymentMethodResp> loanPlan = loanPlanResp.getLoanPlan();
        boolean hasFreeRepay = loanPlan.stream().filter(x -> RepaymentEnum.isFreeRepay(x.getRepaymentMethodCode())).findFirst().isPresent();
        loanPlan = hasFreeRepay ? loanPlan.stream().filter(x -> !RepaymentEnum.isRepayAny(x.getRepaymentMethodCode())).collect(Collectors.toList()) : loanPlan;
        loanPlanResp.setLoanPlan(loanPlan);
    }

    private CommonResp customerStrategyV2(LendRouteV3Bo lendRouteV3Bo, LendRouteContextV3 context) {
        CustomerStrategyV4Req v4Req = new CustomerStrategyV4Req();
        v4Req.setUid(lendRouteV3Bo.getUid());
        v4Req.setBizType(EnumUtils.safetyConvert(BizTypeCode.class, lendRouteV3Bo.getBizType()));
        v4Req.setBizSerial(lendRouteV3Bo.getBizSerial());
        // 获取额度列表
        List<GetLimitResp> limitRespList = queryLimitResult(lendRouteV3Bo, context);
        // 设置可用额度
        v4Req.setAvailableLimitSupplier(queryAvailableLimit(limitRespList, lendRouteV3Bo));
        setLendRouteV3BoAvailableLimit(limitRespList, lendRouteV3Bo);
        v4Req.setBizTypeTagCodeSet(lendRouteV3Bo.getBizTypeTagCodeSet());
        v4Req.setLendType(StringUtils.isBlank(lendRouteV3Bo.getLendType()) ? LendTypeCode.LOAN : LendTypeCode.valueOf(lendRouteV3Bo.getLendType()));
        v4Req.setAssetType(lendRouteV3Bo.getAssetType());
        v4Req.setLendStep(LendengineConstants.LEND_STEP_LEND_ROUTE);
        // 获取客户借款方案
        CustomerStrategyV4RpcResp customerStrategyV4RpcResp = customerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(v4Req);
        return customerStrategyV4RpcResp.getCommonResp();
    }


    /**
     * 查询用户额度结果
     *
     * @param lendRouteV3Bo 借贷路由信息，包含用户ID和业务类型
     * @param context       路由上下文
     * @return 返回一个包含用户限额信息的列表
     */
    public List<GetLimitResp> queryLimitResult(LendRouteV3Bo lendRouteV3Bo, LendRouteContextV3 context) {
        if (context.getLimitResult() == null) {
            Callable<List<GetLimitResp>> limitRespCallable = () -> creditAccountFeignClient.listLimitsV1(GetLimitReq.builder()
                            .uid(lendRouteV3Bo.getUid())
                            .businessTypes(Lists.newArrayList(lendRouteV3Bo.getBizType()))
                            .requireMarketLimit(false)
                            .build());
            Future<List<GetLimitResp>> future = executor.submit(limitRespCallable);
            context.setLimitResult(future);
        }
        try {
            return context.getLimitResult().get();
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("查询用户额度结果异常", lendRouteV3Bo.getUid(), lendRouteV3Bo.getBizType()));
            return creditAccountFeignClient.listLimitsV1(GetLimitReq.builder()
                    .uid(lendRouteV3Bo.getUid())
                    .businessTypes(Lists.newArrayList(lendRouteV3Bo.getBizType()))
                    .requireMarketLimit(false)
                    .build());
        }
    }

    /**
     * 异步查询用户额度结果
     * @param lendRouteV3Bo     借款路由输入
     * @param context           借款路由上下文
     */
    public void asyncQueryLimitResult(LendRouteV3Bo lendRouteV3Bo, LendRouteContextV3 context) {
        Callable<List<GetLimitResp>> limitRespCallable = () -> creditAccountFeignClient.listLimitsV1(GetLimitReq.builder()
                .uid(lendRouteV3Bo.getUid())
                .businessTypes(Lists.newArrayList(lendRouteV3Bo.getBizType()))
                .requireMarketLimit(false)
                .build());
        Future<List<GetLimitResp>> future = executor.submit(limitRespCallable);
        context.setLimitResult(future);
    }

    /**
     * 查询可用额度
     *
     * @param lendRouteV3Bo 借贷路由信息，包含用户ID和业务类型
     * @return 返回用户在指定业务类型下的可用额度，如果没有查询到则返回0
     */
    public Integer queryAvailableLimit(List<GetLimitResp> limitRespList, LendRouteV3Bo lendRouteV3Bo) {
        if (CollectionUtils.isEmpty(limitRespList)) {
            return 0;
        }
        return Optional.of(limitRespList).map(list -> list.get(0)).map(GetLimitResp::getRiskAvailableAcl).orElse(0);
    }

    /**
     * 设置借呗路由V3业务对象的可用额度和对客额度
     *
     * @param limitRespList 限制响应列表，包含额度信息
     * @param lendRouteV3Bo 借呗路由V3业务对象，用于设置和存储额度信息
     */
    public void setLendRouteV3BoAvailableLimit(List<GetLimitResp> limitRespList, LendRouteV3Bo lendRouteV3Bo) {
        //获取实际可用额度放入上下文，后续校验额度使用
        if (!CollectionUtils.isEmpty(limitRespList)) {
            GetLimitResp getLimitResp = limitRespList.get(0);
            lendRouteV3Bo.setAvailableMaxLimit(LEUtils.nvl(getLimitResp.getRiskAvailableAcl(), 0));
        }
    }

}
