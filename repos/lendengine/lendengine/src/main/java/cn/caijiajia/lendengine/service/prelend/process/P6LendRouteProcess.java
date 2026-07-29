package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.common.constant.PreLoanConstant;
import cn.caijiajia.lendengine.common.preloan.*;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.prelend.BizFlowPreLendService;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.*;
import static cn.caijiajia.lendengine.common.constant.PreLoanConstant.LEND_ROUTE_TYPE_KEY;
import static cn.caijiajia.lendengine.common.constant.PreLoanConstant.PRE_LOAN_ROUTE_PROCESS_ERROR;

/**
 * 预借款-路由
 *
 * @author gyk
 * @date 2022/4/19 02:54 PM
 */
@Slf4j
@Service
public class P6LendRouteProcess extends BizFlowPreLendService {

    //额度重审用户标识,用于资金路由入参
    public static final String PRELOAN_TAG_LIMIT_REVIEW = "limitReview";
    @Autowired
    private LendRouteV3Service lendRouteV3Service;
    @Autowired
    private PreLoanManageService preLoanManageService;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private PendingLendRequestService pendingLendRequestService;
    @Autowired
    private LendengineProducer lendengineProducer;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> context) {
        // 获取请求参数中的预确认信息和待处理的借款请求信息
        PreLendExecutionReq req = context.getRequestParam().getPreLendExecutionReq();
        PendingLendRequestBo pendingLendRequestBo = context.getRequestParam().getPendingLendRequestBo();

        // 调用预贷款路由服务，获取出资方信息
        LendRouteV3Resp lendRouteV3Resp = doPreLoanRoute(req, pendingLendRequestBo, context);

        // 处理未成功路由或未指定出资方的情况
        if (null == lendRouteV3Resp ||
                (BooleanUtils.isFalse(lendRouteV3Resp.isSuccess()) && StringUtils.isEmpty(lendRouteV3Resp.getAssetBank()))) {
            // 记录预贷款失败信息，原因为空路由
            preLoanManageService.preLoanFailedWithReason(req.getUid(), req.getLoanLifeToken(),
                    pendingLendRequestBo.getId(), null, PreLoanFailReason.FAILED_BY_ROUTE_ASSET,
                    PreLoanConstant.PRE_LOAN_NOT_ROUTE_FAIL_CODE,
                    PreLoanConstant.PRE_LOAN_NOT_ROUTE_FAIL_MESSAGE);
            throw ExceptionUtils.newClientException(ROUTER_RESULT_NULL_ERROR);
        }
        // 设置资金出借模式
        context.getRequestParam().setFundLendMode(lendRouteV3Resp.getFundLendMode());

        // 初始化状态校验
        if (pendingLendRequestService.preLoanIsNotInit(pendingLendRequestBo.getUid(), pendingLendRequestBo.getLendType())) {
            // 记录预贷款失败信息，原因为系统异常
            preLoanManageService.preLoanFailedWithReason(req.getUid(), req.getLoanLifeToken(),
                    pendingLendRequestBo.getId(), null, PreLoanFailReason.FAILED_LOAN_BY_REPEAT_SUBMIT,
                    PreLoanConstant.PRE_LOAN_SYSTEM_ERROR_CODE,
                    PreLoanConstant.PRE_LOAN_SYSTEM_ERROR_MESSAGE);
            throw ExceptionUtils.newClientException(PRE_LOAN_SYSTEM_ERROR);
        }

        // 更新预贷款请求的状态和指定的出资方
        pendingLendRequestService.updatePreLoanProcessingAndAsset(pendingLendRequestBo.getId(), lendRouteV3Resp.getAssetBank(), lendRouteV3Resp.getAssetProductId());

        // 更新上下文
        pendingLendRequestBo.setAssetBank(lendRouteV3Resp.getAssetBank());
        pendingLendRequestBo.setAssetId(lendRouteV3Resp.getAssetProductId());
        context.getRequestParam().setPendingLendRequestBo(pendingLendRequestBo);

        // 发送预借款操作日志消息
        lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken(req.getLoanLifeToken())
                .bank(lendRouteV3Resp.getAssetBank())
                .assetId(lendRouteV3Resp.getAssetProductId())
                .build());

        // 返回成功处理结果
        return createSuccessProcessResult();
    }


    /**
     * 查询用户的可用额度
     * 根据请求金额、用户ID和业务类型，查询用户在特定业务类型下的可借金额，并返回其中较小值
     *
     * @param uid     用户的唯一标识
     * @param bizType 业务类型标识
     * @return 返回可借金额与请求金额中较小的数值
     * @throws Exception 如果无法获取可用额度信息，则抛出异常
     */
    private Integer queryAvailableAmount(String uid, String bizType) {
        // 构建请求模型，查询用户在指定业务类型下的额度信息
        GetLimitReq getLimitReq = GetLimitReq.builder()
                .uid(uid)
                .businessTypes(Lists.newArrayList(bizType))
                .requireMarketLimit(false)
                .build();

        // 调用Feign客户端，查询用户的额度信息
        List<GetLimitResp> getLimitRespList = creditAccountFeignClient.listLimitsV1(getLimitReq);
        if (CollectionUtils.isEmpty(getLimitRespList)) {
            throw ExceptionUtils.newClientException(AVAILABLE_LIMIT_FETCH_ERROR);
        }
        // 从额度响应列表中筛选出指定业务类型的额度信息，并确保其存在
        Optional<GetLimitResp> optionalGetLimitResp = Optional.of(getLimitRespList).orElse(new ArrayList<>()).stream().filter(getLimitResp -> getLimitResp.getBusinessType().equals(bizType)).findFirst();

        // 如果指定业务类型的额度信息不存在，则抛出异常
        if (!optionalGetLimitResp.isPresent()) {
            throw ExceptionUtils.newClientException(AVAILABLE_LIMIT_FETCH_ERROR);
        }

        // 返回请求金额与可用额度中较小的值
        return optionalGetLimitResp.get().getRiskAvailableAcl();
    }


    /**
     * 获取借款生命周期
     * 该方法首先尝试从传入的PreSureReq对象中获取贷款生命周期令牌，如果存在且不为空，则直接返回。
     * 如果PreSureReq对象中的贷款生命周期令牌为空，那么将尝试从PendingLendRequestBo对象中获取贷款令牌
     * 如果存在且不为空，则返回该贷款令牌。
     * 如果两个对象中的令牌都为空或不存在，则生成一个唯一的UUID字符串并返回。
     *
     * @param req                  预先确保请求对象，可能包含贷款生命周期令牌。
     * @param pendingLendRequestBo 待处理的贷款请求业务对象，可能包含贷款令牌。
     * @return 返回贷款生命周期令牌或贷款令牌，如果都不存在，则返回一个唯一的UUID字符串。
     */
    private String getLoanLifeToken(PreLendExecutionReq req, PendingLendRequestBo pendingLendRequestBo) {
        // 尝试从请求对象中获取贷款生命周期令牌，如果存在则返回
        if (StringUtils.isNotEmpty(req.getLoanLifeToken())) {
            return req.getLoanLifeToken();
        }
        // 如果请求对象中的贷款生命周期令牌不存在，尝试从待处理贷款请求对象中获取贷款令牌，如果存在则返回
        if (null != pendingLendRequestBo && StringUtils.isNotEmpty(pendingLendRequestBo.getLendToken())) {
            return pendingLendRequestBo.getLendToken();
        }
        // 如果以上两个对象中都不存在令牌，则生成并返回一个唯一的UUID字符串
        return UUID.randomUUID().toString();
    }

    /**
     * 构建预借款V3版本的请求参数
     *
     * @param context   包含预借款请求上下文信息的对象
     * @param req       包含用户预借款请求信息的对象
     * @param requestBo 包含待处理的借款请求业务对象
     * @return LendRouteV3Req 预借款V3版本的请求参数对象
     */
    private LendRouteV3Req buildLendV3Param(PreLendExecutionReq req, PendingLendRequestBo requestBo, ProcessContext<PreLoanProcessContext> context) {
        LendRouteV3Req lendRouteV3Req = new LendRouteV3Req();
        // 设置用户ID、业务类型和借款来源
        lendRouteV3Req.setUid(req.getUid());
        lendRouteV3Req.setBizType(req.getBizType());
        lendRouteV3Req.setLendSource(LendSourceCode.APP.name());
        // 设置业务序列号和资产类型
        lendRouteV3Req.setBizSerial(getLoanLifeToken(req, requestBo));
        lendRouteV3Req.setAssetType(AssetTypeEnum.HEAVY.name());
        // 设置借款金额
        Integer availableLimit = queryAvailableAmount(req.getUid(), req.getBizType());
        context.getRequestParam().setAvailableLimit(availableLimit);
        lendRouteV3Req.setLendAmount(Math.min(req.getLendAmount(), availableLimit));
        // 设置借款阶段和还款类型
        lendRouteV3Req.setStage(req.getStage());
        lendRouteV3Req.setRepayType(req.getRepaymentWayType());
        // 设置借款类型为预借款
        lendRouteV3Req.setLendType(LendTypeCode.PRELOAN.name());
        // 透传客户协议支付通道
        String repayCardId = LEUtils.nvl(requestBo.getRepayCardId(), requestBo.getLendCardId());
        lendRouteV3Req.setRepayCardId(repayCardId);
        //设置额度重审用户标识
        if (preLoanManageService.isLimitReviewPreLoan(req)) {
            lendRouteV3Req.setPreLoanTag(PRELOAN_TAG_LIMIT_REVIEW);
        }
        return lendRouteV3Req;
    }

    /**
     * 执行预贷款路由
     *
     * @param context   流程上下文对象，包含预贷款请求上下文信息
     * @param req       预贷款请求对象，包含用户和贷款信息
     * @param requestBo 待处理的贷款请求业务对象
     * @return LendRouteV3Resp 贷款路由响应对象，包含路由结果信息
     */
    private LendRouteV3Resp doPreLoanRoute(PreLendExecutionReq req, PendingLendRequestBo requestBo, ProcessContext<PreLoanProcessContext> context) {
        // 初始化业务数据集合，并设置贷款路由类型
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put(LEND_ROUTE_TYPE_KEY, LoanServiceMapLeSceneEnum.HEAVY_LEND_ROUTE_TRIAL.getCode());
        // 将业务数据添加到线程本地上下文中
        FlowTraceContextThreadLocal.addBizData(bizData);
        try {
            // 调用贷款路由服务，传入构建的贷款参数
            return lendRouteV3Service.lendRoute(buildLendV3Param(req, requestBo, context));
        } catch (Exception e) {
            LendExceptionMsg lendExceptionMsg = new LendExceptionMsg();
            // 发送神策
            preLoanManageService.sendLendExceptionMsg(lendExceptionMsg, PRE_LOAN_ROUTE_PROCESS_ERROR, requestBo.getUid(), e);
            // 路由失败时，记录失败原因并抛出异常
            preLoanManageService.preLoanFailedWithReason(req.getUid(), req.getLoanLifeToken(),
                    requestBo.getId(), null, PreLoanFailReason.FAILED_BY_ROUTE_ASSET,
                    PreLoanConstant.PRE_LOAN_ROUTE_FAIL_CODE,
                    PreLoanConstant.PRE_LOAN_ROUTE_FAIL_MESSAGE);
            throw e;
        }
    }


}
