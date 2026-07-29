package cn.caijiajia.accountingoperation.service.manualdeduct;

import cn.caijiajia.accountingconfig.workshop.AccountBillClient;
import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductBatchManage;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductDataRecordManage;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.OperatorGroupConfigBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductConfigBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductSubmitBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskRequestBo;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.bo.trail.TrailCommonReq;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.OrderTrialItem;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.constants.BizFlowKeyEnum;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.msg.ManualDeductResultNewMsg;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryAllResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyTrailResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.manualdeduct.*;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.*;
import cn.caijiajia.accountingoperation.mapper.ManualDeductDataRecordMapper;
import cn.caijiajia.accountingoperation.mapper.ManualDeductionFlowMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.proxy.ChannelCoreProxy;
import cn.caijiajia.accountingoperation.proxy.LoanProxy;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.*;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.service.impl.querycard.AoCardServiceImpl;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.util.*;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldResultResp;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.dict.starter.annotations.Dict;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import com.google.common.collect.Lists;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.common.constants.Constants.TIME_HOUR_MINUTES_FORMAT;

/**
 * 手动扣款通用服务类
 * <p>
 * 提供手动扣款相关的核心业务逻辑，包括：
 * <ul>
 *   <li>订单查询和试算</li>
 *   <li>Ares一键扣款</li>
 *   <li>批量扣款</li>
 *   <li>扣款提交和结果处理</li>
 *   <li>卡信息管理</li>
 *   <li>扣款任务管理</li>
 * </ul>
 *
 * @author moruihai
 * @since 2021-08-02
 */
@Service
@Slf4j
public class ManualDeductCommonService {
    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    @Setter
    private LoanProxy loanProxy;

    @Autowired
    private ManualDeductionRpcService manualDeductionRpcService;

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    @Autowired
    @Setter
    private AssetLabelFeignClientProxy assetLabelFeignClientProxy;

    @Autowired
    private ManualDeductDataRecordMapper manualDeductDataRecordMapper;

    @Autowired
    private ManualDeductionFlowMapper manualDeductionFlowMapper;

    @Autowired
    private ManualDeductDataRecordManage manualDeductDataRecordManage;

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Dict(code = "REPAY_ERROR_MSG")
    private LinkedHashMap<String, DictItem> repayErrorMsg;

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private CardProxy cardProxy;

    @Autowired
    private Configs configs;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    /**
     * 默认错误信息
     */
    private static String DEFAULT_SAFETY_MSG_CODE = "DEFAULT";

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    @Autowired
    @Setter
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private CardCommonService cardCommonService;

    @Autowired
    private ManualDeductBatchManage manualDeductBatchManage;

    @Autowired
    @Setter
    private ChannelCoreProxy channelCoreProxy;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private ADFunctions adFunctions;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;
    @Autowired
    private EnjoyService enjoyService;
    @Resource(name = "aresDeductExecutor")
    private ThreadPoolTaskExecutor aresDeductExecutor;
    @Resource(name = "manualDeductBatchExecutor")
    private ThreadPoolTaskExecutor manualDeductBatchExecutor;

    @Resource(name = "manualDeductExecutor")
    private ThreadPoolTaskExecutor manualDeductExecutor;
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private BizflowGrayService bizflowGrayService;

    @Autowired
    private AccountBillWorkShopService accountBillWorkShopService;

    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;


    private static final String HNB = "HNB";
    private static final String HNB_NAME = "还呗";
    /**
     * 苏宁银行bank
     */
    private static final String SUNING_BANK = "SNBANK";

    @Autowired
    private AccountBillClient accountBillClient;
    @Autowired
    private CheckCommonService checkCommonService;

    /**
     * 人工扣款订单查询
     * <p>
     * 根据客户号、订单号、UID等条件查询待扣款订单信息
     *
     * @param manualDeductInfoQueryReq 查询请求参数
     * @return 订单查询结果，包含订单列表和客户信息
     */
    public ManualDeductInfoQueryResp manualOrderQuery(ManualDeductInfoQueryReq manualDeductInfoQueryReq) {
        log.debug("manual order query, customerNo={}, orderNo={}, uid={}",
                manualDeductInfoQueryReq.getCustomerNo(),
                manualDeductInfoQueryReq.getOrderNo(),
                manualDeductInfoQueryReq.getUid());
        String customerNo = manualDeductInfoQueryReq.getCustomerNo();
        String orderNo = manualDeductInfoQueryReq.getOrderNo();
        String uid = manualDeductInfoQueryReq.getUid();
        String deductTag = manualDeductInfoQueryReq.getDeductTag();
        String mobileNo = manualDeductInfoQueryReq.getMobileNo();
        List<String> statusList = Arrays.asList(StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name(), StageOrderStatus.THIRD_PAYING.name());
        // 是否逾期查询
        boolean isExceedQuery = Constants.DEDUCT_TAG_O.equals(deductTag);

        // 参数校验
        checkManualDeductInfoQueryReq(customerNo, orderNo, uid);
        if (!Constants.DEDUCT_TAG_O.equals(deductTag) && !Constants.DEDUCT_TAG_A.equals(deductTag)) {
            throw new CjjClientException(9999, "查询标签错误");
        }

        List<ManualDeductInfoQueryResp.OrderInfo> handleOrderInfoList = new ArrayList<>();

        // 获取客户信息
        CustomerInfoRes customerResp = getCustomerInfo(uid, mobileNo, customerNo);
        boolean customerRespIsNull = (customerResp == null);
        uid = !customerRespIsNull ? customerResp.getUid() : uid;
        List<String> orderNoList = StringUtils.isBlank(orderNo) ? null : Collections.singletonList(orderNo);

        // 查询订单
        List<OrdersInfo> ordersInfoList = loanProxy.getOrdersInfo(orderNoList, uid, statusList).getOrdersInfoList();

        // 根据订单uid获取客户信息
        if (customerRespIsNull && StringUtils.isNotBlank(ordersInfoList.get(0).getUid())) {
            uid = ordersInfoList.get(0).getUid();
            customerResp = getCustomerInfo(uid, mobileNo, customerNo);
        }
        if (customerResp == null) {
            log.debug("customer info not found");
            return null;
        }

        // 过滤页面条件
        List<OrdersInfo> targetFilterOrdersInfos = filterCondition(ordersInfoList,
                manualDeductInfoQueryReq,
                customerResp,
                isExceedQuery);
        log.debug("过滤页面条件后的结果 = {}", JSON.toJSONString(targetFilterOrdersInfos));
        if (CollectionUtils.isEmpty(targetFilterOrdersInfos)) {
            log.debug("filtered order list is empty");
            return null;
        }

        // 查询信息
        for (OrdersInfo ordersInfo : targetFilterOrdersInfos) {
            // 处理订单集合
            ManualDeductInfoQueryResp.OrderInfo orderInfo = handleOrderInfoList(ordersInfo, isExceedQuery);
            handleOrderInfoList.add(orderInfo);
        }
        // 转换返回结果
        return conversionManualDeductInfoQueryResp(handleOrderInfoList, customerResp, manualDeductInfoQueryReq);
    }

    /**
     * 人工扣款试算
     * <p>
     * 对选定的订单进行扣款试算，计算各项费用和可扣款金额
     *
     * @param manualDeductionTrailReq 试算请求参数
     * @return 试算结果，包含各项费用明细和可扣款金额
     */
    public ManualDeductionTrailResp manualDeductTrail(ManualDeductionTrailReq manualDeductionTrailReq) {
        String bizSerial = UUID.randomUUID().toString();
        String uid = manualDeductionTrailReq.getUid();
        List<String> orderNoList = manualDeductionTrailReq.getTrailOrderInfoList().stream().map(TrailOrderInfo::getOrderNo).distinct().collect(Collectors.toList());
        ManualDeductContext manualDeductContext = ManualDeductContext.builder()
                .trailReq(manualDeductionTrailReq)
                .orderNoList(orderNoList)
                .uid(uid)
                .operator(manualDeductionTrailReq.getOperator())
                .build();

        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.MANUAL_DEDUCT_TRAIL_FLOW;
        BizflowResp bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, ()->manualDeductContext);

        //提交还款申请提交状态进行进一步处理
        if (BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
            return manualDeductContext.getTrailResp();
        } else {
            log.warn("manual deduct trail failed: {}", bizflowResp.getMessage());
            // 优化抛出异常描述
            String errorInfo = standardErrorMsg(bizflowResp.getMessage());
            throw new CjjClientException(9999, errorInfo);
        }
    }

    /**
     * Ares一键扣款试算
     * <p>
     * 并行执行订单制和账单制试算，计算可扣款金额范围
     *
     * @param manualDeductionAresTrailReq 试算请求参数
     * @return 试算结果，包含订单制和账单制的扣款金额
     */
    public ManualDeductionAresTrailResp manualDeductAresTrail(ManualDeductionAresTrailReq manualDeductionAresTrailReq){
        // 获取客户信息
        CustomerInfoRes customerResp = getCustomerInfo(manualDeductionAresTrailReq.getUid(), null, null);
        ManualDeductionAresTrailResp resp = new ManualDeductionAresTrailResp();
        resp.setCustomerNo(customerResp.getCustomerNo());
        resp.setCustomerName(customerResp.getName());
        List<OrderTrailDetail> orderDetails = Lists.newArrayList();
        List<BillTrailDetail> billDetails = Lists.newArrayList();
        resp.setOrderDetails(orderDetails);
        resp.setBillDetails(billDetails);
        //根据uid查询订单信息
        ManualDeductInfoQueryResp aresInfoQueryResp = manualdeductAresQuery(customerResp, manualDeductionAresTrailReq.getDeductTagEnum(), null);
        List<ManualDeductInfoQueryResp.OrderInfo> orderInfoList = Objects.isNull(aresInfoQueryResp) ? null : aresInfoQueryResp.getOrderInfoList();
        String uid = Objects.isNull(aresInfoQueryResp) ? null : aresInfoQueryResp.getUid();

       try {
           //订单制试算
           CompletableFuture<List<ManualDeductionTrailResp>> orderTrial = CompletableFuture.supplyAsync(()->
                   aresOrderTrial(manualDeductionAresTrailReq.getOperator(), orderInfoList, uid, manualDeductionAresTrailReq.getDeductTagEnum()), manualDeductExecutor);

           //账单制试算
           CompletableFuture<EnjoyTrailResp> billTrial = CompletableFuture.supplyAsync(()-> aresBillTrial(customerResp.getUid(), manualDeductionAresTrailReq.getDeductTagEnum()), manualDeductExecutor);

           //等待订单制、账单制都执行完毕
           CompletableFuture<Void> future = CompletableFuture.allOf(orderTrial, billTrial);
           future.join();

           List<ManualDeductionTrailResp> manualDeductionTrailResps = orderTrial.join();
           if (CollectionUtils.isNotEmpty(manualDeductionTrailResps)){
               //计算订单制可扣款范围
               calculateAresDeductOrderAmount(manualDeductionTrailResps, resp);
           }
           EnjoyTrailResp enjoyTrailResp = billTrial.join();
           if (Objects.nonNull(enjoyTrailResp)){
               resp.setMaxBillAmount(enjoyTrailResp.getDeductAmount());
               resp.setBillDetails(enjoyTrailResp.getBillDetails());
           }
           //计算金额
           convertAresRespAmount(resp, manualDeductionAresTrailReq.getDeductTagEnum(),  manualDeductionAresTrailReq.getOperator());
       } catch (Exception ex){
           log.warn("ares trail failed", ex);
           throw new CjjClientException(12001,"扣款试算异常");
       }

        return resp;
    }

    /**
     * Ares一键扣款提交
     * <p>
     * 执行卡轮询流程进行扣款
     *
     * @param manualDeductionAresSubmitReq 扣款提交请求参数
     * @return 扣款提交结果
     */
    public ManualDeductionAresSubmitResp manualDeductAresSubmit(ManualDeductionAresSubmitReq manualDeductionAresSubmitReq){
        // 如果灰度内走卡轮询流程
        return manualDeductAresSubmitV2(manualDeductionAresSubmitReq, System.currentTimeMillis());
    }

    /**
     * 判断Ares是否在V2灰度内
     *
     * @param uid 用户ID
     * @return true-在灰度内，false-不在灰度内
     */
    public boolean aresManualDeductV2GraySwitch(String uid) {
        // 获取灰度配置
        CommonGraySwitchConfigBo aresGraySwitchConfigBo = configs.getAresManualDeductV2GraySwitchConfigBo();
        // 判断是否在灰度内
        return CommonGrayUtil.inGray(aresGraySwitchConfigBo, uid);
    }

    /**
     * 判断Ares是否在V3灰度内
     *
     * @param uid 用户ID
     * @return true-在灰度内，false-不在灰度内
     */
    public boolean aresManualDeductV3GraySwitch(String uid) {
        // 获取灰度配置
        CommonGraySwitchConfigBo aresGraySwitchConfigBo = configs.getAresManualDeductV3GraySwitchConfigBo();
        // 判断是否在灰度内
        return CommonGrayUtil.inGray(aresGraySwitchConfigBo, uid);
    }

    /**
     * Ares一键扣款提交V2版本（卡轮询流程）
     *
     * @param manualDeductionAresSubmitReq 扣款提交请求参数
     * @param startTime 开始时间戳
     * @return 扣款提交结果
     */
    private ManualDeductionAresSubmitResp manualDeductAresSubmitV2(ManualDeductionAresSubmitReq manualDeductionAresSubmitReq, long startTime) {
        // 扣款时间段检查
        checkManualDeductTime(manualDeductionAresSubmitReq.getOperator());
        //前置校验
        checkAresSubmit(manualDeductionAresSubmitReq);
        // 获取扣款任务请求对象
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = convertManualDeductTaskRequestBo(manualDeductionAresSubmitReq);
        // 获取扣款任务对象
        ManualDeductTaskBo manualDeductTaskBo = convertManualDeductTaskBo(manualDeductionAresSubmitReq, manualDeductTaskRequestBo);
        // 保存扣款请求和扣款任务
        saveManualDeductTask(manualDeductTaskRequestBo, Lists.newArrayList(manualDeductTaskBo));
        ManualDeductTaskContext manualDeductTaskContext = null;
        try {
            // 执行卡轮询扣款任务
            manualDeductTaskContext = executeManualDeductTask(manualDeductTaskRequestBo, manualDeductTaskBo, startTime);
        } catch (Exception e) {
            log.warn("ares submit failed, requestSerial={}, deductNo={}",
                    manualDeductTaskRequestBo.getRequestSerial(),
                    manualDeductTaskBo.getDeductNo(), e);
            // 更新扣款任务状态
            String message = getShortMessage(e.getMessage());
            manualDeductTaskRepository.updateManualDeductTaskRequestStatus(manualDeductTaskRequestBo.getRequestSerial(), ManualDeductTaskStatus.FAILURE, null, message);
            if (e instanceof CjjClientException)
                throw (CjjClientException) e;
            else
                throw e;
        }
        manualDeductTaskRepository.updateManualDeductTaskRequestStatus(manualDeductTaskRequestBo.getRequestSerial(), ManualDeductTaskStatus.SUCCESS, null, null);
        return manualDeductTaskContext.getManualDeductionAresSubmitResp();
    }

    /**
     * 获取短错误信息
     * <p>
     * 标准化错误信息并截取到最大长度
     *
     * @param message 原始错误信息
     * @return 处理后的错误信息
     */
    public String getShortMessage(String message) {
        message = standardErrorMsg2(message);
        int maxErrorLength = configs.getManualDeductConfigBo().getMaxErrorLength();
        return StringUtils.isBlank(message) ? Constants.MANUAL_DEDUCT_TASK_SUBMIT_FAIL : StringUtils.left(message, maxErrorLength);
    }


    /**
     * 批量订单扣款V2版本
     * <p>
     * 保存扣款任务到数据库，由定时任务异步执行
     *
     * @param manualDeductionBatchReqV2 批量扣款请求参数
     * @return 批量扣款响应结果
     */
    public ManualDeductionBatchResp batchManualDeductV2(ManualDeductionBatchReqV2 manualDeductionBatchReqV2) {
        // 扣款时间段检查
        checkManualDeductTime(manualDeductionBatchReqV2.getOperatorId());
        ManualDeductionBatchResp manualDeductionBatchResp = new ManualDeductionBatchResp();
        manualDeductionBatchResp.setBizSerial(manualDeductionBatchReqV2.getBizSerial());
        // 获取扣款任务请求对象
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = convertManualDeductTaskRequestBo(manualDeductionBatchReqV2);
        // 获取扣款任务对象
        List<ManualDeductTaskBo> manualDeductTaskBoList = convertManualDeductTaskBo(manualDeductionBatchReqV2, manualDeductTaskRequestBo);
        // 保存扣款请求和扣款任务
        BatchDeductSubmitRespCodeEnum batchDeductSubmitRespCodeEnum = BatchDeductSubmitRespCodeEnum.S;
        try {
            saveManualDeductTask(manualDeductTaskRequestBo, manualDeductTaskBoList);
        } catch (Exception e) {
            batchDeductSubmitRespCodeEnum = BatchDeductSubmitRespCodeEnum.F;
            log.error("batchManualDeduct error,bizSerial:{}, manualDeductionBatchReqV2:{}", manualDeductionBatchReqV2.getBizSerial(),JSON.toJSONString(manualDeductionBatchReqV2), e);
        }
        manualDeductionBatchResp.setCode(batchDeductSubmitRespCodeEnum.getCode());
        manualDeductionBatchResp.setRespMsg(batchDeductSubmitRespCodeEnum.getDesc());
        return manualDeductionBatchResp;
    }

    /**
     *  获取扣款任务请求对象
     * @param manualDeductionBatchReqV2
     * @param manualDeductTaskRequestBo
     * @return
     */
    private List<ManualDeductTaskBo> convertManualDeductTaskBo(ManualDeductionBatchReqV2 manualDeductionBatchReqV2, ManualDeductTaskRequestBo manualDeductTaskRequestBo) {
        List<ManualDeductTaskBo> manualDeductTaskBos = manualDeductionBatchReqV2.getDeductItems().stream().map(deductItem -> {
            String deductNo = UUID.randomUUID().toString();
            return ManualDeductTaskBo.builder()
                    .requestSerial(manualDeductTaskRequestBo.getRequestSerial())
                    .deductNo(deductNo)
                    .uid(deductItem.getUid())
                    .deductAmount(deductItem.getDeductAmount())
                    .manualDeductTaskStatus(ManualDeductTaskStatus.INIT)
                    .build();
        }).collect(Collectors.toList());
        log.debug("manualDeductTaskBo:{}", JSON.toJSONString(manualDeductTaskBos));
        return manualDeductTaskBos;
    }

    /**
     * 转换扣款任务请求对象
     *
     * @param manualDeductionBatchReqV2 批量扣款请求参数
     * @return 扣款任务请求对象
     */
    private ManualDeductTaskRequestBo convertManualDeductTaskRequestBo(ManualDeductionBatchReqV2 manualDeductionBatchReqV2) {
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = ManualDeductTaskRequestBo.builder()
                .requestSerial(UUID.randomUUID().toString())
                .entrance(ManualDeductEntranceEnum.Ares)
                .requestType(ManualDeductRequestTypeEnum.BATCH_MANUAL_DEDUCT)
                .operator(manualDeductionBatchReqV2.getOperatorId())
                .extraOperator(manualDeductionBatchReqV2.getExtraOperator())
                .deductType(DeductTagEnum.O)
                .batchNo(manualDeductionBatchReqV2.getBizSerial())
                .manualDeductTaskStatus(ManualDeductTaskStatus.INIT)
                .userRequired(Indicator.B.name()).build();
        log.debug("manualDeductionAresSubmitReq:{}, manualDeductTaskRequestBo:{}", JSON.toJSONString(manualDeductTaskRequestBo), JSON.toJSONString(manualDeductTaskRequestBo));
        return manualDeductTaskRequestBo;
    }

    /**
     * 执行卡轮询扣款任务
     * <p>
     * 创建扣款任务上下文并启动业务流程
     *
     * @param manualDeductTaskRequestBo 扣款任务请求对象
     * @param manualDeductTaskBo 扣款任务对象
     * @param startTime 开始时间戳
     * @return 扣款任务上下文
     */
    private ManualDeductTaskContext executeManualDeductTask(ManualDeductTaskRequestBo manualDeductTaskRequestBo, ManualDeductTaskBo manualDeductTaskBo, long startTime) {
        String bizSerial = StringUtils.isNotBlank(manualDeductTaskBo.getDeductNo()) ? manualDeductTaskBo.getDeductNo() : UUID.randomUUID().toString();
        ManualDeductTaskContext manualDeductTaskContext = ManualDeductTaskContext.builder()
                .manualDeductTaskRequestBo(manualDeductTaskRequestBo)
                .manualDeductTaskBo(manualDeductTaskBo)
                .uid(manualDeductTaskBo.getUid())
                .requestSerial(manualDeductTaskRequestBo.getRequestSerial())
                .deductNo(manualDeductTaskBo.getDeductNo())
                .requestType(manualDeductTaskRequestBo.getRequestType())
                .startTime(startTime)
                .build();
        if (ManualDeductRequestTypeEnum.MANUAL_DEDUCT == manualDeductTaskRequestBo.getRequestType()) {
            // 初始化一键扣款的响应结果
            ManualDeductionAresSubmitResp manualDeductionAresSubmitResp = ManualDeductionAresSubmitResp.builder()
                    .billSubmitDetails(Lists.newArrayList())
                    .orderSubmitDetails(Lists.newArrayList())
                    .result(Boolean.FALSE).build();
            manualDeductTaskContext.setManualDeductionAresSubmitResp(manualDeductionAresSubmitResp);
        }
        BizflowResp bizflowResp = null;
        try {
            // 更新扣款任务状态处理中
            manualDeductTaskRepository.updateManualDeductTaskStatus(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), ManualDeductTaskStatus.PROCESSING, ManualDeductTaskStatus.INIT, null);
            bizflowResp = startBizflow(bizSerial, manualDeductTaskContext);
        } catch (Exception e) {
            log.debug("deduct submit failed, requestSerial={}, deductNo={}",
                    manualDeductTaskContext.getRequestSerial(),
                    manualDeductTaskContext.getDeductNo(), e);
            // 更新扣款任务状态
            manualDeductTaskRepository.updateManualDeductTaskStatus(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), ManualDeductTaskStatus.FAILURE, null, e.getMessage());
            throw e;
        }
        if (!(BizFlowStatus.SUCCESS.equals(bizflowResp.getResult()) || BizFlowStatus.PAUSED.equals(bizflowResp.getResult()))) {
            log.warn("deduct task submit failed, deductNo={}, message={}", bizSerial, bizflowResp.getMessage());
            // 优化抛出异常描述
            String errorInfo = standardErrorMsg(bizflowResp.getMessage());
            String shortMessage = getShortMessage(errorInfo);
            // 更新扣款任务状态
            manualDeductTaskRepository.updateManualDeductTaskStatus(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), ManualDeductTaskStatus.FAILURE,null, shortMessage);
            throw new CjjClientException(9999, errorInfo);
        }
        return manualDeductTaskContext;
    }

    private BizflowResp startBizflow(String bizSerial, ManualDeductTaskContext manualDeductTaskContext) {
        BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.MANUAL_DEDUCT_TASK);
        if (manualDeductTaskContext.getManualDeductTaskRequestBo().getDeductType() == DeductTagEnum.O) {
            if (aresManualDeductV3GraySwitch(manualDeductTaskContext.getUid())) {
                // 如果灰度内走卡轮询流程
                return bizflowGrayService.runBizflowV15(bizFlowConfig.getNewBizKey(), bizSerial, ()->manualDeductTaskContext);
            } else {
                return bizflowGrayService.runBizflowV15(bizFlowConfig.getBizKey(), bizSerial, ()->manualDeductTaskContext);
            }
        }
        return bizflowGrayService.runBizflowV15(bizFlowConfig.getNewBizKey(), bizSerial, ()->manualDeductTaskContext);

    }

    /**
     * 处理批量扣款请求
     * <p>
     * 从数据库读取待处理的扣款任务并并发执行
     *
     * @param manualDeductTaskRequest 扣款任务请求
     */
    public void handleManualDeductTaskRequest(ManualDeductTaskRequest manualDeductTaskRequest) {
        ManualDeductTaskStatus manualDeductTaskStatus = null;
        // 如果是昨天的就直接置为失效
        if (DateUtil.compareDate(manualDeductTaskRequest.getCreatedAt(), DateUtil.getStartOfToday()) < 0) {
            log.info("批量扣款请求处理跨日过期，requestSerial:{}, BatchNo:{}", manualDeductTaskRequest.getRequestSerial(), manualDeductTaskRequest.getBatchNo());
            manualDeductTaskRepository.validTaskRequest(manualDeductTaskRequest.getRequestSerial(), Constants.MANUAL_DEDUCT_TASK_BATCH_REQUEST_EXPIRE_TIME);
            return;
        } else {
            // 设置处理中
            manualDeductTaskStatus = ManualDeductTaskStatus.PROCESSING;
            manualDeductTaskRequest.setRequestStatus(manualDeductTaskStatus.name());
            manualDeductTaskRequest.setStatusDesc(manualDeductTaskStatus.getDesc());
        }
        manualDeductTaskRepository.updateManualDeductTaskRequestStatus(manualDeductTaskRequest.getRequestSerial(), manualDeductTaskStatus, ManualDeductTaskStatus.INIT, null);
        // 查找扣款请求任务下的扣款任务-init
        List<ManualDeductTaskWithBLOBs> manualDeductTaskWithBLOBs = manualDeductTaskRepository.getManualDeductTaskWithBLOBs(manualDeductTaskRequest.getRequestSerial(),null, ManualDeductTaskStatus.INIT);
        manualDeductTaskStatus = ManualDeductTaskStatus.SUCCESS;
        // 每一个分别执行
        if (CollectionUtils.isNotEmpty(manualDeductTaskWithBLOBs)) {
            ManualDeductTaskRequestBo manualDeductTaskRequestBo = manualDeductTaskService.convertToManualDeductTaskRequestBo(manualDeductTaskRequest);
            List<ManualDeductTaskBo> manualDeductTaskBoList = manualDeductTaskWithBLOBs.stream().map(manualDeductTaskService::convertToManualDeductTaskBo).collect(Collectors.toList());
            List<Boolean> manualDeductionTrailResps = new ArrayList<>();
            List<CompletableFuture<Boolean>> futures = new ArrayList<>();
            for (ManualDeductTaskBo manualDeductTaskBo : manualDeductTaskBoList) {
                CompletableFuture<Boolean> future = CompletableFuture.supplyAsync(() -> syncSubmitManualDeductTask(manualDeductTaskRequestBo, manualDeductTaskBo), manualDeductBatchExecutor);
                futures.add(future);
            }
            for (CompletableFuture<Boolean> future : futures) {
                manualDeductionTrailResps.add(future.join());
            }
            long failCount = manualDeductionTrailResps.stream().filter(e -> !e).count();
            long successCount = manualDeductionTrailResps.stream().filter(e -> e).count();
            if (successCount == 0) {
                manualDeductTaskStatus = ManualDeductTaskStatus.FAILURE;
            } else if (failCount == 0) {
                manualDeductTaskStatus = ManualDeductTaskStatus.SUCCESS;
            } else {
                manualDeductTaskStatus = ManualDeductTaskStatus.PART_SUCCESS;
            }
            log.info("requestSerial:{}, failCount:{}, successCount:{}", manualDeductTaskRequestBo.getRequestSerial(), failCount, successCount);
        }
        // 修改请求任务的状态
        manualDeductTaskRepository.updateManualDeductTaskRequestStatus(manualDeductTaskRequest.getRequestSerial(), manualDeductTaskStatus, null, null);
    }

    /**
     * 同步提交扣款任务
     * <p>
     * 执行单个扣款任务并返回执行结果
     *
     * @param manualDeductTaskRequestBo 扣款任务请求对象
     * @param manualDeductTaskBo 扣款任务对象
     * @return true-成功，false-失败
     */
    private Boolean syncSubmitManualDeductTask(ManualDeductTaskRequestBo manualDeductTaskRequestBo, ManualDeductTaskBo manualDeductTaskBo) {
        try {
            executeManualDeductTask(manualDeductTaskRequestBo, manualDeductTaskBo, System.currentTimeMillis());
        } catch (Exception e) {
            log.warn("batch deduct submit failed, requestSerial={}, deductNo={}", manualDeductTaskRequestBo.getRequestSerial(), manualDeductTaskBo.getDeductNo(), e);
            return false;
        }
        return true;
    }

    /**
     * 保存扣款任务
     * <p>
     * 将扣款请求和任务保存到数据库
     *
     * @param manualDeductTaskRequestBo 扣款任务请求对象
     * @param manualDeductTaskBos 扣款任务对象列表
     */
    private void saveManualDeductTask(ManualDeductTaskRequestBo manualDeductTaskRequestBo, List<ManualDeductTaskBo> manualDeductTaskBos) {
        // 初始化任务请求对象
        ManualDeductTaskRequest manualDeductTaskRequest = manualDeductTaskRepository.convertManualDeductTaskRequest(manualDeductTaskRequestBo);
        // 初始化任务对象
        List<ManualDeductTask> manualDeductTaskList = manualDeductTaskBos.stream().map(manualDeductTaskRepository::convertManualDeductTask).collect(Collectors.toList());
        // 保存任务
        manualDeductTaskRepository.saveManualDeductTask(manualDeductTaskRequest, manualDeductTaskList);
    }

    /**
     * 构建扣款任务对象
     * <p>
     * 从Ares提交请求转换为扣款任务对象
     *
     * @param manualDeductionAresSubmitReq Ares扣款提交请求
     * @param manualDeductTaskRequestBo 扣款任务请求对象
     * @return 扣款任务对象
     */
    private ManualDeductTaskBo convertManualDeductTaskBo(ManualDeductionAresSubmitReq manualDeductionAresSubmitReq, ManualDeductTaskRequestBo manualDeductTaskRequestBo) {
        String deductNo = UUID.randomUUID().toString();
        Integer deductAmount = AmountUtil.null2ZeroAdd(manualDeductionAresSubmitReq.getOrderAmount(), manualDeductionAresSubmitReq.getBillAmount());
        ManualDeductTaskBo manualDeductTaskBo = ManualDeductTaskBo.builder()
                .requestSerial(manualDeductTaskRequestBo.getRequestSerial())
                .deductNo(deductNo)
                .uid(manualDeductionAresSubmitReq.getUid())
                .deductOrderAmount(manualDeductionAresSubmitReq.getOrderAmount())
                .deductBillAmount(manualDeductionAresSubmitReq.getBillAmount())
                .deductAmount(deductAmount)
                .manualDeductTaskStatus(ManualDeductTaskStatus.INIT)
                .build();
        log.debug("uid:{}, manualDeductTaskBo:{}", manualDeductionAresSubmitReq.getUid(), JSON.toJSONString(manualDeductTaskBo));
        return manualDeductTaskBo;
    }

    /**
     * 构建扣款任务请求对象
     * <p>
     * 从Ares提交请求转换为扣款任务请求对象
     *
     * @param manualDeductionAresSubmitReq Ares扣款提交请求
     * @return 扣款任务请求对象
     */
    private ManualDeductTaskRequestBo convertManualDeductTaskRequestBo(ManualDeductionAresSubmitReq manualDeductionAresSubmitReq) {
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = ManualDeductTaskRequestBo.builder()
                .requestSerial(UUID.randomUUID().toString()).
                 entrance(ManualDeductEntranceEnum.Ares)
                .requestType(ManualDeductRequestTypeEnum.MANUAL_DEDUCT)
                .operator(manualDeductionAresSubmitReq.getOperator())
                .extraOperator(manualDeductionAresSubmitReq.getExtraOperator())
                .deductType(manualDeductionAresSubmitReq.getDeductTagEnum())
                .manualDeductTaskStatus(ManualDeductTaskStatus.PROCESSING)
                .userRequired(manualDeductionAresSubmitReq.getIsRequired()).build();
        log.debug("manualDeductionAresSubmitReq:{}, manualDeductTaskRequestBo:{}", JSON.toJSONString(manualDeductionAresSubmitReq), JSON.toJSONString(manualDeductTaskRequestBo));
        return manualDeductTaskRequestBo;
    }

    /**
     * Ares订单提交扣款
     * <p>
     * 对订单列表按逾期阶段和放款时间排序后依次扣款
     *
     * @param manualDeductionAresSubmitReq Ares扣款提交请求
     * @return 订单扣款明细列表
     */
    private ManualDeductionAresSubmitResp manualDeductAresSubmitV1(ManualDeductionAresSubmitReq manualDeductionAresSubmitReq) {
        // 扣款时间段检查
        checkManualDeductTime(manualDeductionAresSubmitReq.getOperator());
        //前置校验
        checkAresSubmit(manualDeductionAresSubmitReq);
        //查询客户信息
        CustomerInfoRes customerResp = getCustomerInfo(manualDeductionAresSubmitReq.getUid(), null, null);
        ManualDeductionAresSubmitResp submitResp = new ManualDeductionAresSubmitResp();

        //ares订单提交扣款
        CompletableFuture<List<ManualDeductionAresSubmitResp.OrderSubmitDetail>> orderSubmitFuture = CompletableFuture.supplyAsync(() -> aresOrderSubmit(manualDeductionAresSubmitReq, customerResp), aresDeductExecutor);
        //ares账单提交扣款
        CompletableFuture<List<ManualDeductionAresSubmitResp.BillSubmitDetail>> billSubmitFuture = CompletableFuture.supplyAsync(() -> aresBillSubmit(manualDeductionAresSubmitReq), aresDeductExecutor);
        //等待订单制、账单制都执行完毕
        CompletableFuture<Void> future = CompletableFuture.allOf(orderSubmitFuture, billSubmitFuture);
        future.join();

        List<ManualDeductionAresSubmitResp.OrderSubmitDetail> orderSubmitDetails = orderSubmitFuture.join();
        submitResp.setOrderSubmitDetails(orderSubmitDetails);

        List<ManualDeductionAresSubmitResp.BillSubmitDetail> billSubmitDetails = billSubmitFuture.join();
        submitResp.setBillSubmitDetails(billSubmitDetails);

        Optional<ManualDeductionAresSubmitResp.OrderSubmitDetail> orderOptional = CollectionUtils.isNotEmpty(orderSubmitDetails) ?
                orderSubmitDetails.stream().filter(it -> Boolean.FALSE.equals(it.isResult())).findFirst() : Optional.empty();

        Optional<ManualDeductionAresSubmitResp.BillSubmitDetail> billOptional = CollectionUtils.isNotEmpty(billSubmitDetails) ?
                billSubmitDetails.stream().filter(it -> Boolean.FALSE.equals(it.isResult())).findFirst() : Optional.empty();
        submitResp.setResult(Boolean.TRUE);

        if (orderOptional.isPresent() || billOptional.isPresent()){
            submitResp.setResult(Boolean.FALSE);
        }

        return submitResp;
    }

    private void checkAresSubmit(ManualDeductionAresSubmitReq submitReq){
        Checker.checkAndThrowException(submitReq.getBillAmount() == null && submitReq.getOrderAmount() == null, "订单扣款金额、账单扣款金额至少填一项");
        if (submitReq.getBillAmount() == null){
            submitReq.setBillAmount(0);
        }
        if (submitReq.getOrderAmount() == null){
            submitReq.setOrderAmount(0);
        }
        try {
            Org org = innerssoVoFeignClientProxy.getUserOrgByUserName(submitReq.getOperator());
            Checker.checkArgument(org != null , "操作人有误");
        }catch (Exception ex){
            throw new CjjClientException(12001, "操作人有误");
        }
    }


    /**
     * ares订单提交扣款
     * @param aresSubmitReq
     * @param customerResp
     */
    private List<ManualDeductionAresSubmitResp.OrderSubmitDetail> aresOrderSubmit(ManualDeductionAresSubmitReq aresSubmitReq, CustomerInfoRes customerResp){

        //查询订单信息
        ManualDeductInfoQueryResp aresInfoQueryResp = manualdeductAresQuery(customerResp, aresSubmitReq.getDeductTagEnum(), null);
        if (Objects.isNull(aresInfoQueryResp) || CollectionUtils.isEmpty(aresInfoQueryResp.getOrderInfoList())){
            return Collections.emptyList();
        }
        List<ManualDeductionAresSubmitResp.OrderSubmitDetail> orderSubmitDetails = new ArrayList<>();
        List<ManualDeductInfoQueryResp.OrderInfo> orderInfoList = aresInfoQueryResp.getOrderInfoList();

        //订单重排序，按逾期阶段降序、放款时间升序
        orderInfoList.sort(Comparator.comparing(ManualDeductInfoQueryResp.OrderInfo::getOrderOverDueSatge).reversed().thenComparing(ManualDeductInfoQueryResp.OrderInfo::getLoanDate));
        int orderAmount = aresSubmitReq.getOrderAmount();
        String deductNo = UUID.randomUUID().toString();
        for (ManualDeductInfoQueryResp.OrderInfo orderInfo : orderInfoList) {
            ManualDeductionAresSubmitResp.OrderSubmitDetail detail;
            try {
                //订单制试算
                ManualDeductionTrailResp trailResp = manualDeductTrail(buildManualDeductionTrailReq(aresSubmitReq.getOperator(), aresSubmitReq.getUid(), orderInfo, aresSubmitReq.getDeductTagEnum()));

                if (orderAmount <= 0){
                    break;
                }

                 //组装人工扣款提交参数
                ManualDeductionSubmitInput input = convertDeductSubmitReq(aresSubmitReq, orderAmount, trailResp.getCanPartDeduct(), trailResp.getOrderInfoList(), deductNo);
                orderAmount -= input.getManualDeductionSubmitReq().getDeductAmount();
                //人工扣款提交
                manualDeductSubmit(input);
                detail = buildOrderSubmitDetail(Boolean.TRUE, null, orderInfo.getOrderNo());
                orderSubmitDetails.add(detail);

                log.debug("ares order deduct success, orderNo={}", orderInfo.getOrderNo());
          }catch (Exception ex){
              detail = buildOrderSubmitDetail(Boolean.FALSE, ex.getMessage(), orderInfo.getOrderNo());
              orderSubmitDetails.add(detail);
              log.warn("ares order deduct failed, orderNo={}", orderInfo.getOrderNo(), ex);
          }
        }
        return orderSubmitDetails;
    }

    /**
     * Ares账单提交扣款
     * <p>
     * 按账期顺序依次扣款，前一期未成功不进行下一期扣款
     *
     * @param aresSubmitReq Ares扣款提交请求
     * @return 账单扣款明细列表
     */
    private List<ManualDeductionAresSubmitResp.BillSubmitDetail> aresBillSubmit(ManualDeductionAresSubmitReq aresSubmitReq){
        List<ManualDeductionAresSubmitResp.BillSubmitDetail> billSubmitDetails = new ArrayList<>();

        //查询账单信息
        EnjoyQueryAllResp enjoyQueryAllResp = enjoyService.enjoyQueryBillInfo(aresSubmitReq.getUid(), aresSubmitReq.getDeductTagEnum());
        if (Objects.isNull(enjoyQueryAllResp) || CollectionUtils.isEmpty(enjoyQueryAllResp.getList())){
            return Collections.emptyList();
        }
        //校验是否存在扣款中账单
        List<ManualDeductDataRecord> records = manualDeductDataRecordManage.queryManualDeductDataRecords(aresSubmitReq.getUid(), null, null, null, null);
        records = records.stream().filter(it->ManualDeductResultEnum.HANDLING.name().equals(it.getHandleStatus()) || Constants.INIT.equals(it.getHandleStatus())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(records)){
            billSubmitDetails.add(buildBillSubmitDetail(Boolean.FALSE, "存在扣款中账单，请稍后重试", null));
            return billSubmitDetails;
        }

        //账单分配金额
        int billAmount = aresSubmitReq.getBillAmount();
        String deductNo = UUID.randomUUID().toString();

        //按账期进行扣款，前一期未扣款成功前，不进行下一期的扣款
        for (EnjoyQueryResp enjoyQueryResp : enjoyQueryAllResp.getList()) {
            String stmtNo = enjoyQueryResp.getStmtNo();
            try {

                //组装账单试算Req
                EnjoyTrailReq trailReq = enjoyService.buildEnjoyTrailReq(enjoyQueryAllResp.getUid(), Collections.singletonList(stmtNo));
                //账单制试算
                EnjoyTrailResp trailResp = enjoyService.enjoyTrail(trailReq);

                if (billAmount <= 0){
                    break;
                }

                ManualDeductDataRecord record = buildManualDeductDataRecord(aresSubmitReq, trailResp, billAmount, deductNo);
                manualDeductDataRecordManage.saveManualDeductDataRecord(record);
                billAmount = billAmount - trailResp.getDeductAmount();
                log.info("Ares还享花扣款提交成功 billNo:{}", stmtNo);

            }catch (Exception ex){
                log.info("Ares还享花扣款提交失败 stmtNo:{} errorMsg:{}", stmtNo, ex.getMessage());
                billSubmitDetails.add(buildBillSubmitDetail(Boolean.FALSE, ex.getMessage(), stmtNo));
                break;
            }
        }
        return billSubmitDetails;
    }

    public ManualDeductionAresSubmitResp.OrderSubmitDetail buildOrderSubmitDetail(Boolean result, String msg, String orderNo){
        ManualDeductionAresSubmitResp.OrderSubmitDetail detail = new ManualDeductionAresSubmitResp.OrderSubmitDetail();
        detail.setResult(result);
        detail.setOrderNo(orderNo);
        String message;
        try {
            JSONObject jsonObject = JSON.parseObject(msg);
            message = (String) jsonObject.get("message");
        }catch (Exception ex){
            message = msg;
        }
        detail.setMsg(message);
        return detail;
    }

    public ManualDeductionAresSubmitResp.BillSubmitDetail buildBillSubmitDetail(Boolean result, String msg, String stmtNo){
        ManualDeductionAresSubmitResp.BillSubmitDetail detail = new ManualDeductionAresSubmitResp.BillSubmitDetail();
        detail.setResult(result);
        detail.setStmtNo(stmtNo);
        String message;
        try {
            JSONObject jsonObject = JSON.parseObject(msg);
            message = (String) jsonObject.get("message");
        }catch (Exception ex){
            message = msg;
        }
        detail.setMsg(message);
        return detail;
    }

    public EnjoySubmitReq convertDeductEnjoySubmitReq(ManualDeductDataRecord record){
        EnjoySubmitReq enjoySubmitReq = new EnjoySubmitReq();
        enjoySubmitReq.setUid(record.getUid());
        enjoySubmitReq.setDeductAmount(record.getDeductAmount());
        enjoySubmitReq.setDeductCardId(record.getDeductCardId());
        enjoySubmitReq.setStmtNoList(convertStmtNos(record.getStmtInfo()));
        enjoySubmitReq.setIsRequired(convertIsCustomerRequired(record.getSceneCode()));
        enjoySubmitReq.setOperator(record.getCreatedBy());
        enjoySubmitReq.setEntrance(ManualDeductEntranceEnum.Ares.name());
        enjoySubmitReq.setExtraOperator(record.getExtraOperator());
        enjoySubmitReq.setDeductNo(record.getDeductNo());
        return enjoySubmitReq;
    }

    private List<String> convertStmtNos(String stmtInfo){
        List<Map<String, String>>  list = (List<Map<String, String>>) JSON.parse(stmtInfo);
        Map<String, String> map = list.get(0);
        String stmtNo = map.get("stmtNo");
        return Collections.singletonList(stmtNo);
    }

    private ManualDeductDataRecord buildManualDeductDataRecord(ManualDeductionAresSubmitReq aresSubmitReq, EnjoyTrailResp trailResp, int billAmount, String deductNo){
        Optional<EnjoyTrailResp.Card> optional = trailResp.getCardVoList().stream().filter(it -> Boolean.TRUE.equals(it.getDefaultDebitCard())).findFirst();
        if (!optional.isPresent()){
            log.warn("convertDeductEnjoySubmitReq stmtNo:{} 未获取到默认卡", JSON.toJSONString(trailResp.getStmtNo()));
            throw new CjjServerException(9999, "未获取到默认卡");
        }
        if (billAmount > trailResp.getDeductAmount()){
            billAmount = trailResp.getDeductAmount();
        }
        ManualDeductDataRecord record = new ManualDeductDataRecord();
        record.setDeductNo(deductNo);
        record.setDeductExecNo(Constants.EMPTY);
        record.setUid(aresSubmitReq.getUid());
        record.setCusDeductAmount(billAmount);
        record.setDeductAmount(billAmount);
        record.setDeductSucessAmt(0);
        record.setSceneCode(ManualDeductCommonService.convertSceneCode(aresSubmitReq.getIsRequired()));
        record.setDeductCardId(optional.get().getCardId());
        record.setHandleStatus(Constants.INIT);
        record.setBatchNo(deductNo);
        record.setOrderInfo(Constants.EMPTY);
        record.setCreatedBy(aresSubmitReq.getOperator());
        record.setUpdatedBy(aresSubmitReq.getOperator());
        record.setTradeType(TradeTypeEnum.STMT.name());
        record.setStmtInfo(convertStmtInfo(trailResp.getStmtNo().get(0)));
        record.setCreatedId(innerssoVoFeignClientProxy.getUserIdByUsername(aresSubmitReq.getOperator()));
        Org org = innerssoVoFeignClientProxy.getUserOrgByUserName(aresSubmitReq.getOperator());
        record.setCreatedGroup(Objects.nonNull(org) ? org.getPathLabel() : null);
        record.setEntrance(ManualDeductEntranceEnum.Ares.name());
        record.setExtraOperator(aresSubmitReq.getExtraOperator());

        return record;
    }

    private String convertStmtInfo(String stmtNo){
        List<Map<String, String>> stmtInfo = new ArrayList<>();
        Map<String, String> stmtInfoMap = new HashMap<>();
        stmtInfoMap.put("stmtNo", stmtNo);
        stmtInfo.add(stmtInfoMap);
        return JSON.toJSONString(stmtInfo);
    }


    /**
     * 组装订单制提交扣款Req
     * @param aresSubmitReq
     * @param orderAmount
     * @param canPartDeduct
     * @param orderInfoList
     * @return
     */
    private ManualDeductionSubmitInput convertDeductSubmitReq(ManualDeductionAresSubmitReq aresSubmitReq, int orderAmount, String canPartDeduct,
                                                                             List<ManualDeductionTrailResp.OrderInfo> orderInfoList, String deductNo){

        ManualDeductionTrailResp.OrderInfo orderInfo = orderInfoList.get(0);

        List<TrailOrderInfo> trailOrderInfoList = new ArrayList<>();
        //订单扣款金额
        int deductAmount = 0;

        //分期升序
        orderInfo.getPlanInfoList().sort(Comparator.comparing(ManualDeductionTrailResp.PlanInfo::getStagePlanNo));

        for (ManualDeductionTrailResp.PlanInfo planInfo : orderInfo.getPlanInfoList()) {

            if (orderAmount <= 0){
                break;
            }

            //当分配金额小于分期剩余未还时，需读取资金配置中心是否支持逾期后部分还款配置，若支持则可分配，若不支持则顺延至下一笔订单
            if (planInfo.getTotalLeftAmount() > orderAmount && Constants.N.equals(canPartDeduct)){
                break;
            }else if (planInfo.getTotalLeftAmount() > orderAmount && Constants.Y.equals(canPartDeduct)){
                deductAmount += orderAmount;
                orderAmount = 0;
            }else {
                deductAmount += planInfo.getTotalLeftAmount();
                orderAmount -= planInfo.getTotalLeftAmount();
            }

            TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
            trailOrderInfo.setOrderNo(orderInfo.getOrderNo());
            trailOrderInfo.setStagePlanNo(planInfo.getStagePlanNo());
            trailOrderInfoList.add(trailOrderInfo);
        }

        ManualDeductionSubmitReq req = new ManualDeductionSubmitReq();
        req.setUid(aresSubmitReq.getUid());
        req.setIsRequired(aresSubmitReq.getIsRequired());
        req.setOperator(aresSubmitReq.getOperator());
        req.setExtraOperator(aresSubmitReq.getExtraOperator());
        req.setDeductCardId(orderInfo.getDefaultDebitCardId());
        req.setDeductTag(DeductTagEnum.O.name());
        req.setCardNumberBeEmpty(Constants.N);
        req.setDeductAmount(deductAmount);
        req.setTrailOrderInfoList(trailOrderInfoList);

        ManualDeductionSubmitInput input = new ManualDeductionSubmitInput();
        input.setBatch(false);
        input.setBatchNo("");
        input.setEntrance(ManualDeductEntranceEnum.Ares.name());
        input.setDeductNo(deductNo);
        input.setManualDeductionSubmitReq(req);
        return input;
    }

    /**
     * Ares还享花试算
     *
     * @param uid
     * @param deductTagEnum
     * @return
     */
    private EnjoyTrailResp aresBillTrial(String uid, DeductTagEnum deductTagEnum) {
        try {
            EnjoyQueryAllResp enjoyQueryAllResp = enjoyService.enjoyQueryBillInfo(uid, deductTagEnum);
            EnjoyTrailResp enjoyTrailResp = null;
            if (Objects.nonNull(enjoyQueryAllResp) && CollectionUtils.isNotEmpty(enjoyQueryAllResp.getList())){
                List<String> stmtNos = enjoyQueryAllResp.getList().stream().map(EnjoyQueryResp::getStmtNo).collect(Collectors.toList());
                EnjoyTrailReq trailReq = enjoyService.buildEnjoyTrailReq(enjoyQueryAllResp.getUid(), stmtNos);
                enjoyTrailResp = enjoyService.enjoyTrail(trailReq);

                log.debug("Ares enjoyTrailResp:{}", JSON.toJSONString(enjoyTrailResp));
            }
            return enjoyTrailResp;
        } catch (Exception e) {
            log.warn("Ares enjoyTrailResp error", e);
            return getEnjoyTrailResp(e);
        }
    }

    private EnjoyTrailResp getEnjoyTrailResp(Exception e) {
        EnjoyTrailResp enjoyTrailResp = new EnjoyTrailResp();
        List<BillTrailDetail> billDetails = new ArrayList<>();
        BillTrailDetail billTrailDetail = new BillTrailDetail();
        billTrailDetail.setResult(false);
        billTrailDetail.setMsg(e.getMessage());
        billDetails.add(billTrailDetail);
        enjoyTrailResp.setBillDetails(billDetails);
        enjoyTrailResp.setDeductAmount(0);
        return enjoyTrailResp;
    }

    /**
     * ares订单制试算
     *
     * @param operator
     * @param orderInfoList
     * @param uid
     * @param deductTagEnum
     * @return
     */
    private List<ManualDeductionTrailResp> aresOrderTrial(String operator, List<ManualDeductInfoQueryResp.OrderInfo> orderInfoList, String uid, DeductTagEnum deductTagEnum) {
        if (CollectionUtils.isEmpty(orderInfoList) || StringUtils.isBlank(uid)){
            return Collections.emptyList();
        }
        List<ManualDeductionTrailResp> manualDeductionTrailResps = new ArrayList<>();
        List<CompletableFuture<ManualDeductionTrailResp>> futures = new ArrayList<>();

        try {
            for (ManualDeductInfoQueryResp.OrderInfo orderInfo : orderInfoList) {
                CompletableFuture<ManualDeductionTrailResp> future = CompletableFuture.supplyAsync(() -> manualDeductTrail(buildManualDeductionTrailReq(operator, uid, orderInfo, deductTagEnum)), aresDeductExecutor)
                        .exceptionally(ex -> getManualDeductionTrailResp(ex, orderInfo));
                futures.add(future);
            }
            for (CompletableFuture<ManualDeductionTrailResp> future : futures) {
                manualDeductionTrailResps.add(future.join());
            }
        } catch (Exception ex) {
            log.warn("aresOrderTrial error", ex);
            throw new CjjClientException(12001,"订单试算异常");
        }

        return manualDeductionTrailResps;
    }

    private ManualDeductionTrailResp getManualDeductionTrailResp(Throwable ex, ManualDeductInfoQueryResp.OrderInfo orderInfo) {
        ManualDeductionTrailResp manualDeductionTrailResp = new ManualDeductionTrailResp();
        manualDeductionTrailResp.setResult(false);
        manualDeductionTrailResp.setMsg(ex.getMessage());
        ManualDeductionTrailResp.OrderInfo order = ManualDeductionTrailResp.OrderInfo.builder().orderNo(orderInfo.getOrderNo()).build();
        manualDeductionTrailResp.setOrderInfoList(Collections.singletonList(order));
        return manualDeductionTrailResp;
    }


    /**
     * 计算订单制扣款范围
     * @param manualDeductionTrailResps
     * @param resp
     */
    private void calculateAresDeductOrderAmount(List<ManualDeductionTrailResp> manualDeductionTrailResps, ManualDeductionAresTrailResp resp){
        List<ManualDeductionTrailResp> successTrailResps = manualDeductionTrailResps.stream().filter(ManualDeductionTrailResp::isResult).collect(Collectors.toList());
        //汇总全量账单制订单逾期计划的剩余未还
        int maxOrderAmount = 0;
        //支持逾期后部分还款，则最小值取0，若不支持，则取min（订单1剩余未还，订单2剩余未还，...)，最后进行汇总。
        int minOrderAmount = 0;

        for (ManualDeductionTrailResp trailResp : successTrailResps) {
            maxOrderAmount = AmountUtil.null2ZeroAdd(maxOrderAmount, trailResp.getLeftTotalAmount());
            //不支持部分还款
            if(cn.sunline.common.enums.Indicator.N.name().equals(trailResp.getCanPartDeduct())){
                Checker.checkArgument(trailResp.getOrderInfoList().size() == 1 , "试算异常");
                Optional<Integer> optional = trailResp.getOrderInfoList().get(0).getPlanInfoList().stream().map(ManualDeductionTrailResp.PlanInfo::getTotalLeftAmount).sorted().findFirst();
                minOrderAmount += optional.orElse(0);
            }
        }
        List<OrderTrailDetail> orderTrailDetails = manualDeductionTrailResps.stream().map(this::getOrderTrailDetail).collect(Collectors.toList());
        resp.setMinOrderAmount(minOrderAmount);
        resp.setMaxOrderAmount(maxOrderAmount);
        resp.setOrderDetails(orderTrailDetails);
    }

    private OrderTrailDetail getOrderTrailDetail(ManualDeductionTrailResp manualDeductionTrailResp) {
        OrderTrailDetail orderTrailDetail = new OrderTrailDetail();
        orderTrailDetail.setResult(manualDeductionTrailResp.isResult());
        orderTrailDetail.setMsg(manualDeductionTrailResp.getMsg());
        orderTrailDetail.setOrderNo(manualDeductionTrailResp.getOrderInfoList().get(0).getOrderNo());
        if (manualDeductionTrailResp.isResult() && CollectionUtils.isNotEmpty(manualDeductionTrailResp.getOrderInfoList())) {
            List<PlanInfo> planInfos = manualDeductionTrailResp.getOrderInfoList().get(0).getPlanInfoList().stream().map(this::getPlanInfo).collect(Collectors.toList());
            orderTrailDetail.setPlanInfos(planInfos);
        }
        return orderTrailDetail;
    }

    private PlanInfo getPlanInfo(ManualDeductionTrailResp.PlanInfo planInfo) {
        PlanInfo newPlanInfo = new PlanInfo();
        newPlanInfo.setStageNo(planInfo.getStageNo());
        newPlanInfo.setStagePlanNo(planInfo.getStagePlanNo());
        newPlanInfo.setPmtDueDate(planInfo.getPmtDueDate());
        newPlanInfo.setPlanOverDueStage(planInfo.getPlanOverDueStage());
        return newPlanInfo;


    }

    /**
     * 转换Ares试算响应金额
     *
     * 规则说明：
     * - 非逾期场景（非O标签）：最小值等于最大值，不可修改
     * - 逾期场景（O标签）：
     *   1. 当最大值小于配置金额且不为0时，范围为：最大值-最大值（不可修改）
     *   2. 当最小值小于配置金额且最大值大于配置金额时，范围为：配置金额-最大值
     *
     * @param resp          还款试算响应
     * @param deductTagEnum 扣款标识，O表示逾期
     * @param operator      操作人账号，用于获取部门配置的最小金额
     */
    private void convertAresRespAmount(ManualDeductionAresTrailResp resp, DeductTagEnum deductTagEnum, String operator) {
        if (deductTagEnum == DeductTagEnum.O) {
            final Integer manualDeductAmount = this.getManualDeductAmount(operator);
            if (resp.getMaxOrderAmount() < manualDeductAmount && resp.getMaxOrderAmount() != 0) {
                resp.setMinOrderAmount(resp.getMaxOrderAmount());
            } else if (resp.getMinOrderAmount() < manualDeductAmount && resp.getMaxOrderAmount() > manualDeductAmount) {
                resp.setMinOrderAmount(manualDeductAmount);
            }

            if (resp.getMaxBillAmount() < manualDeductAmount && resp.getMaxBillAmount() != 0) {
                resp.setMinBillAmount(resp.getMaxBillAmount());
            } else if (resp.getMinBillAmount() < manualDeductAmount && resp.getMaxBillAmount() > manualDeductAmount) {
                resp.setMinBillAmount(manualDeductAmount);
            }
        } else {
            resp.setMinOrderAmount(resp.getMaxOrderAmount());
            resp.setMinBillAmount(resp.getMaxBillAmount());
        }
    }

    /**
     * 组装订单制人工扣款试算Req
     * @param operator
     * @param uid
     * @param orderInfo
     * @return
     */
    public ManualDeductionTrailReq buildManualDeductionTrailReq(String operator, String uid, ManualDeductInfoQueryResp.OrderInfo orderInfo, DeductTagEnum deductTagEnum){
        ManualDeductionTrailReq req = new ManualDeductionTrailReq();
        req.setOperator(operator);
        req.setUid(uid);
        req.setDeductTag(deductTagEnum.name());
        req.setTrailDate(DateUtil.converToDate(new Date()));

        List<TrailOrderInfo> trailOrderInfoList = new ArrayList<>();
        for (ManualDeductInfoQueryResp.PlanInfo planInfo : orderInfo.getPlanInfoList()) {
            TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
            trailOrderInfo.setOrderNo(orderInfo.getOrderNo());
            trailOrderInfo.setStagePlanNo(planInfo.getStagePlanNo());
            trailOrderInfoList.add(trailOrderInfo);
        }
        req.setTrailOrderInfoList(trailOrderInfoList);
        log.debug("Ares扣款试算Req:{}",JSON.toJSONString(req));
        return req;
    }

    /**
     * 组装订单制人工扣款试算请求（卡轮询版本）
     *
     * @param operator 操作人
     * @param uid 用户ID
     * @param orderInfo 订单信息
     * @param deductTagEnum 扣款标签
     * @return 试算请求对象
     */
    public ManualDeductionTrailReq buildCardLoopManualDeductionTrailReq(String operator, String uid, ManualDeductInfoQueryResp.OrderInfo orderInfo, DeductTagEnum deductTagEnum){
        ManualDeductionTrailReq manualDeductionTrailReq = buildManualDeductionTrailReq(operator, uid, orderInfo, deductTagEnum);
        boolean skipCheckRepayfront = checkCommonService.skipCheckRepayfront(new SplitFactBo(), RepayWay.MANUAL_DEDUCT, Lists.newArrayList(orderInfo.getChannelCode()));
        manualDeductionTrailReq.setSkipCheckRepayfront(skipCheckRepayfront);
        return manualDeductionTrailReq;
    }


    public ManualDeductInfoQueryResp manualdeductAresQuery(CustomerInfoRes customerResp, DeductTagEnum deductTagEnum, List<String> deductOrders){
        if (deductOrders != null && CollectionUtils.isEmpty(deductOrders)) {
            return null;
        }
        List<String> statusList = Arrays.asList(StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name(), StageOrderStatus.THIRD_PAYING.name());

        List<ManualDeductInfoQueryResp.OrderInfo> handleOrderInfoList = new ArrayList<>();

        // 查询订单
        List<OrdersInfo> ordersInfoList = null;
        try{
            ordersInfoList = loanProxy.getOrdersInfo(deductOrders, customerResp.getUid(), statusList).getOrdersInfoList();
        }catch (CjjClientException ex){
            log.warn("query orders failed", ex);
        }
        if (CollectionUtils.isEmpty(ordersInfoList)){
            return null;
        }

        // 按条件过滤
        List<OrdersInfo> targetFilterOrdersInfos = filterCondition(ordersInfoList, deductTagEnum);
        if (CollectionUtils.isEmpty(targetFilterOrdersInfos)) {
            log.debug("filtered orders is empty");
            return null;
        }

        // 查询信息
        for (OrdersInfo ordersInfo : targetFilterOrdersInfos) {
            // 处理订单集合
            ManualDeductInfoQueryResp.OrderInfo orderInfo = handleOrderInfoList(ordersInfo, deductTagEnum == DeductTagEnum.O);
            if (Indicator.Y.name().equals(orderInfo.getThirdPayingOrder())){
                continue;
            }
            handleOrderInfoList.add(orderInfo);
        }
        // 转换返回结果
        return conversionManualDeductInfoQueryResp(handleOrderInfoList, customerResp, ManualDeductInfoQueryReq.builder().deductTag(deductTagEnum.name()).build());
    }

    /**
     * 人工扣款提交
     * <p>
     * 执行人工扣款业务流程，包括参数校验、业务流程执行和结果处理
     *
     * @param manualDeductionSubmitInput 扣款提交输入参数
     * @return 扣款提交响应结果
     */
    public ManualDeductionSubmitResp manualDeductSubmit(ManualDeductionSubmitInput manualDeductionSubmitInput) {
        ManualDeductionSubmitReq manualDeductionSubmitReq = manualDeductionSubmitInput.getManualDeductionSubmitReq();
        // 扣款时间段检查
        checkManualDeductTime(manualDeductionSubmitReq.getOperator());
        //前置校验
        checkOrderSubmit(manualDeductionSubmitInput.getManualDeductionSubmitReq());

        String cardNumberBeEmpty = manualDeductionSubmitInput.getManualDeductionSubmitReq().getCardNumberBeEmpty();
        List<String> orderNoList = manualDeductionSubmitInput.getManualDeductionSubmitReq().getTrailOrderInfoList().stream().map(TrailOrderInfo::getOrderNo).distinct().collect(Collectors.toList());
        String bizSerial = UUID.randomUUID().toString();
        String deductNo = StringUtils.isNotBlank(manualDeductionSubmitInput.getDeductNo()) ? manualDeductionSubmitInput.getDeductNo() : bizSerial;
        log.debug("manual deduct submit, bizSerial={}", bizSerial);
        String uid = manualDeductionSubmitInput.getManualDeductionSubmitReq().getUid();
        ManualDeductContext manualDeductContext = ManualDeductContext.builder()
                .submitReq(manualDeductionSubmitReq)
                .orderNoList(orderNoList)
                .batchNo(manualDeductionSubmitInput.getBatchNo())
                .batchId(manualDeductionSubmitInput.getBatchId())
                .uid(uid)
                .cardNumberBeEmpty(Constants.Y.equals(cardNumberBeEmpty))
                .deductNo(deductNo)
                .bizserial(manualDeductionSubmitInput.getBizserial())
                .splitFactBo(manualDeductionSubmitInput.getSplitFactBo())
                .build();
        if (StringUtils.isNotBlank(manualDeductionSubmitInput.getEntrance())){
            manualDeductContext.setEntrance(manualDeductionSubmitInput.getEntrance());
        }

        //灰度放开多订单扣款
        ManualDeductConfigBo manualDeductConfigBo = configs.getManualDeductConfigBo();
        if (orderNoList.size() > 1 && !judgeGrayConfig(manualDeductConfigBo.getGrayUids(), manualDeductContext.getUid())) {
            throw new CjjClientException(9999, "暂不支持多订单提交扣款");
        }

        if (orderNoList.size() > 1 && judgeGrayConfig(manualDeductConfigBo.getGrayUids(), manualDeductContext.getUid())) {
            manualDeductContext.setGrayMutipleOrderDeduct(true);
        }

        BizflowResp bizflowResp = bizflowGrayService.runBizflowV15(BizFlowKeyEnum.MANUAL_DEDUCT_SUBMIT_FLOW.getV15(), bizSerial, ()->manualDeductContext);


        if (BizFlowStatus.SUCCESS.equals(bizflowResp.getResult()) || BizFlowStatus.PAUSED.equals(bizflowResp.getResult())) {
            return ManualDeductionSubmitResp.builder().code(BatchDeductSubmitRespCodeEnum.S.getCode()).msg(BatchDeductSubmitRespCodeEnum.S.getDesc()).success(true).build();
        } else {
            log.warn("manual deduct submit failed: {}", bizflowResp.getMessage());
            // 优化抛出异常描述
            String errorInfo = standardErrorMsg(bizflowResp.getMessage());
            String shortMessage = getShortMessage(bizflowResp.getMessage());
            // 落记录
            saveFailManualDeductDataRecord(manualDeductContext, shortMessage);
            throw new CjjClientException(9999, errorInfo);
        }
    }

    /**
     * 保存失败的扣款信息
     *
     * @param manualDeductContext 扣款上下文
     * @param message 错误信息
     */
    private void saveAOFailManualDeductSubmitInfo(ManualDeductContext manualDeductContext, String message) {
        log.debug("save fail deduct info, uid={}, deductNo={}, deductExecNo={}",
                manualDeductContext.getUid(),
                manualDeductContext.getDeductNo(),
                manualDeductContext.getDeductExecNo());
        // 获取灰度配置
        CommonGraySwitchConfigBo failDataGraySwitchConfig = configs.getWriteFailDataGraySwitchConfigBo();
        CommonGraySwitchConfigBo failDescribeGraySwitchConfig = configs.getWriteFailDescribeGraySwitchConfigBo();
        log.debug("gray config, failData={}, failDescribe={}",
                failDataGraySwitchConfig != null,
                failDescribeGraySwitchConfig != null);
        // 灰度落失败数据
        if (CommonGrayUtil.inGray(failDataGraySwitchConfig, null)) {
            log.debug("save fail data in gray, uid={}, deductNo={}",
                    manualDeductContext.getUid(),
                    manualDeductContext.getDeductNo());
            String errorMsg = ManualDeductResultEnum.PREPARE_FAILURE.getDesc();
            String caption = RepayStatus.FAILURE.getCaption();
            if (CommonGrayUtil.inGray(failDescribeGraySwitchConfig, null)) {
                errorMsg = StringUtils.left(message, 120);
                caption =  StringUtils.left(message, 120);
            }
            //manual_deduct_data_record
            ManualDeductDataRecord manualDeductDataRecord = buildManualDeductDataRecord(manualDeductContext, ManualDeductResultEnum.PREPARE_FAILURE, errorMsg);
            // // manual_deduction_flow
            // List<ManualDeductionFlow> manualDeductionFlows = buildManualDeductionFlow(manualDeductContext, RepayStatus.FAILURE.name(), caption);
            log.debug("save fail data, uid={}, deductNo={}, recordId={}",
                    manualDeductContext.getUid(),
                    manualDeductContext.getDeductNo(),
                    manualDeductDataRecord != null ? manualDeductDataRecord.getId() : null);
            //保存提交信息
            manualDeductCommonService.saveManualDeductSubmitInfo(manualDeductDataRecord, Collections.emptyList());

        }
    }

    private void checkOrderSubmit(ManualDeductionSubmitReq submitReq){
        String cardId = submitReq.getDeductCardId();
        List<CardBriefsResp.CardBrief> cardBriefList = cardCommonService.getUserCardByUid(submitReq.getUid());
        Checker.checkArgument(CollectionUtils.isNotEmpty(cardBriefList), "未查询到用户卡");
        Optional<CardBriefsResp.CardBrief> optional = cardBriefList.stream().filter(it -> cardId.equals(it.getCardId())).findFirst();
        Checker.checkArgument(optional.isPresent(), "未匹配到用户卡");
    }

    /**
     * 人工扣款历史查询
     * <p>
     * 查询用户的历史扣款记录
     *
     * @param manualDeductionHisQueryReq 历史查询请求参数
     * @return 历史查询响应结果
     */
    public ManualDeductionHisQueryResp manualDeductHistory(ManualDeductionHisQueryReq manualDeductionHisQueryReq) {
        log.debug("manual deduct history query, customerNo={}, orderNo={}",
                manualDeductionHisQueryReq.getCustomerNo(),
                manualDeductionHisQueryReq.getOrderNo());
        String customerNo = manualDeductionHisQueryReq.getCustomerNo();
        String orderNo = manualDeductionHisQueryReq.getOrderNo();
        String uid = manualDeductionHisQueryReq.getUid();
        String mobileNo = manualDeductionHisQueryReq.getMobileNo();
        String cardNo = manualDeductionHisQueryReq.getDeductCardNo();
        String userName = manualDeductionHisQueryReq.getUserName();

        // 参数校验
        checkManualDeductInfoQueryReq(customerNo, orderNo, uid);

        // 获取客户信息
        CustomerInfoRes customerResp = getCustomerInfo(uid, mobileNo, customerNo);
        boolean customerRespIsNull = (customerResp == null);
        // 姓名条件过滤
        if (!customerRespIsNull && StringUtils.isNotBlank(userName)) {
            if (!userName.equals(customerResp.getName())) {
                log.debug("name filter result is empty");
                return null;
            }
        }
        uid = !customerRespIsNull ? customerResp.getUid() : uid;

        // 转换 卡号 => 卡id
        String cardId = null;
        if (StringUtils.isNotBlank(cardNo)) {
            cardId = cardCommonService.convertCardId(cardNo);
            if (cardId == null) {
                log.debug("card not found by cardNo");
                return null;
            }
        }

        // 查询订单表信息
        ManualDeductionFlowExample example = new ManualDeductionFlowExample();
        // 组装ManualDeductionFlowExample的查询条件
        manualDeductionFlowExampleSql(example, manualDeductionHisQueryReq, uid, cardId);
        List<ManualDeductionFlow> manualDeductionFlows = manualDeductionFlowMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(manualDeductionFlows)) {
            log.debug("deduction flows is empty");
            return null;
        }
        manualDeductionFlows = manualDeductionFlows.stream().filter(it -> StringUtils.isNotBlank(it.getDeductNo())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(manualDeductionFlows)) {
            log.debug("deduction flows is empty after filter");
            return null;
        }

        // 查询汇总表
        ManualDeductDataRecordExample example2 = new ManualDeductDataRecordExample();
        // 组装ManualDeductDataRecordExample的查询条件
        ManualDeductDataRecordExample manualDeductDataRecordExample = manualDeductDataRecordExampleSql(example2, manualDeductionHisQueryReq, uid, cardId, manualDeductionFlows);
        if (Objects.isNull(manualDeductDataRecordExample)) {
            log.debug("data record example is null");
            return null;
        }
        PageHelper.startPage(manualDeductionHisQueryReq.getCurrentPage(), manualDeductionHisQueryReq.getPageSize());
        List<ManualDeductDataRecord> manualDeductDataRecords = manualDeductDataRecordMapper.selectByExample(example2);
        if (CollectionUtils.isEmpty(manualDeductDataRecords)) {
            log.debug("data records is empty");
            return null;
        }
        //聚合转换
        List<ManualDeductSubmitBo> manualDeductSubmitBos = convertManualDeductSubmitBo(manualDeductDataRecords);
        PageInfo<ManualDeductSubmitBo> pageInfo = PageInfo.of(manualDeductSubmitBos);

        // 转换返回结果
        ManualDeductionHisQueryResp manualDeductionHisQueryResp = conversionManualDeductionHisQueryResp(manualDeductionFlows, pageInfo.getList(), customerResp);
        manualDeductionHisQueryResp.setCurrentPage(manualDeductionHisQueryReq.getCurrentPage());
        manualDeductionHisQueryResp.setTotalCount(pageInfo.getTotal());
        manualDeductionHisQueryResp.setTotalPageSize(pageInfo.getPages());
        return manualDeductionHisQueryResp;
    }

    /**
     * Ares历史查询
     * <p>
     * 查询Ares一键扣款的历史记录
     *
     * @param manualDeductionHisQueryReq Ares历史查询请求参数
     * @return 历史查询响应结果
     */
    public ManualDeductionHisQueryResp manualDeductAresHistory(ManualDeductionAresHisQueryReq manualDeductionHisQueryReq) {
        log.debug("ares history query, customerNoCount={}, uid={}",
                manualDeductionHisQueryReq.getCustomerNoList() != null ? manualDeductionHisQueryReq.getCustomerNoList().size() : 0,
                manualDeductionHisQueryReq.getUid());
        //前置校验
        checkAresQuery(manualDeductionHisQueryReq);
        List<String> customerNoList = manualDeductionHisQueryReq.getCustomerNoList();
        String uid = manualDeductionHisQueryReq.getUid();
        String mobileNo = manualDeductionHisQueryReq.getMobileNo();
        String cardNo = manualDeductionHisQueryReq.getDeductCardNo();
        String userName = manualDeductionHisQueryReq.getUserName();

        // 客户号和O系统用户名至少填一个
        checkManualDeductInfoQueryReq(manualDeductionHisQueryReq);

        // 获取客户信息
        List<CustomerInfoRes> customers = personasFeignClientProxy.findCustomers(
                StringUtils.isNotBlank(uid) ? Collections.singletonList(uid) : null,
                StringUtils.isNotBlank(mobileNo) ? Collections.singletonList(mobileNo) : null,
                customerNoList);

        if (CollectionUtils.isEmpty(customers) && (CollectionUtils.isNotEmpty(customerNoList) || StringUtils.isNotBlank(uid) || StringUtils.isNotBlank(mobileNo) || StringUtils.isNotBlank(userName))){
            return null;
        }

        // 姓名条件过滤
        if (CollectionUtils.isNotEmpty(customers) && StringUtils.isNotBlank(userName)){
            customers = customers.stream().filter(it -> userName.equals(it.getName())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(customers)){
                return null;
            }
        }

        // 转换 卡号 => 卡id
        String cardId = null;
        if (StringUtils.isNotBlank(cardNo)) {
            cardId = cardCommonService.convertCardId(cardNo);
            if (cardId == null) {
                log.debug("card not found by cardNo");
                return null;
            }
        }

        List<String> uids = CollectionUtils.isNotEmpty(customers) ? customers.stream().map(CustomerInfoRes::getUid).collect(Collectors.toList()) : null;

        // 查询汇总表
        ManualDeductDataRecordExample example2 = new ManualDeductDataRecordExample();
        // 组装ManualDeductDataRecordExample的查询条件
        manualDeductDataRecordExampleSql(example2, manualDeductionHisQueryReq, uids, cardId);

        Page<Object> page = PageHelper.startPage(manualDeductionHisQueryReq.getCurrentPage(), manualDeductionHisQueryReq.getPageSize());
        List<String> deductNos = manualDeductDataRecordMapper.selectDeductNos(example2);
        if (CollectionUtils.isEmpty(deductNos)) {
            log.debug("deductNos is empty");
            return null;
        }

        ManualDeductDataRecordExample example3 = new ManualDeductDataRecordExample();
        example3.createCriteria().andDeductNoIn(deductNos);
        List<ManualDeductDataRecord> manualDeductDataRecords = manualDeductDataRecordMapper.selectByExample(example3);
        if (CollectionUtils.isEmpty(manualDeductDataRecords)) {
            log.debug("data records is empty");
            return null;
        }

        // 查询订单表信息
        ManualDeductionFlowExample example = new ManualDeductionFlowExample();
        // 组装ManualDeductionFlowExample的查询条件
        manualDeductionFlowExampleSql(example, manualDeductionHisQueryReq, uids, cardId, deductNos);
        List<ManualDeductionFlow> manualDeductionFlows = manualDeductionFlowMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(manualDeductionFlows)) {
            log.debug("deduction flows is empty");
            return null;
        }

        //聚合转换
        List<ManualDeductSubmitBo> manualDeductSubmitBos = convertManualDeductSubmitBoV2(manualDeductDataRecords);

        // 转换返回结果
        ManualDeductionHisQueryResp manualDeductionHisQueryResp = conversionManualDeductionHisQueryResp(manualDeductionFlows, manualDeductSubmitBos);
        manualDeductionHisQueryResp.setCurrentPage(manualDeductionHisQueryReq.getCurrentPage());
        manualDeductionHisQueryResp.setTotalCount(page.getTotal());
        manualDeductionHisQueryResp.setTotalPageSize(page.getPages());
        return manualDeductionHisQueryResp;

    }

    private void checkAresQuery(ManualDeductionAresHisQueryReq manualDeductionHisQueryReq){
        ManualDeductConfigBo configBo = configs.getManualDeductConfigBo();
        if (CollectionUtils.isNotEmpty(manualDeductionHisQueryReq.getOperatorIdList()) && configBo.getMaxOperatorIdSize() < manualDeductionHisQueryReq.getOperatorIdList().size()){
            log.warn("人工扣款-Ares历史查询接口 operatorId超过阈值:{},本次发起数量:{}", configBo.getMaxOperatorIdSize(), manualDeductionHisQueryReq.getOperatorIdList().size());
            Checker.checkAndThrowException(configBo.getMaxOperatorIdSize() < manualDeductionHisQueryReq.getOperatorIdList().size(), "经办Id数量超过设置阈值");
        }
        if (CollectionUtils.isNotEmpty(manualDeductionHisQueryReq.getExtraOperatorList()) && configBo.getMaxExtraOperatorIdSize() < manualDeductionHisQueryReq.getExtraOperatorList().size()){
            log.warn("人工扣款-Ares历史查询接口 extraOperator超过阈值:{},本次发起数量:{}", configBo.getMaxOperatorIdSize(), manualDeductionHisQueryReq.getOperatorIdList().size());
            Checker.checkAndThrowException(configBo.getMaxOperatorIdSize() < manualDeductionHisQueryReq.getOperatorIdList().size(), "外部发起人数量超过设置阈值");
        }
    }

    /**
     * 批量扣款
     * <p>
     * 批量保存扣款任务到数据库
     *
     * @param manualDeductionBatchReq 批量扣款请求参数
     * @return 批量扣款响应结果
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public ManualDeductionBatchResp batchManualDeduct(ManualDeductionBatchReq manualDeductionBatchReq) {
        // 扣款时间段检查
        checkManualDeductTime(manualDeductionBatchReq.getOperatorId());
        ManualDeductionBatchResp manualDeductionBatchResp = new ManualDeductionBatchResp();
        manualDeductionBatchResp.setBizSerial(manualDeductionBatchReq.getBizSerial());
        if (CollectionUtils.isEmpty(manualDeductionBatchReq.getOrderNoList())
                || manualDeductionBatchReq.getOrderNoList().size() > configs.getManualDeductConfigBo().getBatchManualMaxSizePerTime()) {
            manualDeductionBatchResp.setCode(BatchDeductSubmitRespCodeEnum.F.getCode());
            manualDeductionBatchResp.setRespMsg("批次发送订单数量不符合要求!");
            return manualDeductionBatchResp;

        }
        List<ManualDeductBatch> manualDeductBatches = convertManualDeductBatch(manualDeductionBatchReq);
        int partitionSize = configs.getManualDeductConfigBo().getBatchPartitionSize();
        BatchDeductSubmitRespCodeEnum batchDeductSubmitRespCodeEnum = null;
        try {
            List<List<ManualDeductBatch>> partition = Lists.partition(manualDeductBatches, partitionSize);
            for (List<ManualDeductBatch> targetList : partition) {
                manualDeductBatchManage.batchSave(targetList);
            }
            batchDeductSubmitRespCodeEnum = BatchDeductSubmitRespCodeEnum.S;
        } catch (Exception e) {
            batchDeductSubmitRespCodeEnum = BatchDeductSubmitRespCodeEnum.F;
            log.error("batchManualDeduct error,{}", e);
        }
        manualDeductionBatchResp.setCode(batchDeductSubmitRespCodeEnum.getCode());
        manualDeductionBatchResp.setRespMsg(batchDeductSubmitRespCodeEnum.getDesc());

        return manualDeductionBatchResp;

    }

    /**
     * 获取渠道和资方下拉框选项
     *
     * @return 渠道和资方选项列表
     */
    public ChannelBankOptionResp channelBankOption() {
        ChannelBankOptionResp channelBankOptionResp = new ChannelBankOptionResp();

        List<ChannelBankOptionResp.BankOption> bankOptionList = new ArrayList<>();
        // 资方下拉框
        List<BankEnum> bankEnums = Arrays.asList(BankEnum.values());
        bankEnums.forEach(bankEnum -> {
            ChannelBankOptionResp.BankOption bankOption1 = new ChannelBankOptionResp.BankOption();
            bankOption1.setName(bankEnum.getBankName());
            bankOption1.setValue(bankEnum.name());
            bankOptionList.add(bankOption1);
        });
        // 渠道
        List<ChannelBankOptionResp.ChannelOption> channelOptionList = getChannelOption();
        channelBankOptionResp.setChannelOption(channelOptionList);
        channelBankOptionResp.setBankOption(bankOptionList);
        return channelBankOptionResp;
    }

    /**
     * 获取渠道选项列表
     * <p>
     * 构建渠道下拉框选项，包括还呗和其他配置的渠道
     *
     * @return 渠道选项列表
     */
    private List<ChannelBankOptionResp.ChannelOption> getChannelOption() {
        List<ChannelBankOptionResp.ChannelOption> channelOptionList = new ArrayList<>();
        // 渠道添加
        ChannelBankOptionResp.ChannelOption channelOption = new ChannelBankOptionResp.ChannelOption();
        channelOption.setName(HNB_NAME);
        channelOption.setValue(HNB);
        channelOptionList.add(channelOption);
        // 渠道下拉框
        Map<String, Map<String, String>> channelParamsMap = configs.getChannelParamsMap();
        channelParamsMap.forEach((s, stringStringMap) -> {
            ChannelBankOptionResp.ChannelOption channelOption1 = new ChannelBankOptionResp.ChannelOption();
            channelOption1.setName(stringStringMap.get("channelName"));
            channelOption1.setValue(s);
            channelOptionList.add(channelOption1);
        });
        return channelOptionList;
    }

    /**
     * 保存手动扣款提交信息V2
     * <p>
     * 事务性保存或更新扣款数据记录和扣款流水信息
     *
     * @param deductDataRecord 扣款数据记录
     * @param manualDeductionFlows 扣款流水列表
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveManualDeductSubmitInfoV2(ManualDeductDataRecord deductDataRecord, List<ManualDeductionFlow> manualDeductionFlows) {
        ManualDeductDataRecord existRecord = manualDeductDataRecordManage.queryManualDeductDataRecord(deductDataRecord.getDeductNo(), deductDataRecord.getUid(), deductDataRecord.getStmtInfo());
        log.debug("existRecord:{}",JSON.toJSONString(existRecord));
        if (existRecord == null){
            manualDeductDataRecordMapper.insertSelective(deductDataRecord);
        }else {
            manualDeductDataRecordManage.updateManualDeductDataRecord(deductDataRecord);
        }
        manualDeductionFlows.forEach(item -> {
            // 发起人id
            item.setCreatedId(deductDataRecord.getCreatedId() == null ? "" : deductDataRecord.getCreatedId());
            manualDeductionFlowMapper.insertSelective(item);
        });

    }

    /**
     * 保存手动扣款提交信息
     * <p>
     * 事务性保存扣款数据记录和扣款流水信息
     *
     * @param record 扣款数据记录
     * @param manualDeductionFlows 扣款流水列表
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveManualDeductSubmitInfo(ManualDeductDataRecord record, List<ManualDeductionFlow> manualDeductionFlows){
        manualDeductDataRecordMapper.insertSelective(record);
        manualDeductionFlows.forEach(item -> {
            // 发起人id
            item.setCreatedId(record.getCreatedId() == null ? "" : record.getCreatedId());
            manualDeductionFlowMapper.insertSelective(item);
        });
    }

    /**
     * 更新手动扣款结果（带返回值）
     * <p>
     * 使用分布式锁保证更新操作的原子性
     *
     * @param repayApplyResultResp 还款申请结果响应
     * @param deductExecNo 扣款执行编号
     * @return true-更新成功，false-更新失败
     */
    public boolean updateManualDeductResultWithReturn(RepayApplyResultResp repayApplyResultResp, String deductExecNo) {
        //实还流水
        String key = "ao:updateManualDeductResult:" + deductExecNo;
        boolean isHasUpdate = true;
        try {
            distributedLock.lock(key);
            isHasUpdate = updateManualDeductResult(repayApplyResultResp, deductExecNo);
        } catch (Exception e) {
            isHasUpdate = false;
            log.warn("update manual deduct result failed, deductExecNo={}", deductExecNo, e);
        } finally {
            distributedLock.unlock(key);
        }
        return isHasUpdate;
    }


    /**
     * 更新手动扣款结果
     * <p>
     * 根据还款引擎返回的结果更新扣款记录和流水状态
     *
     * @param repayApplyResultResp 还款申请结果响应
     * @param deductExecNo 扣款执行编号
     * @return true-更新成功，false-已结束无需更新
     */
    //  @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public boolean updateManualDeductResult(RepayApplyResultResp repayApplyResultResp, String deductExecNo) {
        ManualDeductDataRecord manualDeductDataRecord = manualDeductDataRecordManage.queryManualDeductDataRecordByDeductExecNo(repayApplyResultResp.getBizSerial());
        if (ManualDeductResultEnum.valueOf(manualDeductDataRecord.getHandleStatus()).isEnd()) {
            return false;
        }
        // 账单制
        boolean isStmt = TradeTypeEnum.STMT.name().equals(manualDeductDataRecord.getTradeType());
        String statusDesc = StringUtil.isEmpty(repayApplyResultResp.getMessage()) ? repayApplyResultResp.getStatus().getCaption() : repayApplyResultResp.getMessage();

        ManualDeductDataRecord manualDeductDataRecordNew = new ManualDeductDataRecord();
        manualDeductDataRecordNew.setId(manualDeductDataRecord.getId());
        manualDeductDataRecordNew.setHandleStatus(convertDeductResult(repayApplyResultResp.getStatus()).name());
        manualDeductDataRecordNew.setStatusDesc(statusDesc);
        manualDeductDataRecordNew.setDeductSucessAmt(repayApplyResultResp.getSuccessAmount());
        manualDeductDataRecordNew.setDeductChanel(CollectionUtils.isEmpty(repayApplyResultResp.getRepayDetailList()) ? "" : repayApplyResultResp.getRepayDetailList().get(0).getRepayChannel());
        //
        manualDeductDataRecordNew.setIncomeDate(repayApplyResultResp.getUpdateAt());
        manualDeductDataRecordManage.updateById(manualDeductDataRecordNew);
        List<ManualDeductionFlow> manualDeductionFlows = new ArrayList<>();
        // RE失败场景
        if (repayApplyResultResp.getStatus().isFailure()) {
            String key = adFunctions.getDeductCardCntnKey(manualDeductDataRecord.getDeductCardId(), DateUtil.conver2Str(new Date()));
            String numStr = cacheService.get(key);
            log.debug("deduct card failed, cardId={}, currentCount={}", manualDeductDataRecord.getDeductCardId(), numStr);
            Long deductNum = StringUtils.isBlank(numStr) ? 0L : Long.parseLong(numStr);
            manualDeductCommonService.setDeductCardNum(key, (deductNum + 1) + "");

            List<String> stageOrderNoList = repayApplyResultResp.getStageOrderNoList();
            if (CollectionUtils.isNotEmpty(stageOrderNoList)) {
                stageOrderNoList.forEach(s -> {
                    ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
                    manualDeductionFlow.setStatus(repayApplyResultResp.getStatus().name());
                    manualDeductionFlow.setStatusDesc(statusDesc);
                    manualDeductionFlow.setDeductSuccessAmt(0);
                    manualDeductionFlow.setDeductExecNo(deductExecNo);
                    manualDeductionFlow.setOrderNo(s);
                    manualDeductionFlows.add(manualDeductionFlow);
                });
            } else {
                log.debug("stmt repay failed, deductExecNo={}, status={}", deductExecNo, repayApplyResultResp.getStatus());
                // 账单制还款失败，stageOrderNoList没有值，将这次流水下的订单还款状态置为失败
                List<ManualDeductionFlow> manualDeductionFlows1 = manualDeductDataRecordManage.queryManualDeductDataFlowByDeductExecNoList(Collections.singletonList(deductExecNo));
                if (CollectionUtils.isNotEmpty(manualDeductionFlows1)) {
                    manualDeductionFlows1.forEach(o -> {
                        ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
                        manualDeductionFlow.setStatus(repayApplyResultResp.getStatus().name());
                        manualDeductionFlow.setStatusDesc(statusDesc);
                        manualDeductionFlow.setDeductSuccessAmt(0);
                        manualDeductionFlow.setDeductExecNo(deductExecNo);
                        manualDeductionFlow.setOrderNo(o.getOrderNo());
                        manualDeductionFlows.add(manualDeductionFlow);
                    });
                }

            }

        } else {
            // 成功场景
            Map<String, List<StagePlanVo>> map = repayApplyResultResp.getRepayDetailList().stream()
                    .filter(stagePlanVo -> StringUtils.isNotBlank(stagePlanVo.getOrderNo()))
                    .filter(stagePlanVo -> IntegerUtil.nullToZeroInt(stagePlanVo.getRepayAmount()) > 0)
                    .collect(Collectors.groupingBy(StagePlanVo::getOrderNo));
            map.forEach((k, v) -> {
                List<StagePlanVo> deductSuccessAmtList = map.get(k);
                Integer deductSuccessAmt = 0;
                for (StagePlanVo stagePlanVo : deductSuccessAmtList) {
                    deductSuccessAmt = deductSuccessAmt + IntegerUtil.nullToZeroInt(stagePlanVo.getRepayAmount());
                }

                ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
                manualDeductionFlow.setStatus(repayApplyResultResp.getStatus().name());
                manualDeductionFlow.setStatusDesc(statusDesc);
                manualDeductionFlow.setDeductSuccessAmt(deductSuccessAmt);
                manualDeductionFlow.setDeductExecNo(deductExecNo);
                manualDeductionFlow.setOrderNo(k);
                manualDeductionFlows.add(manualDeductionFlow);
            });
            // 部分还款成功
            if (repayApplyResultResp.getStatus().isPartSuccess()) {
                List<String> stageOrderNoList = null;
                // 订单制
                if (!isStmt) {
                    // 提交到RE的订单列表
                    stageOrderNoList = repayApplyResultResp.getStageOrderNoList();
                } else {
                    // 账单制
                    List<ManualDeductionFlow> manualDeductionFlows1 = manualDeductDataRecordManage.queryManualDeductDataFlowByDeductExecNoList(Collections.singletonList(deductExecNo));
                    if (CollectionUtils.isNotEmpty(manualDeductionFlows1)) {
                        stageOrderNoList = manualDeductionFlows1.stream().map(ManualDeductionFlow::getOrderNo).distinct().collect(Collectors.toList());
                    }
                }

                stageOrderNoList = Optional.ofNullable(stageOrderNoList).orElse(new ArrayList<>());

                // 还款失败的订单
                List<String> failureOrders = stageOrderNoList.stream()
                        .filter(s -> !map.containsKey(s))
                        .collect(Collectors.toList());

                if (CollectionUtils.isEmpty(failureOrders)) {
                    failureOrders = new ArrayList<>();
                }
                failureOrders.forEach(s -> {
                    ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
                    manualDeductionFlow.setStatus(RepayStatus.FAILURE.name());
                    manualDeductionFlow.setStatusDesc(RepayStatus.FAILURE.getCaption());
                    manualDeductionFlow.setDeductSuccessAmt(0);
                    manualDeductionFlow.setDeductExecNo(deductExecNo);
                    manualDeductionFlow.setOrderNo(s);
                    manualDeductionFlows.add(manualDeductionFlow);
                });
            }

        }
        log.debug("manualDeductionFlows = {}", JSON.toJSONString(manualDeductionFlows));
        manualDeductDataRecordManage.updateByOrderNoAndDeductExecNo(manualDeductionFlows);
        return true;
    }

    public void sendDeductMsg(String uid, String sceneCode, String deductCardId,
                              RepayApplyResultResp repayApplyResultResp,
                              TradeTypeEnum tradeTypeEnum) {
        String newStatus = repayApplyResultResp.getStatus() == null ? null : repayApplyResultResp.getStatus().name();
        if (cn.caijiajia.accountingoperation.common.constants.Constants.Status.FAILURE.equals(newStatus) ||
                cn.caijiajia.accountingoperation.common.constants.Constants.Status.PART_SUCCESS.equals(newStatus) ||
                cn.caijiajia.accountingoperation.common.constants.Constants.Status.SUCCESS.equals(newStatus)) {
            // 失败 部分扣款成功 全部扣款成功
            // 构建需要发送的消息
            ManualDeductResultNewMsg manualDeductionResultMsg = buildManualDeductionResultMsg(uid, sceneCode, deductCardId,
                    repayApplyResultResp, tradeTypeEnum);
            // 发送人工扣款结果消息
            if(configs.getEventSendConfig().isManualDeductSendOpen() ||
                    FunSwitchSmartGrayConfig.isSwitchOn(FunSwitchWithUidGrayConfigEnum.MANUAL_DEDUCT_EVENT_SEND_SWITCH,
                            configs.getEventSendConfig().getDeductGrayConfig(), uid)){
                log.info("sendDeductMsg event");
                eventProducer.send(Constants.USR_RPY_MAN_OFL_DDT, repayApplyResultResp.getCreateAt().getTime(), uid, manualDeductionResultMsg);
            }else {
                accountingOperationProducer.sendManualDeductionResultMsgNew(manualDeductionResultMsg);
            }

            if (configs.getManualDeductV2().isPrintLogFlag()) {
                log.info("新人工扣款发送短信消息：{}", JSON.toJSONString(manualDeductionResultMsg));
            }
        }
    }

    /**
     * 构建手动扣款结果消息
     * <p>
     * 根据扣款结果构建发送给用户的消息内容
     *
     * @param uid 用户ID
     * @param sceneCode 场景代码
     * @param deductCardId 扣款卡ID
     * @param repayApplyResultResp 还款申请结果响应
     * @param tradeTypeEnum 交易类型枚举
     * @return 手动扣款结果消息对象
     */
    private ManualDeductResultNewMsg buildManualDeductionResultMsg(String uid, String sceneCode, String deductCardId,
                                                                   RepayApplyResultResp repayApplyResultResp,
                                                                   TradeTypeEnum tradeTypeEnum) {
        log.debug("build deduct msg, uid={}, sceneCode={}, cardId={}, status={}",
                uid, sceneCode, deductCardId, repayApplyResultResp.getStatus());
        // 订单信息
        StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(uid, null, repayApplyResultResp.getStageOrderNoList(), null, true, null, false);
        ManualDeductResultNewMsg msg = new ManualDeductResultNewMsg();
        RepayStatus status = repayApplyResultResp.getStatus();
        // 业务类型
        String businessType = "";

        msg.setRepayStatus(status.getCaption());
        msg.setRepaySuccessAmount(covertIsNull(repayApplyResultResp.getSuccessAmount()));
        msg.setRepayFailureAmount(covertIsNull(repayApplyResultResp.getFailureAmount()));
        if (tradeTypeEnum != null && TradeTypeEnum.STMT.name().equals(tradeTypeEnum.name())) {
            businessType = BusinessTypeEnum.ENJOY_PAY.name();
        } else {
            Set<String> businessTypeSet = stageOrdersResp.getOrdersInfoList().stream().map(OrdersInfo::getBusinessType).collect(Collectors.toSet());
            businessType = String.join(",", businessTypeSet);
        }
        msg.setBusinessType(businessType);
        msg.setSceneCode(sceneCode);
        msg.setUid(uid);
        msg.setFailCauseForCustomer("");
        // 还款失败安全话术转换
        if (status.equals(RepayStatus.FAILURE) || status.equals(RepayStatus.PART_SUCCESS)) {
            msg.setFailCauseForCustomer(getSafetyMsg(repayApplyResultResp.getStandardCodeList()));
        }

        // 设置还款方式
        String repayWay = null;
        // 卡信息
        if (Constants.OFF_AUT_REP.equals(sceneCode)) {
            //苏宁线下还款特殊处理，repayway取订单号后四位(苏宁线下还款公用人工扣款逻辑)
            if (repayApplyResultResp.getStageOrderNoList().size() > 0) {
                String orderNo = repayApplyResultResp.getStageOrderNoList().get(0);
                repayWay = StringUtils.right(orderNo, 4);
            }
        } else {
            CardWrapper cardWrapper = cardProxy.getCard(deductCardId);
            if (cardWrapper != null && cardWrapper.getCard() != null) {
                String cardNo = cardWrapper.getCard().getCardNo();
                repayWay = "储蓄卡" + ((StringUtils.isNotEmpty(cardNo) && cardNo.length() > 4) ? StringUtils.substring(cardNo, cardNo.length() - 4) : null);
            }
        }

        msg.setRepayWay(repayWay);
        Set<String> channelSet = stageOrdersResp.getOrdersInfoList().stream().map(OrdersInfo::getChannel).collect(Collectors.toSet());
        msg.setChannel(String.join(",", channelSet));

        Set<String> productSet = stageOrdersResp.getOrdersInfoList().stream().map(OrdersInfo::getProductCd).collect(Collectors.toSet());
        msg.setProductCds(String.join(",", productSet));

        msg.setReduceAmount(covertIsNull(repayApplyResultResp.getReduceAmount()));
        msg.setRebackAmount(covertIsNull(repayApplyResultResp.getRebackAmount()));
        msg.setRebackChannel(getRebackChannel(repayApplyResultResp.getRebackChannel(), repayApplyResultResp.getRebackCardNo()));
        return msg;

    }

    /**
     * 金额判断且转换
     *
     * @param amount
     * @return
     */
    private Integer covertIsNull(Integer amount) {
        if (amount != null) {
            return amount;
        }
        return 0;
    }

    /**
     * 安全话术转换
     *
     * @param standardCodeList
     * @return
     */
    public String getSafetyMsg(List<String> standardCodeList) {
        // 还款失败安全话术转换
        if (CollectionUtils.isNotEmpty(standardCodeList) && repayErrorMsg != null) {
            Collection<DictItem> dictItems = repayErrorMsg.values();
            if (CollectionUtils.isNotEmpty(dictItems)) {
                String safetyMsg = dictItems.stream()
                        .filter(dictItem -> standardCodeList.contains(dictItem.getDictItemCode()))
                        .map(DictItem::getDictItemName)
                        .findFirst().orElse(null);
                if (StringUtils.isBlank(safetyMsg)) {
                    safetyMsg = dictItems.stream()
                            .filter(dictItem -> dictItem.getDictItemCode().equals(DEFAULT_SAFETY_MSG_CODE))
                            .map(DictItem::getDictItemName)
                            .findFirst().orElse(null);
                }
                return safetyMsg;
            }
        }
        return null;
    }

    /**
     * 获取返现渠道
     *
     * @param rebackChannel
     * @param cardNo
     * @return
     */
    public String getRebackChannel(String rebackChannel, String cardNo) {
        if (StringUtils.isNotEmpty(rebackChannel)) {
            if (CardTypeEnum.DEBIT.name().equals(rebackChannel)) {
                return "还享花溢缴款帐户";
            } else if (CardTypeEnum.DEBIT_CARD.name().equals(rebackChannel)) {
                if (StringUtils.isNotEmpty(cardNo)) {
                    return "储蓄卡尾号" + cardNo.substring(cardNo.length() - 4);
                }
            }
        }
        return "";
    }

    /**
     * 参数校验
     */
    private void checkManualDeductInfoQueryReq(String customerNo, String orderNo, String uid) {
        if (!ObjectUtils.anyNotNull(customerNo, orderNo, uid)) {
            throw new CjjClientException(9999, "客户号、UID、订单号必须选填一项");
        }
    }

    /**
     * 参数校验
     */
    private void checkManualDeductInfoQueryReq(ManualDeductionAresHisQueryReq queryReq) {
        if (CollectionUtils.isEmpty(queryReq.getCustomerNoList()) && CollectionUtils.isEmpty(queryReq.getOperatorIdList())){
            throw new CjjClientException(9999, "客户号、O系统用户名必须选填一项");
        }
        if (StringUtils.isBlank(queryReq.getUid()) && StringUtils.isBlank(queryReq.getMobileNo()) &&
                CollectionUtils.isEmpty(queryReq.getCustomerNoList()) && StringUtils.isNotBlank(queryReq.getUserName())){
            throw new CjjClientException(9999, "uid、手机号、客户号必须选填一项");
        }
    }


    /**
     * 处理订单集合
     *
     * @return
     */
    private ManualDeductInfoQueryResp.OrderInfo handleOrderInfoList(OrdersInfo ordersInfo, boolean isExceedQuery) {
        // 卡号脱敏
        String maskCardNo = "";
        String cardId = "";
        // 查询用户在不同资方下的默认借记卡信息
        if (configs.getManualDeductConfigBo().isGrayDefaultCard()){
            DefaultDebitCardBo debitCardBo = Optional.ofNullable(cardCommonService.getDefaultDebitCardV2(ordersInfo.getUid(), ordersInfo.getBusinessType(),
                    ordersInfo.getBank(), ordersInfo.getChannel())).orElse(new DefaultDebitCardBo());
            maskCardNo = AoCardServiceImpl.maskCardNo(debitCardBo.getCardNo());
            cardId = debitCardBo.getCardId();
        }else {
            DefaultDebitCardResp fundsDebitCardResp = getFundsDebitCardResp(ordersInfo.getUid(), ordersInfo.getBank(), ordersInfo.getChannel());
            maskCardNo = AoCardServiceImpl.maskCardNo(fundsDebitCardResp.getCardNo());
            cardId = fundsDebitCardResp.getCardId();
        }
        // 本金
        int orderLeftPrincipal = 0;
        // 手续费
        int orderLeftFee = 0;
        // 担保费
        int orderLeftWarrantyFee = 0;
        // 提前结清手续费
        int leftEarlySettleFee = 0;
        // 违约金
        int leftLateFee = 0;
        // 罚息
        int leftPentyFee = 0;
        // 复利
        int leftCompFee = 0;
        // 资产管理咨询费
        int leftAmcFee = 0;
        // 逾期查询，过滤未来期的金额统计
        if (isExceedQuery) {
            orderLeftPrincipal = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0)
                    .mapToInt(value -> convertIntValue(value.getLeftPrincipal())).sum();
            // 手续费
            orderLeftFee = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0)
                    .mapToInt(value -> convertIntValue(value.getLeftFee())).sum();
            // 担保费
            orderLeftWarrantyFee = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0)
                    .mapToInt(value -> convertIntValue(value.getLeftWarrantyFee())).sum();

            // 违约金
            leftLateFee = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0)
                    .mapToInt(value -> convertIntValue(value.getLeftLateFee())).sum();
            // 罚息
            leftPentyFee = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0)
                    .mapToInt(value -> convertIntValue(value.getLeftInterest())).sum();
            // 复利
            leftCompFee = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0)
                    .mapToInt(value -> convertIntValue(value.getLeftCompoundInterest())).sum();
            //提前结清手续费
            leftEarlySettleFee = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0)
                    .mapToInt(value -> convertIntValue(value.getLeftPrepaymentFee())).sum();
            //资产管理咨询费
            leftAmcFee = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0)
                    .mapToInt(value -> convertIntValue(value.getLeftAmcFee())).sum();
        } else {
            orderLeftPrincipal = ordersInfo.getPlanInfoList().stream()
                    .mapToInt(value -> convertIntValue(value.getLeftPrincipal())).sum();
            // 手续费
            orderLeftFee = ordersInfo.getPlanInfoList().stream()
                    .mapToInt(value -> convertIntValue(value.getLeftFee())).sum();
            // 担保费
            orderLeftWarrantyFee = ordersInfo.getPlanInfoList().stream()
                    .mapToInt(value -> convertIntValue(value.getLeftWarrantyFee())).sum();

            // 违约金
            leftLateFee = ordersInfo.getPlanInfoList().stream()
                    .mapToInt(value -> convertIntValue(value.getLeftLateFee())).sum();
            // 罚息
            leftPentyFee = ordersInfo.getPlanInfoList().stream()
                    .mapToInt(value -> convertIntValue(value.getLeftInterest())).sum();
            // 复利
            leftCompFee = ordersInfo.getPlanInfoList().stream()
                    .mapToInt(value ->
                            convertIntValue(value.getLeftCompoundInterest())).sum();
            // 提前结清手续费
            leftEarlySettleFee = ordersInfo.getPlanInfoList().stream()
                    .mapToInt(value -> convertIntValue(value.getLeftPrepaymentFee())).sum();
            //资产管理咨询费
            leftAmcFee = ordersInfo.getPlanInfoList().stream()
                    .mapToInt(value -> convertIntValue(value.getLeftAmcFee())).sum();
        }

        // 总金额
        int totalLeftAmount = orderLeftPrincipal + orderLeftFee + orderLeftWarrantyFee + leftLateFee + leftPentyFee + leftCompFee + leftEarlySettleFee + leftAmcFee;

        ManualDeductInfoQueryResp.OrderInfo orderInfo = new ManualDeductInfoQueryResp.OrderInfo();
        orderInfo.setOrderNo(ordersInfo.getOrderNo());
        orderInfo.setDefaultDebitCardNo(maskCardNo);
        orderInfo.setDefaultDebitCardId(cardId);
        orderInfo.setBusinessType(BusinessTypeEnum.getDescription(ordersInfo.getBusinessType()));
        orderInfo.setBankName(bankName(ordersInfo.getBank()));
        orderInfo.setChannelCode(ordersInfo.getChannel());
        orderInfo.setChannel(convertChannelName(ordersInfo.getChannel()));
        orderInfo.setOrderOverDueSatge(ordersInfo.getExceedStatus());
        //放款时间
        orderInfo.setLoanDate(ordersInfo.getFirstInterestDate());

        orderInfo.setLeftPrincipal(orderLeftPrincipal);
        orderInfo.setLeftFee(orderLeftFee);
        orderInfo.setLeftWarrantyFee(orderLeftWarrantyFee);
        orderInfo.setLeftEarlySettleFee(leftEarlySettleFee);
        orderInfo.setLeftLateFee(leftLateFee);
        orderInfo.setLeftPentyFee(leftPentyFee);
        orderInfo.setLeftCompFee(leftCompFee);
        orderInfo.setLeftAmcFee(leftAmcFee);
        orderInfo.setTotalLeftAmount(totalLeftAmount);
        orderInfo.setThirdPayingOrder(ordersInfo.getPlanInfoList().stream().anyMatch(it -> StringUtils.equals(StagePlanStatusEnum.THIRD_PAYING.name(), it.getLendStatus())) ?
                Indicator.Y.name() : Indicator.N.name());

        List<ManualDeductInfoQueryResp.PlanInfo> list = new ArrayList<>();
        // 获取标
        Map<Integer, AssetLabelDTO> labelMap = queryObtainTag(ordersInfo.getOrderNo(), ordersInfo.getAssetId());
        // 订单明细
        for (OrdersInfo.PlanInfo planInfo : ordersInfo.getPlanInfoList()) {
            ManualDeductInfoQueryResp.PlanInfo planInfoPo = handlePlanInfo(planInfo, labelMap);
            list.add(planInfoPo);
        }
        orderInfo.setPlanInfoList(list);
        return orderInfo;
    }


    /**
     * 查询资产标签
     * <p>
     * 根据订单号和资产ID查询已获得的资产标签信息
     *
     * @param orderNo 订单号
     * @param assetId 资产ID
     * @return 资产标签映射，key为期数，value为标签信息
     */
    public Map<Integer, AssetLabelDTO> queryObtainTag(String orderNo, String assetId) {
        List<AssetLabelDTO> assetLabelList = Optional.ofNullable(assetLabelFeignClientProxy.getAssetLabel(orderNo,
                assetId, null, LabelTypeEnum.OBTAINED)).orElse(new ArrayList<>());
        return assetLabelList.stream().collect(Collectors.toMap(AssetLabelDTO::getStageNo, Function.identity()));
    }


    /**
     * 处理分期计划信息
     * <p>
     * 将订单分期计划信息转换为查询响应对象
     *
     * @param orderPlanInfo 订单分期计划信息
     * @param labelMap 资产标签映射
     * @return 分期计划信息响应对象
     */
    private ManualDeductInfoQueryResp.PlanInfo handlePlanInfo(OrdersInfo.PlanInfo orderPlanInfo,
                                                              Map<Integer, AssetLabelDTO> labelMap) {
        // 本金
        int principal = convertIntValue(orderPlanInfo.getLeftPrincipal());
        // 手续费
        int fee = convertIntValue(orderPlanInfo.getLeftFee());
        // 担保费
        int warrantyFee = convertIntValue(orderPlanInfo.getLeftWarrantyFee());
        // 提前结清手续费
        int leftEarlySettleFee = 0;
        // 违约金
        int leftLateFee = convertIntValue(orderPlanInfo.getLeftLateFee());
        // 罚息
        int leftInterest = convertIntValue(orderPlanInfo.getLeftInterest());
        // 复利
        int compoundInterest = convertIntValue(orderPlanInfo.getLeftCompoundInterest());
        // 复利
        int leftAmcFee = convertIntValue(orderPlanInfo.getLeftAmcFee());
        // 总金额
        int totalLeftAmount = principal + fee + warrantyFee + leftLateFee + leftInterest + compoundInterest + leftAmcFee;

        // 订单明细
        ManualDeductInfoQueryResp.PlanInfo planInfo = new ManualDeductInfoQueryResp.PlanInfo();
        planInfo.setStageNo(orderPlanInfo.getStageNo());
        planInfo.setStagePlanNo(orderPlanInfo.getStagePlanNo());
        planInfo.setPmtDueDate(orderPlanInfo.getRepaymentDate());
        planInfo.setPlanOverDueStage(orderPlanInfo.getExceedStatus());
        // 获取标
        AssetLabelDTO assetLabelDTO = labelMap.get(orderPlanInfo.getStageNo());
        String assetLabel = (assetLabelDTO != null && StringUtils.isNotBlank(assetLabelDTO.getObtainedLabel())) ?
                TagTypeEnum.valueOf(assetLabelDTO.getObtainedLabel()).getDesc() : null;
        planInfo.setObtainTag(assetLabel);

        planInfo.setLeftPrincipal(principal);
        planInfo.setLeftFee(fee);
        planInfo.setLeftWarrantyFee(warrantyFee);
        planInfo.setLeftEarlySettleFee(leftEarlySettleFee);
        planInfo.setLeftLateFee(leftLateFee);
        planInfo.setLeftPentyFee(leftInterest);
        planInfo.setLeftCompFee(compoundInterest);
        planInfo.setLeftAmcFee(leftAmcFee);
        planInfo.setTotalLeftAmount(totalLeftAmount);
        planInfo.setIsOverDue(conversionIsOverDue(orderPlanInfo.getRepaymentDate()));
        return planInfo;
    }


    /**
     * 转换手动扣款信息查询响应
     * <p>
     * 汇总订单信息并构建查询响应对象
     *
     * @param handleOrderInfoList 订单信息列表
     * @param customerResp 客户信息响应
     * @param manualDeductInfoQueryReq 手动扣款信息查询请求
     * @return 手动扣款信息查询响应对象
     */
    private ManualDeductInfoQueryResp conversionManualDeductInfoQueryResp
    (List<ManualDeductInfoQueryResp.OrderInfo> handleOrderInfoList,
     CustomerInfoRes customerResp,
     ManualDeductInfoQueryReq manualDeductInfoQueryReq) {
        int leftPrincipal = 0;
        int leftFee = 0;
        int leftWarrantyFee = 0;
        int leftEarlySettleFee = 0;
        int leftLateFee = 0;
        int leftPentyFee = 0;
        int leftCompFee = 0;
        int leftAmcFee = 0;

        for (ManualDeductInfoQueryResp.OrderInfo orderInfo : handleOrderInfoList) {
            leftPrincipal += orderInfo.getLeftPrincipal();
            leftFee += orderInfo.getLeftFee();
            leftWarrantyFee += orderInfo.getLeftWarrantyFee();
            leftEarlySettleFee += orderInfo.getLeftEarlySettleFee();
            leftLateFee += orderInfo.getLeftLateFee();
            leftPentyFee += orderInfo.getLeftPentyFee();
            leftCompFee += orderInfo.getLeftCompFee();
            leftAmcFee += orderInfo.getLeftAmcFee();
        }
        // 总金额
        int totalLeftAmount = leftPrincipal + leftFee + leftWarrantyFee + leftEarlySettleFee + leftLateFee + leftPentyFee + leftCompFee + leftAmcFee;

        ManualDeductInfoQueryResp manualDeductInfoQueryResp = new ManualDeductInfoQueryResp();
        manualDeductInfoQueryResp.setCustomerNo(customerResp.getCustomerNo());
        manualDeductInfoQueryResp.setUserName(customerResp.getName());
        manualDeductInfoQueryResp.setUid(customerResp.getUid());
        manualDeductInfoQueryResp.setMobileNo(workOrderCommonService.desensitization(customerResp.getMobile(), TuominEnum.MOBILE));

        manualDeductInfoQueryResp.setLeftPrincipal(leftPrincipal);
        manualDeductInfoQueryResp.setLeftFee(leftFee);
        manualDeductInfoQueryResp.setLeftWarrantyFee(leftWarrantyFee);
        manualDeductInfoQueryResp.setLeftEarlySettleFee(leftEarlySettleFee);
        manualDeductInfoQueryResp.setLeftLateFee(leftLateFee);
        manualDeductInfoQueryResp.setLeftPentyFee(leftPentyFee);
        manualDeductInfoQueryResp.setLeftCompFee(leftCompFee);
        manualDeductInfoQueryResp.setLeftAmcFee(leftAmcFee);
        manualDeductInfoQueryResp.setTotalLeftAmount(totalLeftAmount);
        manualDeductInfoQueryResp.setDeductTag(manualDeductInfoQueryReq.getDeductTag());
        if (CollectionUtils.isNotEmpty(handleOrderInfoList)) {
            handleOrderInfoList.sort(Comparator.comparing(ManualDeductInfoQueryResp.OrderInfo::getOrderNo));
        }
        manualDeductInfoQueryResp.setOrderInfoList(handleOrderInfoList);
        return manualDeductInfoQueryResp;
    }


    /**
     * 用户在不同资方下的默认借记卡信息
     */
    private DefaultDebitCardResp getFundsDebitCardResp(String uid, String bank, String channel) {
        // ~ Handle funds default card
        return Optional.ofNullable(this.manualDeductionRpcService.getFundsDebitCardResp(uid, bank, channel)).orElse(new DefaultDebitCardResp());
    }


    /**
     * 页面查询逾期状态过滤
     * <p>
     * 根据逾期状态过滤订单列表
     *
     * @param exceedStatus 逾期状态
     * @param ordersInfoList 订单信息列表
     * @return 过滤后的订单列表
     */
    private List<OrdersInfo> filterExceedOrder(String exceedStatus, List<OrdersInfo> ordersInfoList) {
        if (StringUtils.isBlank(exceedStatus)) {
            return ordersInfoList;
        }
        List<OrdersInfo> filters = ordersInfoList.stream().filter(v -> {
            // 还款中
            if (StringUtils.equals(v.getLendStatus(), StageOrderStatusEnum.LENDING.name())) {
                return true;
            } else {
                // 逾期
                return StringUtils.equals(v.getLendStatus(), StageOrderStatusEnum.EXCEED.name());
            }

        }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filters)) {
            log.debug("filter by exceed status, no result");
            return null;
        }
        filters.forEach(v -> v.getPlanInfoList().removeIf(k -> !cn.caijiajia.accountingoperation.constant.Constants.STAGE_PLAN_STATUS_SHOW.contains(k.getLendStatus())));
        filters.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
        if (CollectionUtils.isEmpty(filters)) {
            log.debug("filter by exceed status, no result");
            return null;
        }
        if (StringUtils.isNotBlank(exceedStatus)) {
            // 全部
            if (StringUtils.equals(exceedStatus, cn.caijiajia.accountingoperation.common.constants.Constants.ALL)) {
                return filters;
                // 已逾期
            } else if (StringUtils.equals(exceedStatus, cn.caijiajia.accountingoperation.common.constants.Constants.EXCEED)) {
                return filters.stream().filter(v -> !StringUtils.equals(cn.caijiajia.accountingoperation.common.constants.Constants.M0, v.getExceedStatus())).collect(Collectors.toList());
            } else {
                return filters.stream().filter(v -> StringUtils.equals(v.getExceedStatus(), exceedStatus)).collect(Collectors.toList());
            }
        } else {
            return filters;
        }
    }

    /**
     * 转化-分期逾期状态
     *
     * @param repaymentDate
     */
    public static String conversionIsOverDue(Date repaymentDate) {
//        repaymentDate跟当前系统日期（年月日）比较
//        等于：N
//        小于：O
//        大于：U
        // 0 如果两个 auditDate 是同一天，-1 如果 first 日期在 second 前面, 1 如果 first 日期在 second 后面
        int num = DateUtil.compareDate(repaymentDate, new Date());
        switch (num) {
            case 0:
                // 同一天
                return OverDueStatusEnum.N.name();
            case -1:
                // 小于
                return OverDueStatusEnum.O.name();
            case 1:
                return OverDueStatusEnum.U.name();
            default:
                return "";
        }
    }


    /**
     * 过滤页面查询条件
     * <p>
     * 根据查询条件过滤订单列表，包括姓名、资方、渠道、逾期状态等
     *
     * @param ordersInfoList 订单信息列表
     * @param manualDeductInfoQueryReq 手动扣款信息查询请求
     * @param customerResp 客户信息响应
     * @param isExceedQuery 是否逾期查询
     * @return 过滤后的订单列表
     */
    public List<OrdersInfo> filterCondition(List<OrdersInfo> ordersInfoList,
                                            ManualDeductInfoQueryReq manualDeductInfoQueryReq,
                                            CustomerInfoRes customerResp,
                                            boolean isExceedQuery) {
        String userName = manualDeductInfoQueryReq.getUserName();
        List<String> bankList = manualDeductInfoQueryReq.getBank();
        List<String> channelList = manualDeductInfoQueryReq.getChannel();
        List<String> pending = StageOrderStatusEnum.getPending();

        // 姓名过滤
        if (StringUtils.isNotBlank(userName) && !userName.equals(customerResp.getName())) {
            log.debug("filter by user name, no match");
            return null;
        }

        // 资方过滤
        if (CollectionUtils.isNotEmpty(bankList)) {
            ordersInfoList.removeIf(o -> !bankList.contains(o.getBank()));
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                log.debug("filter by bank, no result");
                return null;
            }
        }

        // 渠道过滤
        if (CollectionUtils.isNotEmpty(channelList)) {
            // 特殊处理还呗渠道：除了渠道下拉框，其它都算是还呗的渠道
            if (channelList.contains(Constants.HNB)) {
                List<ChannelBankOptionResp.ChannelOption> channelOptionList = getChannelOption();
                List<String> channelOptionValueList = channelOptionList.stream().filter(item -> !(Constants.HNB.equals(item.getValue()))).map(ChannelBankOptionResp.ChannelOption::getValue).collect(Collectors.toList());
                List<String> collect = ordersInfoList.stream().map(OrdersInfo::getChannel).distinct().collect(Collectors.toList());
                collect.removeIf(o -> channelOptionValueList.contains(o));
                if (CollectionUtils.isNotEmpty(collect)) {
                    channelList.addAll(collect);
                }
            }
            ordersInfoList.removeIf(o -> !channelList.contains(o.getChannel()));
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                log.debug("filter by channel, no result");
                return null;
            }
        }

        //过滤轻资产订单
        ordersInfoList.removeIf(o -> AssetAttributeEnum.LIGNT_ASSET
                .equals(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(o.getBank())));
        if (CollectionUtils.isEmpty(ordersInfoList)) {
            log.debug("filter light asset orders, no result");
            return null;
        }

        // 过滤账单制订单（还享花）
        ordersInfoList.removeIf(o -> BusinessTypeEnum.ENJOY_PAY.name().equals(o.getBusinessType()));
        if (CollectionUtils.isEmpty(ordersInfoList)) {
            log.debug("filter stmt orders, no result");
            return null;
        }

        // 过滤协商还款订单
        if (!checkManualDeductSupportNegotiate()) {
            ordersInfoList.removeIf(o -> negotiateRepayService.checkOrderNegotiating(o.getOrderNo()));
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                log.debug("filter negotiate orders, no result");
                return null;
            }
        }

        // 过滤分期
        ordersInfoList.forEach(ordersInfo -> {
            ordersInfo.getPlanInfoList()
                    .removeIf(planInfo -> !pending.contains(planInfo.getLendStatus()));
        });
        ordersInfoList.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
        if (CollectionUtils.isEmpty(ordersInfoList)) {
            log.debug("filter plans, no result");
            return null;
        }

        // 逾期查询，获取逾期状态的订单，分期今天到期、最近一期未到期计划
        if (isExceedQuery) {
            ordersInfoList.forEach(ordersInfo -> {
                // 逾期状态的订单和分期今天到期
                List<OrdersInfo.PlanInfo> collect = ordersInfo.getPlanInfoList()
                        .stream().filter(planInfo ->
                                DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) <= 0
                        ).collect(Collectors.toList());

                // 未到期的分期
                List<OrdersInfo.PlanInfo> settingCollect = ordersInfo.getPlanInfoList()
                        .stream().filter(planInfo ->
                                DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) > 0
                        ).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(settingCollect)) {
                    // 逾期查询时，若客户未逾期仍需查询出客户m0到期的计划及最近一期未到期的计划。
                    collect.add(settingCollect.get(0));
                }
                ordersInfo.setPlanInfoList(collect);
            });
            ordersInfoList.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                log.debug("filter exceed query, no result");
                return null;
            }
        }

        // 页面查询逾期状态过滤
        List<OrdersInfo> targetFilterOrdersInfos = filterExceedOrder(manualDeductInfoQueryReq.getOverDueStage(), ordersInfoList);
        if (CollectionUtils.isEmpty(targetFilterOrdersInfos)) {
            log.debug("filter by exceed stage, no result");
            return null;
        }
        targetFilterOrdersInfos.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
        return targetFilterOrdersInfos;
    }

    /**
     * 人工扣款是否支持协商还款
     */
    public boolean checkManualDeductSupportNegotiate() {
        try {
            CommonRuleElementObject commonRuleElementObject = accountBillWorkShopService.queryCommonRule();
            return commonRuleElementObject.getIsManualDeductSupportNegotiate();
        } catch (Exception e) {
            log.warn("账务车间获取’人工扣款是否支持协商还款参数‘异常", e);
            return false;
        }
    }

    /**
     * 筛选订单
     * <p>
     * 根据扣款类型过滤订单列表
     *
     * @param ordersInfoList 订单列表
     * @param deductTagEnum 扣款类型
     * @return 过滤后的订单列表
     */
    public List<OrdersInfo> filterCondition(List<OrdersInfo> ordersInfoList, DeductTagEnum deductTagEnum) {
        List<String> pending = StageOrderStatusEnum.getPending();

        //过滤轻资产订单
        ordersInfoList.removeIf(o -> AssetAttributeEnum.LIGNT_ASSET
                .equals(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(o.getBank())));
        if (CollectionUtils.isEmpty(ordersInfoList)) {
            log.debug("filter light asset orders, no result");
            return Collections.emptyList();
        }

        // 过滤账单制订单（还享花）
        ordersInfoList.removeIf(o -> BusinessTypeEnum.ENJOY_PAY.name().equals(o.getBusinessType()));
        if (CollectionUtils.isEmpty(ordersInfoList)) {
            log.debug("filter stmt orders, no result");
            return Collections.emptyList();
        }

        // 过滤协商还款订单
        if (!checkManualDeductSupportNegotiate()) {
            ordersInfoList.removeIf(o -> negotiateRepayService.checkOrderNegotiating(o.getOrderNo()));
            if (CollectionUtils.isEmpty(ordersInfoList)) {
                log.debug("filter negotiate orders, no result");
                return Collections.emptyList();
            }
        }

        // 过滤分期
        ordersInfoList.forEach(ordersInfo -> {
            ordersInfo.getPlanInfoList()
                    .removeIf(planInfo -> !pending.contains(planInfo.getLendStatus()));
        });
        //过滤已出让或待出让订单分期
        ordersInfoList.forEach(ordersInfo -> ordersInfo.getPlanInfoList()
                .removeIf(planInfo -> TagTypeEnum.SOLD.name().equals(planInfo.getProcessTagType()) || TagTypeEnum.PRE_SOLD.name().equals(planInfo.getProcessTagType())));

        ordersInfoList.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
        if (CollectionUtils.isEmpty(ordersInfoList)) {
            log.debug("filter plans, no result");
            return Collections.emptyList();
        }

        // 逾期查询，获取逾期状态的订单
        handleDeductTag(ordersInfoList, deductTagEnum);
        ordersInfoList.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
        if (CollectionUtils.isEmpty(ordersInfoList)) {
            log.debug("filter by deduct tag, no result");
            return Collections.emptyList();
        }

        ordersInfoList.removeIf(v -> CollectionUtils.isEmpty(v.getPlanInfoList()));
        return ordersInfoList;
    }

    private static void handleDeductTag(List<OrdersInfo> ordersInfoList, DeductTagEnum deductTagEnum) {
        ordersInfoList.forEach(ordersInfo -> {
            // 逾期状态的订单和分期今天到期
            List<OrdersInfo.PlanInfo> collect = ordersInfo.getPlanInfoList()
                    .stream().filter(planInfo ->
                            filterByDeductTag(planInfo.getRepaymentDate(), deductTagEnum)
                    ).collect(Collectors.toList());

            ordersInfo.setPlanInfoList(collect);
        });
    }

    private static boolean filterByDeductTag(Date repaymentDate, DeductTagEnum deductTagEnum) {
        boolean isOverDue = DateUtil.compareDate(repaymentDate, new Date()) < 0;
        return DeductTagEnum.O != deductTagEnum || isOverDue;
    }

    /**
     * 获取客户信息
     * <p>
     * 根据uid、手机号或客户号查询客户信息
     *
     * @param uid 用户ID
     * @param mobileNo 手机号
     * @param customerNo 客户号
     * @return 客户信息响应对象
     */
    public CustomerInfoRes getCustomerInfo(String uid, String mobileNo, String customerNo) {
        if (StringUtils.isAllBlank(uid, mobileNo, customerNo)) {
            log.debug("get customer info, all params are blank");
            return null;
        }
        OrderInfoQueryByUserReq req = new OrderInfoQueryByUserReq();
        req.setUid(uid);
        req.setPhoneNum(mobileNo);
        req.setCustomerNo(customerNo);
        CustomerInfoRes customerInfoRes = personasFeignClientProxy.find(req);
        log.debug("查询客户信息, 入参 = {}, 返回 = {}", JSON.toJSONString(req), JSON.toJSONString(customerInfoRes));
        return customerInfoRes;
    }


    /**
     * 转换返回结果
     *
     * @param manualDeductionFlows  订单
     * @param manualDeductSubmitBos 汇总
     * @return
     */
    public ManualDeductionHisQueryResp conversionManualDeductionHisQueryResp(List<ManualDeductionFlow> manualDeductionFlows,
                                                                             List<ManualDeductSubmitBo> manualDeductSubmitBos,
                                                                             CustomerInfoRes customerResp) {
        if (customerResp == null) {
            customerResp = Optional.ofNullable(getCustomerInfo(manualDeductSubmitBos.get(0).getUid(), null, null)).orElse(new CustomerInfoRes());
        }
        Map<String, List<ManualDeductionFlow>> deductFlowMap = manualDeductionFlows.stream().collect(Collectors.groupingBy(it -> it.getDeductNo()));

        ManualDeductionHisQueryResp manualDeductionHisQueryResp = new ManualDeductionHisQueryResp();
        List<ManualDeductionHisQueryResp.ManualDeductionQueryBo> manualDeductionQueryBoList = new ArrayList<>();
        for (ManualDeductSubmitBo submitBo : manualDeductSubmitBos) {
            // 汇总
            ManualDeductionHisQueryResp.ManualDeductionQueryBo manualDeductionQueryBo = new ManualDeductionHisQueryResp.ManualDeductionQueryBo();
            manualDeductionQueryBo.setDeductAmount(submitBo.getCusDeductAmount());
            manualDeductionQueryBo.setDeductSucessAmt(submitBo.getDeductSuccessAmt());
            manualDeductionQueryBo.setCreatedBy(submitBo.getCreatedBy());
            manualDeductionQueryBo.setCustomerNo(customerResp.getCustomerNo());
            manualDeductionQueryBo.setUserName(customerResp.getName());
            manualDeductionQueryBo.setMobileNo(workOrderCommonService.desensitization(customerResp.getMobile(), TuominEnum.MOBILE));
            manualDeductionQueryBoList.add(manualDeductionQueryBo);

            // 查询卡号信息
            CardVo card = cardCommonService.getCard(submitBo.getDeductCardId());
            // 订单
            List<ManualDeductionHisQueryResp.OrderInfo> orderInfoList = new ArrayList<>();
            List<ManualDeductionFlow> manualDeductionFlowsList = deductFlowMap.get(submitBo.getDeductNo());
            for (ManualDeductionFlow flow : manualDeductionFlowsList) {
                ManualDeductionHisQueryResp.OrderInfo orderInfo = new ManualDeductionHisQueryResp.OrderInfo();
                BeanUtils.copyProperties(flow, orderInfo);
                orderInfo.setBizSerial(flow.getDeductExecNo());
                orderInfo.setDeductCardNo(AoCardServiceImpl.maskCardNo(card.getCardNo()));
                orderInfo.setDeductCardBank(card.getBankName());
                orderInfo.setBankName(bankName(flow.getBank()));
                orderInfo.setStatusDesc(null);
                orderInfo.setIncomeDate(submitBo.getIncomeDateMap().get(flow.getDeductExecNo()));
                orderInfo.setDeductChannel(getDeductChanelName(submitBo.getDeductChannelMap().get(flow.getDeductExecNo())));
                if (ManualDeductResultEnum.FAILURE.name().equals(orderInfo.getStatus())) {
                    orderInfo.setStatusDesc(flow.getStatusDesc());
                }
                orderInfoList.add(orderInfo);

            }
            orderInfoList.sort(Comparator.comparing(ManualDeductionHisQueryResp.OrderInfo::getCreatedAt).reversed());
            manualDeductionQueryBo.setOrderInfoList(orderInfoList);
        }
        manualDeductionHisQueryResp.setManualDeductionQueryBoList(manualDeductionQueryBoList);
        return manualDeductionHisQueryResp;
    }

    /**
     * 转换返回结果
     *
     * @param manualDeductionFlows  订单
     * @param manualDeductSubmitBos 汇总
     * @return 结果
     */
    public ManualDeductionHisQueryResp conversionManualDeductionHisQueryResp(List<ManualDeductionFlow> manualDeductionFlows,
                                                                             List<ManualDeductSubmitBo> manualDeductSubmitBos) {
        Map<String, List<ManualDeductionFlow>> deductFlowMap = manualDeductionFlows.stream().collect(Collectors.groupingBy(ManualDeductionFlow::getDeductNo));

        ManualDeductionHisQueryResp manualDeductionHisQueryResp = new ManualDeductionHisQueryResp();
        List<ManualDeductionHisQueryResp.ManualDeductionQueryBo> manualDeductionQueryBoList = new ArrayList<>();
        for (ManualDeductSubmitBo submitBo : manualDeductSubmitBos) {

            CustomerInfoRes customerResp = getCustomerInfo(submitBo.getUid(), null, null);
            // 汇总
            ManualDeductionHisQueryResp.ManualDeductionQueryBo manualDeductionQueryBo = new ManualDeductionHisQueryResp.ManualDeductionQueryBo();
            manualDeductionQueryBo.setDeductAmount(submitBo.getCusDeductAmount());
            manualDeductionQueryBo.setDeductSucessAmt(submitBo.getDeductSuccessAmt());
            manualDeductionQueryBo.setCreatedBy(submitBo.getCreatedBy());
            manualDeductionQueryBo.setCustomerNo(customerResp.getCustomerNo());
            manualDeductionQueryBo.setUserName(customerResp.getName());
            manualDeductionQueryBo.setMobileNo(workOrderCommonService.desensitization(customerResp.getMobile(), TuominEnum.MOBILE));
            manualDeductionQueryBo.setDeductType(submitBo.getDeductType());
            manualDeductionQueryBo.setExtraOperator(submitBo.getExtraOperator());
            manualDeductionQueryBoList.add(manualDeductionQueryBo);
            // 订单
            List<ManualDeductionHisQueryResp.OrderInfo> orderInfoList = new ArrayList<>();
            List<ManualDeductionFlow> manualDeductionFlowsList = deductFlowMap.get(submitBo.getDeductNo());
            if (CollectionUtils.isEmpty(manualDeductionFlowsList)){
                continue;
            }
            for (ManualDeductionFlow flow : manualDeductionFlowsList) {
                ManualDeductionHisQueryResp.OrderInfo orderInfo = new ManualDeductionHisQueryResp.OrderInfo();
                BeanUtils.copyProperties(flow, orderInfo);
                orderInfo.setBizSerial(flow.getDeductExecNo());
                // 获取卡信息
                CardVo card = getCardInfo(flow);
                orderInfo.setDeductCardNo(AoCardServiceImpl.maskCardNo(card.getCardNo()));
                orderInfo.setDeductCardBank(card.getBankName());
                orderInfo.setBankName(bankName(flow.getBank()));
                orderInfo.setStatusDesc(null);
                orderInfo.setIncomeDate(submitBo.getIncomeDateMap().get(flow.getDeductExecNo()));
                orderInfo.setDeductChannel(getDeductChanelName(submitBo.getDeductChannelMap().get(flow.getDeductExecNo())));
                if (ManualDeductResultEnum.FAILURE.name().equals(orderInfo.getStatus())) {
                    orderInfo.setStatusDesc(flow.getStatusDesc());
                }
                orderInfoList.add(orderInfo);

            }
            orderInfoList.sort(Comparator.comparing(ManualDeductionHisQueryResp.OrderInfo::getCreatedAt).reversed());
            manualDeductionQueryBo.setOrderInfoList(orderInfoList);
        }
        manualDeductionQueryBoList = manualDeductionQueryBoList.stream().filter(it->CollectionUtils.isNotEmpty(it.getOrderInfoList())).collect(Collectors.toList());
        manualDeductionHisQueryResp.setManualDeductionQueryBoList(manualDeductionQueryBoList);
        return manualDeductionHisQueryResp;
    }

    /**
     * 获取卡信息
     * <p>
     * 根据扣款流水信息查询对应的卡信息
     *
     * @param flow 扣款流水信息
     * @return 卡信息对象
     */
    private CardVo getCardInfo(ManualDeductionFlow flow) {
        String deductExecNo = flow.getDeductExecNo();
        ManualDeductDataRecord manualDeductDataRecord = manualDeductDataRecordManage.queryManualDeductDataRecordByDeductExecNo(deductExecNo);
        // 查询卡号信息
        CardVo card = cardCommonService.getCard(manualDeductDataRecord.getDeductCardId());
        log.debug("uid[{}],deductNo[{}], deductExecNo[{}],获取卡信息[{}]", flow.getUid(), flow.getDeductNo(), deductExecNo, JSON.toJSONString(card));
        return card;
    }

    /**
     * 资金方名称
     *
     * @param bank
     * @return
     */
    public String bankName(String bank) {
        try {
            return BankEnum.valueOf(bank).getBankName();
        } catch (Exception e) {
            return bank;
        }
    }

    /**
     * 查询需要处理的数据-补偿job
     *
     * @param handleStatus
     * @param limit
     * @return
     */
    public List<ManualDeductDataRecord> selectHandleStatus(List<String> handleStatus, int limit) {
        // 时间转化，查询N小时前的数据
        Date date = configs.getManualDeductConfigBo().hourTime();
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        ManualDeductDataRecordExample.Criteria criteria = example.createCriteria();
        criteria.andCreatedAtLessThanOrEqualTo(date);
        criteria.andHandleStatusIn(handleStatus);
        example.setOrderByClause("updated_at asc");
        PageHelper.startPage(1, limit, false);
        return manualDeductDataRecordMapper.selectByExample(example);
    }

    /**
     * 查询需要处理的数据-补偿job
     *
     * @param handleStatus
     * @param limit
     * @return
     */
    public List<ManualDeductDataRecord> selectHandleStatusBySuning(List<String> handleStatus, int limit) {
        //苏宁订单单独查询
        ManualDeductDataRecordExample suningExample = new ManualDeductDataRecordExample();
        suningExample.createCriteria().andHandleStatusIn(handleStatus).andTransferBankEqualTo(SUNING_BANK);
        PageHelper.startPage(1, limit, false);
        return manualDeductDataRecordMapper.selectByExample(suningExample);
    }

    /**
     * 查询RE结果并处理
     * <p>
     * 补偿job调用，查询还款引擎结果并更新扣款状态
     *
     * @param bo 手动扣款数据记录
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void processSelectHandleStatus(ManualDeductDataRecord bo) {
        String deductExecNo = bo.getDeductExecNo();
        log.debug("process RE result, deductExecNo={}", deductExecNo);
        //处理中的调RE,查询接口
        RepayApplyResultResp repayApplyResultResp = repayFeignClientProxy.queryApplyResult(deductExecNo);
        log.debug("query RE result, deductExecNo={}, status={}", deductExecNo,
                repayApplyResultResp != null ? repayApplyResultResp.getStatus() : null);
        if (repayApplyResultResp != null
                && repayApplyResultResp.getStatus().isFinished()) {
            ManualDeductContext manualDeductContext = new ManualDeductContext();
            manualDeductContext.setDeductExecNo(deductExecNo);
            // 更新状态
            boolean isHasUpdate = updateManualDeductResultWithReturn(repayApplyResultResp, deductExecNo);
            log.debug("update deduct status, deductExecNo={}, isUpdated={}", deductExecNo, isHasUpdate);
            // 发送短信
            if (!isHasUpdate) {
                return;
            }
            TradeTypeEnum tradeTypeEnum = TradeTypeEnum.ORDER;
            if (StringUtils.isNotBlank(bo.getTradeType())) {
                tradeTypeEnum = TradeTypeEnum.valueOf(bo.getTradeType());
            }
            sendDeductMsg(bo.getUid(), bo.getSceneCode(), bo.getDeductCardId(), repayApplyResultResp, tradeTypeEnum);
        }
    }


    private int convertIntValue(Integer data) {
        return Objects.isNull(data) ? 0 : data;
    }

    /**
     * 组装ManualDeductionFlowExample的查询条件
     * <p>
     * 根据查询请求构建扣款流水查询条件
     *
     * @param example ManualDeductionFlowExample对象
     * @param manualDeductionHisQueryReq 历史查询请求
     * @param uid 用户ID
     * @param cardId 卡ID
     */
    private void manualDeductionFlowExampleSql(ManualDeductionFlowExample example,
                                               ManualDeductionHisQueryReq manualDeductionHisQueryReq,
                                               String uid,
                                               String cardId) {
        String orderNo = manualDeductionHisQueryReq.getOrderNo();
        List<String> deductStatus = manualDeductionHisQueryReq.getDeductStatus();
        Date deductDateStart = manualDeductionHisQueryReq.getDeductDateStart();
        Date deductDateEnd = manualDeductionHisQueryReq.getDeductDateEnd();

        example.setOrderByClause("created_at desc");
        ManualDeductionFlowExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(orderNo)) {
            criteria.andOrderNoEqualTo(orderNo);
        }
        if (StringUtils.isNotBlank(uid)) {
            criteria.andUidEqualTo(uid);
        }
        // 卡id
        if (StringUtils.isNotBlank(cardId)) {
            criteria.andDeductCardEqualTo(cardId);
        }
        // 扣款状态
        if (CollectionUtils.isNotEmpty(deductStatus)) {
            List<String> status = new ArrayList<>();
            for (String str : deductStatus) {
                // 对页面传入的状态做范围查询的转换
                switch (str) {
                    case cn.caijiajia.accountingoperation.common.constants.Constants.Status.PROCESSING:
                        status.addAll(Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.INIT,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.PRE_LOCK,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.PROCESSING));
                        break;
                    case cn.caijiajia.accountingoperation.common.constants.Constants.Status.SUCCESS:
                        status.addAll(Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.PART_SUCCESS,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.SUCCESS));
                        break;
                    case cn.caijiajia.accountingoperation.common.constants.Constants.Status.FAILURE:
                        status.addAll(Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.FAILURE,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.INIT_ABORT,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.FAILURE_ABORT));
                        break;
                    default:
                        break;
                }
            }
            criteria.andStatusIn(status);
        }
        // 扣款时间
        if (deductDateStart != null) {
            criteria.andCreatedAtGreaterThanOrEqualTo(deductDateStart);
        }
        if (deductDateEnd != null) {
            criteria.andCreatedAtLessThan(deductDateEnd);
        }
    }
    /**
     * 组装ManualDeductionFlowExample的查询条件（Ares版本）
     * <p>
     * 根据Ares查询请求构建扣款流水查询条件
     *
     * @param example ManualDeductionFlowExample对象
     * @param manualDeductionAresHisQueryReq Ares历史查询请求
     * @param uids 用户ID列表
     * @param cardId 卡ID
     * @param deductNos 扣款编号列表
     */
    private void manualDeductionFlowExampleSql(ManualDeductionFlowExample example,
                                               ManualDeductionAresHisQueryReq manualDeductionAresHisQueryReq,
                                               List<String> uids,
                                               String cardId,
                                               List<String> deductNos) {
        String orderNo = manualDeductionAresHisQueryReq.getOrderNo();
        List<String> deductStatus = manualDeductionAresHisQueryReq.getDeductStatus();

        example.setOrderByClause("created_at desc");
        ManualDeductionFlowExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(orderNo)) {
            criteria.andOrderNoEqualTo(orderNo);
        }
        if (CollectionUtils.isNotEmpty(uids)) {
            criteria.andUidIn(uids);
        }
        // 卡id
        if (StringUtils.isNotBlank(cardId)) {
            criteria.andDeductCardEqualTo(cardId);
        }
        if(CollectionUtils.isNotEmpty(deductNos)){
            criteria.andDeductNoIn(deductNos);
        }
        // 扣款状态
        if (CollectionUtils.isNotEmpty(deductStatus)) {
            List<String> status = new ArrayList<>();
            for (String str : deductStatus) {
                // 对页面传入的状态做范围查询的转换
                switch (str) {
                    case cn.caijiajia.accountingoperation.common.constants.Constants.Status.PROCESSING:
                        status.addAll(Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.INIT,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.PRE_LOCK,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.PROCESSING));
                        break;
                    case cn.caijiajia.accountingoperation.common.constants.Constants.Status.SUCCESS:
                        status.addAll(Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.PART_SUCCESS,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.SUCCESS));
                        break;
                    case cn.caijiajia.accountingoperation.common.constants.Constants.Status.FAILURE:
                        status.addAll(Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.FAILURE,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.INIT_ABORT,
                                cn.caijiajia.accountingoperation.common.constants.Constants.Status.FAILURE_ABORT));
                    case cn.caijiajia.accountingoperation.common.constants.Constants.Status.PART_SUCCESS:
                        status.addAll(Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.PART_SUCCESS));
                        break;
                    default:
                        break;
                }
            }
            criteria.andStatusIn(status);
        }
    }

    /**
     * 组装ManualDeductDataRecordExample的查询条件
     * <p>
     * 根据查询请求和扣款流水构建数据记录查询条件
     *
     * @param example2 ManualDeductDataRecordExample对象
     * @param manualDeductionHisQueryReq 历史查询请求
     * @param uid 用户ID
     * @param cardId 卡ID
     * @param manualDeductionFlows 扣款流水列表
     * @return ManualDeductDataRecordExample对象
     */
    private ManualDeductDataRecordExample manualDeductDataRecordExampleSql(ManualDeductDataRecordExample example2,
                                                                           ManualDeductionHisQueryReq manualDeductionHisQueryReq,
                                                                           String uid,
                                                                           String cardId,
                                                                           List<ManualDeductionFlow> manualDeductionFlows) {
        Date deductDateStart = manualDeductionHisQueryReq.getDeductDateStart();
        Date deductDateEnd = manualDeductionHisQueryReq.getDeductDateEnd();
        String operatorId = manualDeductionHisQueryReq.getOperatorId();
        boolean manualDeductionFlowsEmpty = CollectionUtils.isEmpty(manualDeductionFlows);

        example2.setOrderByClause("created_at desc");
        ManualDeductDataRecordExample.Criteria criteria2 = example2.createCriteria();
        if (StringUtils.isNotBlank(uid)) {
            criteria2.andUidEqualTo(uid);
        }
        if (StringUtils.isNotBlank(cardId)) {
            criteria2.andDeductCardIdEqualTo(cardId);
        }
        // 关联查询交易业务流水号
        if (!manualDeductionFlowsEmpty) {
            List<String> collect = manualDeductionFlows.stream().map(ManualDeductionFlow::getDeductExecNo).filter(s -> !Objects.isNull(s)).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(collect)) {
                log.debug("query deduct exec no list is empty");
                return null;
            }
            criteria2.andDeductExecNoIn(collect);
        }
        // 经办人
        if (StringUtils.isNotBlank(operatorId)) {
            criteria2.andCreatedByEqualTo(operatorId);
        }
        // 扣款时间
        if (deductDateStart != null) {
            criteria2.andCreatedAtGreaterThanOrEqualTo(deductDateStart);
        }
        if (deductDateEnd != null) {
            criteria2.andCreatedAtLessThan(deductDateEnd);
        }
        return example2;
    }

    /**
     * 组装ManualDeductDataRecordExample的查询条件（Ares版本）
     * <p>
     * 根据Ares查询请求构建数据记录查询条件
     *
     * @param example2 ManualDeductDataRecordExample对象
     * @param manualDeductionAresHisQueryReq Ares历史查询请求
     * @param uids 用户ID列表
     * @param cardId 卡ID
     * @return ManualDeductDataRecordExample对象
     */
    private ManualDeductDataRecordExample manualDeductDataRecordExampleSql(ManualDeductDataRecordExample example2,
                                                                           ManualDeductionAresHisQueryReq manualDeductionAresHisQueryReq,
                                                                           List<String> uids,
                                                                           String cardId) {
        Date deductDateStart = manualDeductionAresHisQueryReq.getDeductDateStart();
        Date deductDateEnd = manualDeductionAresHisQueryReq.getDeductDateEnd();
        List<String> operatorIdList = manualDeductionAresHisQueryReq.getOperatorIdList();
        List<String> extraOperatorList = manualDeductionAresHisQueryReq.getExtraOperatorList();
        String deductType = manualDeductionAresHisQueryReq.getDeductType();
        example2.setOrderByClause("created_at desc");
        example2.setDistinct(true);
        ManualDeductDataRecordExample.Criteria criteria2 = example2.createCriteria();
        criteria2.andEntranceEqualTo(ManualDeductEntranceEnum.Ares.name());
        if (CollectionUtils.isNotEmpty(uids)) {
            criteria2.andUidIn(uids);
        }
        if (StringUtils.isNotBlank(cardId)) {
            criteria2.andDeductCardIdEqualTo(cardId);
        }
        //扣款类型：人工扣款/批量人工扣款
        if (StringUtils.isNotBlank(deductType)){
            List<String> sceneCodeList = convertSceneCodeV2(deductType);
            Checker.checkAndThrowException(CollectionUtils.isEmpty(sceneCodeList), "扣款类型错误，deductType:" + deductType);
            criteria2.andSceneCodeIn(sceneCodeList);
        }
        // 经办人
        if (CollectionUtils.isNotEmpty(operatorIdList)) {
            criteria2.andCreatedByIn(operatorIdList);
        }
        if (CollectionUtils.isNotEmpty(extraOperatorList)){
            criteria2.andExtraOperatorIn(extraOperatorList);
        }
        // 扣款时间
        if (deductDateStart != null) {
            criteria2.andCreatedAtGreaterThanOrEqualTo(deductDateStart);
        }
        if (deductDateEnd != null) {
            criteria2.andCreatedAtLessThan(deductDateEnd);
        }
        return example2;
    }


    /**
     * 处理甜橙提交流程-数据保存
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void manualDeductSubmitTCJRProcess(ManualDeductContext manualDeductContext,
                                              ManualDeductionSubmitReq submitReq,
                                              String orderNo,
                                              List<String> tcjrSubmitList) {
        String deductExecNo = UUID.randomUUID().toString();

        // 入库汇总表
        saveManualDeductDataRecord(manualDeductContext, submitReq, deductExecNo);

        // 订单数据入库
        saveManualDeductionFlow(manualDeductContext, submitReq, orderNo, deductExecNo);

        // 调用代扣申请
        channelCoreProxy.withHoldApply(orderNo, deductExecNo);

        tcjrSubmitList.add(deductExecNo);
    }

    /**
     * 查询甜橙金融代扣结果
     * <p>
     * 查询甜橙金融代扣结果并更新扣款状态
     *
     * @param record 手动扣款数据记录
     * @param manualDeductionFlow 手动扣款流水
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void queryWithHoldResult(ManualDeductDataRecord record, ManualDeductionFlow manualDeductionFlow) {
        log.debug("query TCJR withhold result, deductExecNo={}, orderNo={}",
                manualDeductionFlow.getDeductExecNo(), manualDeductionFlow.getOrderNo());
        String orderNo = manualDeductionFlow.getOrderNo();
        String bizSerial = manualDeductionFlow.getBizSerial();
        ManualDeductionFlow deductionFlow = new ManualDeductionFlow();
        ManualDeductDataRecord deductDataRecord = new ManualDeductDataRecord();

        // 调用代扣结果查询
        YzfWithHoldResultResp yzfWithHoldResultResp = channelCoreProxy.withHoldResult(orderNo, bizSerial);
        if (Objects.isNull(yzfWithHoldResultResp) ||
                (!RespChannelCoreCode.STATUS_S.getCode().equals(yzfWithHoldResultResp.getResult())
                        && !RespChannelCoreCode.STATUS_F.getCode().equals(yzfWithHoldResultResp.getResult()))) {
            log.debug("withhold result not final, wait for next poll");
            return;
        }
        // 失败场景
        if (RespChannelCoreCode.STATUS_F.getCode().equals(yzfWithHoldResultResp.getResult())) {
            deductionFlow.setStatus(ManualDeductResultEnum.FAILURE.name());
            deductionFlow.setStatusDesc("还款失败：" + yzfWithHoldResultResp.getReasonMsg());
            // 更新数据
            updateTcjr(record, manualDeductionFlow, ManualDeductResultEnum.FAILURE, deductionFlow, deductDataRecord);
            return;
        }
        // 业务处理场景
        List<YzfWithHoldResultResp.RepayDetail> repayDetails = yzfWithHoldResultResp.getRepayDetails();
        List<String> statusList = repayDetails.stream().map(YzfWithHoldResultResp.RepayDetail::getCurrentStatus).distinct().collect(Collectors.toList());
        // 校验状态
        TcCurrentStatusEnum.checkStatus(statusList);
        // 还款状态
        ManualDeductResultEnum manualDeductResultEnum = TcCurrentStatusEnum.conversionRepayStatus(statusList);
        if (ManualDeductResultEnum.FAILURE.name().equals(manualDeductResultEnum.name())) {
            String statusDesc = StringUtils.isNotBlank(yzfWithHoldResultResp.getReasonMsg())
                    ? " 还款失败：" + yzfWithHoldResultResp.getReasonMsg() : "还款失败";
            deductionFlow.setStatusDesc(statusDesc);
        } else {
            // 统计还款成功金额
            int sum = (int) repayDetails.stream()
                    .filter(o -> TcCurrentStatusEnum.REPAY_SUCCESS.matches(o.getCurrentStatus()))
                    .mapToLong(YzfWithHoldResultResp.RepayDetail::getRepayAmount)
                    .sum();
            deductionFlow.setDeductSuccessAmt(sum);
            deductionFlow.setStatusDesc("还款成功");
            deductDataRecord.setDeductSucessAmt(sum);
        }
        deductionFlow.setStatus(manualDeductResultEnum.name());
        // 更新数据
        updateTcjr(record, manualDeductionFlow, manualDeductResultEnum, deductionFlow, deductDataRecord);
    }

    /**
     * 更新数据
     *
     * @param record                 参数
     * @param manualDeductionFlow    参数
     * @param manualDeductResultEnum 要更新的数据
     * @param deductionFlow          要更新的数据
     * @param deductDataRecord       要更新的数据
     */
    private void updateTcjr(ManualDeductDataRecord record,
                            ManualDeductionFlow manualDeductionFlow,
                            ManualDeductResultEnum manualDeductResultEnum,
                            ManualDeductionFlow deductionFlow,
                            ManualDeductDataRecord deductDataRecord) {
        ManualDeductionFlowExample deductionFlowExample = new ManualDeductionFlowExample();
        deductionFlowExample.createCriteria().andIdEqualTo(manualDeductionFlow.getId())
                .andUpdatedAtEqualTo(manualDeductionFlow.getUpdatedAt());
        // 更新订单表状态
        int flag = manualDeductionFlowMapper.updateByExampleSelective(deductionFlow, deductionFlowExample);
        Checker.checkAndThrowException(flag != 1, "更新订单状态失败");

        // 更新汇总表
        deductDataRecord.setHandleStatus(manualDeductResultEnum.name());
        deductDataRecord.setStatusDesc(manualDeductResultEnum.getDesc());
        deductDataRecord.setDeductChanel(Constants.TCJR);
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        example.createCriteria()
                .andIdEqualTo(record.getId())
                .andHandleStatusEqualTo(ManualDeductResultEnum.HANDLING.name());
        int flag2 = manualDeductDataRecordMapper.updateByExampleSelective(deductDataRecord, example);
        Checker.checkAndThrowException(flag2 != 1, "更新汇总表状态失败");
    }


    /**
     * 甜橙-初始化保存, manual_deduction_flow 页面提交的订单数据
     *
     * @param submitReq    页面请求数据对象
     * @param deductExecNo
     */
    private void saveManualDeductionFlow(ManualDeductContext manualDeductContext,
                                         ManualDeductionSubmitReq submitReq,
                                         String order,
                                         String deductExecNo) {
        ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
        manualDeductionFlow.setBizSerial(deductExecNo);
        manualDeductionFlow.setUid(submitReq.getUid());
        manualDeductionFlow.setOrderNo(order);
        manualDeductionFlow.setDeductAmount(submitReq.getDeductAmount());
        manualDeductionFlow.setDeductCard(submitReq.getDeductCardId());
        manualDeductionFlow.setStatus(cn.caijiajia.accountingoperation.common.constants.Constants.Status.PROCESSING);
        manualDeductionFlow.setStatusDesc("当前人工扣款请求已提交至 channelcore");
        manualDeductionFlow.setDeductDetail(StringUtils.left(JSON.toJSONString(submitReq), AccountingoperationConstants.MANUAL_DEDUCT_DETAIL_MAX_SIZE));
        manualDeductionFlow.setCreatedBy(submitReq.getOperator());
        manualDeductionFlow.setDeductExecNo(deductExecNo);
        manualDeductionFlow.setDeductNo(manualDeductContext.getDeductNo());
        manualDeductionFlow.setBatchNo(manualDeductContext.getBatchNo());
        manualDeductionFlowMapper.insertSelective(manualDeductionFlow);
    }

    /**
     * 甜橙-初始化保存, manual_deduct_data_record
     */
    private void saveManualDeductDataRecord(ManualDeductContext manualDeductContext,
                                            ManualDeductionSubmitReq submitReq,
                                            String deductExecNo) {
        ManualDeductDataRecord record = new ManualDeductDataRecord();
        ManualDeductResultEnum handling = ManualDeductResultEnum.HANDLING;
        Integer deductAmount = submitReq.getDeductAmount();
        record.setBizserial(manualDeductContext.getBizserial());
        record.setDeductNo(manualDeductContext.getDeductNo());
        record.setDeductExecNo(deductExecNo);
        record.setUid(submitReq.getUid());
        record.setCusDeductAmount(deductAmount);
        record.setDeductAmount(deductAmount);
        record.setSceneCode(manualDeductContext.getSceneCode());
        record.setDeductQueryType(submitReq.getDeductTag());
        record.setDeductCardId(submitReq.getDeductCardId());
        record.setHandleStatus(handling.name());
        record.setStatusDesc(handling.getDesc());
        record.setDeductChanel(Constants.TCJR);
        record.setCreatedBy(submitReq.getOperator());
        record.setBatchNo(manualDeductContext.getBatchNo());
        record.setOrderInfo(JSON.toJSONString(submitReq.getTrailOrderInfoList()));
        manualDeductDataRecordMapper.insertSelective(record);
    }

    /**
     * 查询ManualDeductionFlow数据
     * <p>
     * 根据扣款执行编号查询待处理状态的扣款流水
     *
     * @param bo 手动扣款数据记录
     * @return 扣款流水列表
     */
    public List<ManualDeductionFlow> queryManualDeductionFlow(ManualDeductDataRecord bo) {
        String deductExecNo = bo.getDeductExecNo();
        // 待处理状态
        List<String> statusList = Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.INIT,
                cn.caijiajia.accountingoperation.common.constants.Constants.Status.PRE_LOCK,
                cn.caijiajia.accountingoperation.common.constants.Constants.Status.PROCESSING);
        ManualDeductionFlowExample deductionFlowExample = new ManualDeductionFlowExample();
        deductionFlowExample.createCriteria().andDeductExecNoEqualTo(deductExecNo).
                andStatusIn(statusList);
        return manualDeductionFlowMapper.selectByExample(deductionFlowExample);
    }



    private List<ManualDeductBatch> convertManualDeductBatch(ManualDeductionBatchReq manualDeductionBatchReq) {
        return manualDeductionBatchReq.getOrderNoList().stream().distinct().map(item -> {
            ManualDeductBatch manualDeductBatch = new ManualDeductBatch();
            manualDeductBatch.setBatchNo(manualDeductionBatchReq.getBizSerial());
            manualDeductBatch.setOrderNo(item);
            manualDeductBatch.setHandleStatus(BatchDeductSubmitStatusEnum.U.name());
            manualDeductBatch.setStatusDesc(BatchDeductSubmitStatusEnum.U.getDesc());
            manualDeductBatch.setOperatorId(manualDeductionBatchReq.getOperatorId());
            manualDeductBatch.setExtraOperator(manualDeductionBatchReq.getExtraOperator());
            manualDeductBatch.setBizDate(new Date());
            return manualDeductBatch;
        }).collect(Collectors.toList());

    }

    public StageOrdersResp queryOrderInfo(String uid, List<String> orderNoList) {
        StageOrdersReq stageOrdersReq = new StageOrdersReq();
        stageOrdersReq.setIncludePlan(true);
        stageOrdersReq.setOrderNo(orderNoList);
        stageOrdersReq.setUid(uid);
        return loanRpcService.getOrdersInfo(stageOrdersReq);
    }

    public ManualDeductResultEnum convertDeductResult(RepayStatus status) {
        ManualDeductResultEnum manualDeductResultEnum = null;
        switch (status) {
            case INIT_ABORT:
            case FAILURE:
                manualDeductResultEnum = ManualDeductResultEnum.FAILURE;
                break;

            case PART_SUCCESS:
                manualDeductResultEnum = ManualDeductResultEnum.PART_SUCCESS;
                break;
            case SUCCESS:
                manualDeductResultEnum = ManualDeductResultEnum.SUCCESS;
                break;
            default:
                manualDeductResultEnum = ManualDeductResultEnum.HANDLING;
                break;
        }
        return manualDeductResultEnum;

    }

    /**
     * 转换渠道名称
     *
     * @param channel
     * @return
     */
    public String convertChannelName(String channel) {
        List<ChannelBankOptionResp.ChannelOption> channelOptionList = getChannelOption();
        Optional<ChannelBankOptionResp.ChannelOption> first = channelOptionList.stream().filter(channelOption -> channelOption.getValue().equals(channel)).findFirst();
        if (first.isPresent()) {
            return first.get().getName();
        }
        return HNB_NAME;
    }

    /**
     * 获取扣款通道名称
     *
     * @param code
     * @return
     */
    private static String getDeductChanelName(String code) {
        if (StringUtils.isBlank(code)) {
            return code;
        }
        // 甜橙写死
        if (Constants.TCJR.equals(code)) {
            return Constants.TCJR_NAME;
        }
        List<ThirdPartyChannel> thirdPartyChannels = Arrays.asList(ThirdPartyChannel.values());
        Optional<ThirdPartyChannel> first = thirdPartyChannels.stream()
                .filter(thirdPartyChannel -> thirdPartyChannel.name().equals(code))
                .findFirst();
        if (first.isPresent()) {
            return first.get().getCaption();
        }
        return code;
    }



    private boolean judgeGrayConfig(List<String> configList, String index) {
        if (CollectionUtils.isNotEmpty(configList)) {
            for (String config : configList) {
                if (index.startsWith(config)) {
                    return true;
                }
            }
            return false;
        } else {
            return true;
        }
    }

    private List<ManualDeductSubmitBo> convertManualDeductSubmitBo(List<ManualDeductDataRecord> manualDeductDataRecords) {
        List<ManualDeductSubmitBo> manualDeductSubmitBos = new ArrayList<>();
        if (CollectionUtils.isEmpty(manualDeductDataRecords)) {
            return manualDeductSubmitBos;
        }
        Map<String, List<ManualDeductDataRecord>> listMap = manualDeductDataRecords.stream().collect(Collectors.groupingBy(it -> it.getDeductNo()));

        listMap.forEach((k, v) -> {
            ManualDeductDataRecord baserecord = v.get(0);
            ManualDeductSubmitBo submitBo = new ManualDeductSubmitBo();
            List<String> deductExcNos = v.stream().map(ManualDeductDataRecord::getDeductExecNo).collect(Collectors.toList());
            List<Integer> deductSuccessAmts = v.stream().map(ManualDeductDataRecord::getDeductSucessAmt).collect(Collectors.toList());
            Date firstDeductDate = v.stream().filter(o -> o.getCreatedAt() != null).map(ManualDeductDataRecord::getCreatedAt).distinct().min((e1, e2) -> e1.compareTo(e2)).get();
            Map<String, String> deductChannelMap = v.stream().filter(o -> !StringUtils.isBlank(o.getDeductChanel())).collect(Collectors.toMap(ManualDeductDataRecord::getDeductExecNo, ManualDeductDataRecord::getDeductChanel, (key1, key2) -> key2));
            Map<String, Date> incomeDateMap = v.stream().filter(o -> o.getIncomeDate() != null).collect(Collectors.toMap(ManualDeductDataRecord::getDeductExecNo, ManualDeductDataRecord::getIncomeDate, (key1, key2) -> key2));
            submitBo.setDeductNo(k);
            submitBo.setDeductExecNos(deductExcNos);
            submitBo.setUid(baserecord.getUid());
            submitBo.setCusDeductAmount(baserecord.getCusDeductAmount());
            submitBo.setDeductSuccessAmt(sumAmt(deductSuccessAmts));
            submitBo.setSceneCode(baserecord.getSceneCode());
            submitBo.setDeductQueryType(baserecord.getDeductQueryType());
            submitBo.setDeductCardId(baserecord.getDeductCardId());
            submitBo.setBatchNo(baserecord.getDeductNo());
            submitBo.setCreatedBy(baserecord.getCreatedBy());
            submitBo.setCreatedAt(firstDeductDate);
            submitBo.setDeductType(submitBo.convertDeductType());
            submitBo.setExtraOperator(baserecord.getExtraOperator());
            submitBo.setIncomeDateMap(incomeDateMap);
            submitBo.setDeductChannelMap(deductChannelMap);
            manualDeductSubmitBos.add(submitBo);

        });
        manualDeductSubmitBos.sort(Comparator.comparing(ManualDeductSubmitBo::getCreatedAt).reversed());
        return manualDeductSubmitBos;

    }

    private List<ManualDeductSubmitBo> convertManualDeductSubmitBoV2(List<ManualDeductDataRecord> manualDeductDataRecords) {
        List<ManualDeductSubmitBo> manualDeductSubmitBos = new ArrayList<>();
        if (CollectionUtils.isEmpty(manualDeductDataRecords)) {
            return manualDeductSubmitBos;
        }
        Map<String, List<ManualDeductDataRecord>> listMap = manualDeductDataRecords.stream().collect(Collectors.groupingBy(ManualDeductDataRecord::getDeductNo));

        listMap.forEach((k, v) -> {
            ManualDeductDataRecord baserecord = v.get(0);
            ManualDeductSubmitBo submitBo = new ManualDeductSubmitBo();
            List<String> deductExcNos = v.stream().map(ManualDeductDataRecord::getDeductExecNo).collect(Collectors.toList());
            List<Integer> deductSuccessAmts = v.stream().map(ManualDeductDataRecord::getDeductSucessAmt).collect(Collectors.toList());
            Integer cusDeductAmount = getCusDeductAmount(baserecord, v);
            Date firstDeductDate = v.stream().filter(o -> o.getCreatedAt() != null).map(ManualDeductDataRecord::getCreatedAt).distinct().min(Date::compareTo).get();
            Map<String, String> deductChannelMap = v.stream().filter(o -> !StringUtils.isBlank(o.getDeductChanel())).collect(Collectors.toMap(ManualDeductDataRecord::getDeductExecNo, ManualDeductDataRecord::getDeductChanel, (key1, key2) -> key2));
            Map<String, Date> incomeDateMap = v.stream().filter(o -> o.getIncomeDate() != null).collect(Collectors.toMap(ManualDeductDataRecord::getDeductExecNo, ManualDeductDataRecord::getIncomeDate, (key1, key2) -> key2));
            submitBo.setDeductNo(k);
            submitBo.setDeductExecNos(deductExcNos);
            submitBo.setUid(baserecord.getUid());
            submitBo.setCusDeductAmount(cusDeductAmount);
            submitBo.setDeductSuccessAmt(sumAmt(deductSuccessAmts));
            submitBo.setSceneCode(baserecord.getSceneCode());
            submitBo.setDeductQueryType(baserecord.getDeductQueryType());
            submitBo.setDeductCardId(baserecord.getDeductCardId());
            submitBo.setBatchNo(baserecord.getDeductNo());
            submitBo.setCreatedBy(baserecord.getCreatedBy());
            submitBo.setCreatedAt(firstDeductDate);
            submitBo.setDeductType(submitBo.convertDeductType());
            submitBo.setExtraOperator(baserecord.getExtraOperator());
            submitBo.setIncomeDateMap(incomeDateMap);
            submitBo.setDeductChannelMap(deductChannelMap);
            manualDeductSubmitBos.add(submitBo);

        });
        manualDeductSubmitBos.sort(Comparator.comparing(ManualDeductSubmitBo::getCreatedAt).reversed());
        return manualDeductSubmitBos;

    }

    /**
     * 如果任务表中有数据以任务表中的为主，否则将record中的数据为准
     * <p>
     * 获取客户扣款金额，优先从任务表获取
     *
     * @param baserecord 基础记录
     * @param manualDeductDataRecordList 扣款记录列表
     * @return 客户扣款金额
     */
    private Integer getCusDeductAmount(ManualDeductDataRecord baserecord, List<ManualDeductDataRecord> manualDeductDataRecordList) {
        List<Integer> cusDeductAmounts = manualDeductDataRecordList.stream().map(ManualDeductDataRecord::getCusDeductAmount).collect(Collectors.toList());
        Integer cusDeductAmount = sumAmt(cusDeductAmounts);
        List<ManualDeductTaskWithBLOBs> manualDeductTaskWithBLOBs = manualDeductTaskRepository.getManualDeductTaskWithBLOBs(null, baserecord.getDeductNo(), null);
        if (CollectionUtils.isNotEmpty(manualDeductTaskWithBLOBs)) {
            cusDeductAmount = manualDeductTaskWithBLOBs.get(0).getDeductAmount();
        }
        log.debug("get cus deduct amount, deductNo={}, amount={}", baserecord.getDeductNo(), cusDeductAmount);
        return cusDeductAmount;

    }

    private Integer sumAmt(List<Integer> deductSuccessAmts) {
        if (CollectionUtils.isEmpty(deductSuccessAmts)) {
            return Integer.valueOf(0);
        }
        return deductSuccessAmts.stream().mapToInt(IntegerUtil::valueof).sum();

    }

    /**
     * 前端提示信息处理
     * <p>
     * 从错误信息中提取message字段并进行特殊处理
     *
     * @param errorMsg 错误信息
     * @return 处理后的提示信息
     */
    public static String standardErrorMsg(String errorMsg) {
        if (StringUtils.isBlank(errorMsg)) {
            return errorMsg;
        }
        try {
            String oldErrorMsg = errorMsg;
            errorMsg = StringUtils.substringBetween(errorMsg, "\"message\":\"", "\",\"requestApi\"");
            if (StringUtils.isBlank(errorMsg)) {
                errorMsg = oldErrorMsg;
            }
            // 异常原因长度大于50，说明下游系统抛出的异常不是常规的，还需要做特殊处理
            if (errorMsg.length() > 50) {
                log.debug("error msg length > 50, special handling");
                String replace = errorMsg.replace("\\", "");
                boolean fundcorea = replace.contains("fundcore");
                log.debug("contains fundcore: {}", fundcorea);
                if (fundcorea) {
                    errorMsg = "资方试算异常";
                }
            }
        } catch (Exception e) {
            log.warn("parse error msg failed", e);
        }
        return errorMsg.replace("业务流执行process用户主动设置状态为ERROR，原因：", "");

    }


    /**
     * 前端提示信息处理
     *
     * @param errorMsg 错误信息
     * @return 提示信息
     */
    public static String standardErrorMsg2(String errorMsg) {
        if (StringUtils.isBlank(errorMsg)) {
            return errorMsg;
        }
        try {
            String oldErrorMsg = errorMsg;
            errorMsg = StringUtils.substringBetween(errorMsg, "\"message\":\"", "\",\"requestApi\"");
            if (StringUtils.isBlank(errorMsg)) {
                errorMsg = oldErrorMsg;
            }
        } catch (Exception e) {
            log.warn("返回结果解析异常：", e);
        }
        return errorMsg.replace("业务流执行process用户主动设置状态为ERROR，原因：", "");

    }

    /**
     * 人工扣款试算公用转换请求体
     *
     * @param manualDeductContext
     * @return
     */
    public TrailCommonReq convertTrailCommonReq(ManualDeductContext manualDeductContext) {
        TrailCommonReq trailCommonReq = new TrailCommonReq();
        trailCommonReq.setRequestOrderInfoList(manualDeductContext.getRequestOrderInfoList());
        trailCommonReq.setUid(manualDeductContext.getUid());
        trailCommonReq.setTrailDate(manualDeductContext.getTrailDate());
        trailCommonReq.setPlanInfoMap(manualDeductContext.getPlanInfoMap());
        trailCommonReq.setOrdersInfoMap(manualDeductContext.getOrdersInfoMap());
        return trailCommonReq;
    }

    /**
     * 获取所有卡（取交集）
     * <p>
     * 从多个订单支持的卡列表中取交集，返回所有订单都支持的卡
     *
     * @param orderSupportCardMap 订单支持的卡映射
     * @return 所有订单都支持的卡列表
     */
    public List<CardBo> retainListAll(Map<String, List<CardBo>> orderSupportCardMap) {
        List<CardBo> finalList = new ArrayList<>();
        int n = 0;
        for (Map.Entry<String, List<CardBo>> entry : orderSupportCardMap.entrySet()) {
            List<CardBo> v = entry.getValue();
            if (n < 1) {
                finalList = v;
            }
            finalList = retainList(finalList, v);
            n++;
        }
        return finalList;
    }

    private List<CardBo> retainList(List<CardBo> preCardList, List<CardBo> postCardList) {
        if (CollectionUtils.isEmpty(preCardList) || CollectionUtils.isEmpty(postCardList)) {
            log.debug("card list is empty, cannot retain");
            return null;
        }
        return preCardList.stream()
                .filter(os -> postCardList.stream()                    // filter
                        .anyMatch(ns ->                                  // compare both
                                os.getCardId().equals(ns.getCardId())))
                .collect(Collectors.toList());

    }


    /**
     * 操作人员所属组
     *
     * @return
     */
    public String getUserOrg(ReqTypeEnum reqTypeEnum) {
        String operatorUid = ParameterThreadLocal.getUid();
        try {
            Org department = innerssoVoFeignClientProxy.getUserDepartment(operatorUid);
            log.debug("get user department, operatorUid={}, department={}", operatorUid, department);
            if (department != null) {
                String pathLabel = department.getPathLabel();
                switch (reqTypeEnum) {
                    case CHARGE_UP:
                        // 挂帐列表查询场景，只需要过返回运营或其它
                        log.debug("charge up scenario");
                        return convertChargeUpOperatorGroup(pathLabel);
                    default:
                        log.debug("default scenario");
                        return convertOperatorGroup(pathLabel);
                }
            }
        } catch (Exception e) {
            log.warn("get user department failed, operatorUid={}", operatorUid, e);
        }

        return OperatorGroupEnum.other.name();
    }

    /**
     * 获取操作人员所属组（V2版本）
     * <p>
     * 根据操作人员UID查询其所属部门，并根据请求类型转换为对应的操作组
     *
     * @param reqTypeEnum 请求类型
     * @param operatorUid 操作人员uid
     * @return 操作人员所属组
     */
    public String getUserOrgV2(ReqTypeEnum reqTypeEnum, String operatorUid) {
        try {
            Org department = innerssoVoFeignClientProxy.getUserDepartment(operatorUid);
            log.debug("get user department, operatorUid={}, department={}", operatorUid, department);
            if (department != null) {
                String pathLabel = department.getPathLabel();
                switch (reqTypeEnum) {
                    case CHARGE_UP:
                        // 挂帐列表查询场景，只需要过返回运营或其它
                        log.debug("charge up scenario");
                        return convertChargeUpOperatorGroup(pathLabel);
                    case REFUND:
                        log.debug("refund scenario");
                        return convertRefundOperatorGroup(pathLabel);
                    default:
                        log.debug("default scenario");
                        return convertOperatorGroup(pathLabel);
                }
            }
        } catch (Exception e) {
            log.warn("get user department failed, operatorUid={}", operatorUid, e);
        }
        return OperatorGroupEnum.other.name();
    }

    /**
     * 根据操作人账号获取操作人员所属组（V2版本）
     * <p>
     * 根据操作人账号查询其所属部门，并根据请求类型转换为对应的操作组
     *
     * @param reqTypeEnum 请求类型
     * @param operator 操作人账号
     * @return 操作人员所属组
     */
    public String getUserOrgV2byOperator(ReqTypeEnum reqTypeEnum, String operator) {
        try {
            Org department = innerssoVoFeignClientProxy.getUserOrgByUserName(operator);
            log.debug("get user org by operator, operator={}, department={}", operator, department);
            if (department != null) {
                String pathLabel = department.getPathLabel();
                switch (reqTypeEnum) {
                    case CHARGE_UP:
                        // 挂帐列表查询场景，只需要过返回运营或其它
                        log.debug("charge up scenario");
                        return convertChargeUpOperatorGroup(pathLabel);
                    case REFUND:
                        log.debug("refund scenario");
                        return convertRefundOperatorGroup(pathLabel);
                    default:
                        log.debug("default scenario");
                        return convertOperatorGroup(pathLabel);
                }
            }
        } catch (Exception e) {
            log.warn("get user org by operator failed, operator={}", operator, e);
        }
        return OperatorGroupEnum.other.name();
    }

    /**
     * 部门枚举转换
     * <p>
     * 根据部门路径标签匹配对应的操作组（客服或催收）
     *
     * @param pathLabel 部门路径，例如："数禾科技 / 上海总部 / 资产管理中心 / 贷后管理部 / 内催业务组 / 郑州催收组"
     * @return 操作组名称
     */
    public String convertOperatorGroup(String pathLabel) {
        List<OperatorGroupConfigBo> groups = configs.getOperatorGroup();
        for (OperatorGroupConfigBo group : groups) {
            if(OperatorGroupEnum.customer.name().equals(group.getGroup()) || OperatorGroupEnum.collection.name().equals(group.getGroup())) {
                boolean isMatch = group.getDepartmentName().stream().anyMatch(path->pathLabel.contains(path));
                if(isMatch) {
                    return group.getGroup();
                }
            }
        }
        return OperatorGroupEnum.other.name();
    }

    /**
     * 部门枚举转换（退款场景）
     * <p>
     * 根据部门路径标签匹配对应的操作组
     *
     * @param pathLabel 部门路径
     * @return 操作组名称
     */
    private String convertRefundOperatorGroup(String pathLabel) {
        List<OperatorGroupConfigBo> groups = configs.getOperatorGroup();
        for (OperatorGroupConfigBo group : groups) {
            boolean isMatch = group.getDepartmentName().stream().anyMatch(path->pathLabel.contains(path));
            if(isMatch) {
                return group.getGroup();
            }
        }
        return OperatorGroupEnum.other.name();
    }


    /**
     * 部门枚举转换（适用挂帐列表）
     * <p>
     * 根据部门路径标签匹配运营组
     *
     * @param pathLabel 部门路径，例如："数禾科技 / 上海总部 / 运营管理部 / 数据报表组"
     * @return 操作组名称
     */
    private String convertChargeUpOperatorGroup(String pathLabel) {
        List<OperatorGroupConfigBo> groups = configs.getOperatorGroup();
        for (OperatorGroupConfigBo group : groups) {
            if(OperatorGroupEnum.operate.name().equals(group.getGroup())) {
                boolean isMatch = group.getDepartmentName().stream().anyMatch(path->pathLabel.contains(path));
                if(isMatch) {
                    return group.getGroup();
                }
            }
        }
        return OperatorGroupEnum.other.name();
    }


    /**
     * 场景码转换
     * <p>
     * 将用户请求标识转换为场景码
     *
     * @param isUserRequest 用户请求标识（Y-用户请求，N-非用户请求，B-批量）
     * @return 场景码
     */
    public static String convertSceneCode(String isUserRequest) {
        if (Indicator.Y.name().equals(isUserRequest)) {
            return SceneCodeEnum.usr_mdt.name();
        } else if (Indicator.N.name().equals(isUserRequest)) {
            return SceneCodeEnum.not_usr_mdt.name();
        } else if (Indicator.B.name().equals(isUserRequest)) {
            return SceneCodeEnum.bth_mdt.name();
        }
        return null;
    }

    /**
     * 场景码转换（V2版本）
     * <p>
     * 根据扣款类型转换为对应的场景码列表
     *
     * @param deductType 扣款类型
     * @return 场景码列表
     */
    private List<String> convertSceneCodeV2(String deductType){
        if (ManualDeductTypeEnum.MANUAL_DEDUCT.name().equals(deductType)){
            return Arrays.asList(SceneCodeEnum.not_usr_mdt.name(), SceneCodeEnum.usr_mdt.name());
        }else if(ManualDeductTypeEnum.BATCH_MANUAL_DEDUCT.name().equals(deductType)){
            return Collections.singletonList(SceneCodeEnum.bth_mdt.name());
        }else{
            return Collections.emptyList();
        }
    }

    /**
     * 场景码转换为用户请求标识
     * <p>
     * 将场景码转换为用户请求标识
     *
     * @param sceneCode 场景码
     * @return 用户请求标识（Y-用户请求，N-非用户请求，B-批量）
     */
    public static String convertIsCustomerRequired(String sceneCode){
        if (SceneCodeEnum.usr_mdt.name().equals(sceneCode)){
            return Indicator.Y.name();
        }else if(SceneCodeEnum.not_usr_mdt.name().equals(sceneCode)){
            return Indicator.N.name();
        }else if(SceneCodeEnum.bth_mdt.name().equals(sceneCode)){
            return Indicator.B.name();
        }
        return null;
    }

    /**
     * 缓存扣款卡次数
     * <p>
     * 将扣款卡次数缓存1天
     *
     * @param key 缓存键
     * @param finalDeductNum 扣款次数
     */
    public void setDeductCardNum(String key, String finalDeductNum) {
        cacheService.set(key, finalDeductNum, 1, TimeUnit.DAYS);
    }

    /**
     * 获取当前用户当天的Ares扣款次数
     * <p>
     * 查询用户当天的扣款记录，统计不同扣款编号的数量
     *
     * @param uid 用户ID
     * @return 扣款次数
     */
    public int manualDeductAresNum(String uid){
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        example.createCriteria().andUidEqualTo(uid).andCreatedAtBetween(DateUtil.getStartOfToday(), DateUtil.getEndOfToday());

        List<ManualDeductDataRecord> deductDataRecords = manualDeductDataRecordMapper.selectByExample(example);
        List<String> deductNos = deductDataRecords.stream().map(ManualDeductDataRecord::getDeductNo).distinct().collect(Collectors.toList());
        return deductNos.size();
    }

    /**
     * 获取操作人所在部门人工扣款最小金额
     * 如果账务车间未配置,默认1000分（10元）
     *
     * 查询逻辑：
     * 1. 校验操作人参数
     * 2. 查询账务车间通用规则配置
     * 3. 获取操作人所属部门
     * 4. 匹配部门对应的最小扣款金额配置
     * 5. 如果任何步骤失败或未配置，返回默认值
     *
     * @param operator 操作人账号
     * @return 人工扣款最小金额，单位：分，默认1000
     */
    public Integer getManualDeductAmount(String operator) {
        if (StringUtils.isBlank(operator)) {
            return Constants.MANUAL_DEDUCT_MIN_AMOUNT;
        }
        CommonRuleElementObject commonRule = accountBillWorkShopService.queryCommonRule();
        if (commonRule == null || CollectionUtils.isEmpty(commonRule.getManualDeductAmounts())) {
            return Constants.MANUAL_DEDUCT_MIN_AMOUNT;
        }
        String name = this.getUserOrg(operator, null, ReqTypeEnum.MANUAL_DEDUCT);
        final CommonRuleElementObject.ManualDeductAmount manualDeductAmount = commonRule.getManualDeductAmounts().stream()
                .filter(e -> name.equals(e.getKey()))
                .findFirst()
                .orElse(null);
        if (manualDeductAmount == null || manualDeductAmount.getMinDeductAmount() == null) {
                log.info("operator {} department {} has no amount limit config, use default: {}",
                        operator, name, Constants.MANUAL_DEDUCT_MIN_AMOUNT);
            return Constants.MANUAL_DEDUCT_MIN_AMOUNT;
        }
        return manualDeductAmount.getMinDeductAmount();
    }

    /**
     * 扣款时间段检验
     * <p>
     * 检查当前时间是否在允许的扣款时间段内
     *
     * @param operator 操作人账号
     */
    public void checkManualDeductTime (String operator) {
        if (configs.getCheckManualDeductTimeSwitch()) {
            CommonRuleElementObject commonRule = accountBillWorkShopService.queryCommonRule();
            if (Objects.isNull(commonRule) || CollectionUtils.isEmpty(commonRule.getManualDeductTimes()))
                return;
            // 部门名称
            String name = manualDeductCommonService.getUserOrg(operator, null, ReqTypeEnum.MANUAL_DEDUCT);
            List<CommonRuleElementObject.ManualDeductTime> manualDeductTimes = commonRule.getManualDeductTimes().stream().filter(e -> name.equals(e.getKey())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(manualDeductTimes)) {
                log.debug("department {} has no deduct time config", name);
                return;
            }
            boolean flag = manualDeductTimes.stream().anyMatch(e->this.belongCalendar(e.getStartTime(),e.getEndTime()));
            Checker.checkAndThrowException(!flag, "当前非可扣款时间段");
            log.debug("deduct time check passed");
        }
    }

    /**
     * 获取用户所属组
     * <p>
     * 根据操作人账号或UID获取用户所属组
     *
     * @param operator 操作人账号
     * @param operatorUid 操作人UID
     * @param reqTypeEnum 请求类型
     * @return 用户所属组
     */
    private String getUserOrg(String operator, String operatorUid, ReqTypeEnum reqTypeEnum) {
        if (StringUtils.isNotBlank(operatorUid)) {
            return getUserOrgV2(reqTypeEnum, operatorUid);
        }
        if (StringUtils.isNotBlank(operator)) {
            return getUserOrgV2byOperator(reqTypeEnum, operator);
        }
        return getUserOrg(reqTypeEnum);
    }

    /**
     * 判断当前时间是否在指定时间段内
     * <p>
     * 检查当前时间是否在开始时间和结束时间之间
     *
     * @param startStr 开始时间（格式：HH:mm）
     * @param endStr 结束时间（格式：HH:mm）
     * @return true-在时间段内，false-不在时间段内
     */
    public boolean belongCalendar(String startStr, String endStr) {
        Checker.checkAndThrowException(StringUtils.isAnyBlank(startStr, endStr), "扣款时间格式错误");
        SimpleDateFormat df = new SimpleDateFormat(TIME_HOUR_MINUTES_FORMAT);// 设置日期格式
        Date now = null;
        Date beginTime = null;
        Date endTime = null;
        try {
            now = df.parse(df.format(new Date()));
            beginTime = df.parse(startStr);
            endTime = df.parse(endStr);
        }
        catch (Exception ex) {
            log.warn("manual deduct time error: {}", ex.getMessage());
            throw new CjjClientException(12001,"扣款时间格式异常");
        }
        Calendar date = Calendar.getInstance();
        date.setTime(now);
        Calendar begin = Calendar.getInstance();
        begin.setTime(beginTime);
        Calendar end = Calendar.getInstance();
        end.setTime(endTime);
        if ((date.after(begin) || date.equals(begin)) && date.before(end)) {
            return true;
        }
        else {
            return false;
        }
    }

    /**
     * 获取订单试算结果
     * <p>
     * 根据订单金额和部分还款配置，计算订单的扣款金额和分期列表
     *
     * @param orderAmount 订单金额
     * @param canPartDeduct 是否支持分期部分还款
     * @param orderInfoList 订单信息列表
     * @return 订单试算结果
     */
    public OrderTrialItem convertOrderTrialItem(int orderAmount, String canPartDeduct, List<ManualDeductionTrailResp.OrderInfo> orderInfoList) {
        ManualDeductionTrailResp.OrderInfo orderInfo = orderInfoList.get(0);
        List<TrailOrderInfo> trailOrderInfoList = new ArrayList<>();
        //订单扣款金额
        int deductAmount = 0;
        //分期升序
        orderInfo.getPlanInfoList().sort(Comparator.comparing(ManualDeductionTrailResp.PlanInfo::getStagePlanNo));
        for (ManualDeductionTrailResp.PlanInfo planInfo : orderInfo.getPlanInfoList()) {
            if (orderAmount <= 0){
                break;
            }
            //当分配金额小于分期剩余未还时，需读取资金配置中心是否支持逾期后部分还款配置，若支持则可分配，若不支持则顺延至下一笔订单
            if (planInfo.getTotalLeftAmount() > orderAmount && Constants.N.equals(canPartDeduct)){
                break;
            }else if (planInfo.getTotalLeftAmount() > orderAmount && Constants.Y.equals(canPartDeduct)){
                deductAmount += orderAmount;
                orderAmount = 0;
            }else {
                deductAmount += planInfo.getTotalLeftAmount();
                orderAmount -= planInfo.getTotalLeftAmount();
            }
            TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
            trailOrderInfo.setOrderNo(orderInfo.getOrderNo());
            trailOrderInfo.setStagePlanNo(planInfo.getStagePlanNo());
            trailOrderInfoList.add(trailOrderInfo);
        }
        OrderTrialItem orderTrialItem = new OrderTrialItem();
        orderTrialItem.setOrderNo(orderInfo.getOrderNo());
        orderTrialItem.setDeductAmount(deductAmount);
        orderTrialItem.setTrailOrderInfoList(trailOrderInfoList);
        return orderTrialItem;
    }

    /**
     * 保存失败扣款信息
     * <p>
     * 当扣款提交失败时，保存失败记录到数据库
     *
     * @param manualDeductContext 扣款上下文
     * @param message 错误信息
     */
    public void saveFailManualDeductSubmitInfo(ManualDeductContext manualDeductContext, String message) {
        log.debug("save fail manual deduct info, uid={}, deductNo={}, deductExecNo={}, message={}",
                manualDeductContext.getUid(), manualDeductContext.getDeductNo(), manualDeductContext.getDeductExecNo(), message);
        // 获取资方
        List<String> orderList = manualDeductContext.getRepayApplySubmitReq().getStagePlanItemList().stream().map(RepayApplySubmitReq.StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoMap();
        List<String> bankList = orderList.stream().map(orderNo -> {
            OrdersInfo ordersInfo = ordersInfoMap.get(orderNo);
            if (Objects.nonNull(ordersInfo)) {
                return ordersInfo.getBank();
            }
            return null;
        }).collect(Collectors.toList());
        log.debug("save fail bank info, uid={}, deductNo={}, deductExecNo={}, bankList={}",
                manualDeductContext.getUid(), manualDeductContext.getDeductNo(), manualDeductContext.getDeductExecNo(), bankList);
        // 灰度落失败数据
        if (writeFailDataGraySwitch(bankList)) {
            log.debug("write fail data in gray, uid={}, deductNo={}, deductExecNo={}",
                    manualDeductContext.getUid(), manualDeductContext.getDeductNo(), manualDeductContext.getDeductExecNo());
            String errorMsg = ManualDeductResultEnum.SUBMIT_RE_FAILURE.getDesc();
            String caption = RepayStatus.FAILURE.getCaption();
            if (writeFailDescribeGraySwitch(bankList)) {
                errorMsg = StringUtils.left(message, 120);
                caption =  StringUtils.left(message, 120);
            }
            //manual_deduct_data_record
            ManualDeductDataRecord manualDeductDataRecord = buildManualDeductDataRecord(manualDeductContext, ManualDeductResultEnum.SUBMIT_RE_FAILURE, errorMsg);
            // manual_deduction_flow
            List<ManualDeductionFlow> manualDeductionFlows = buildManualDeductionFlow(manualDeductContext, RepayStatus.FAILURE.name(), caption);
            log.debug("write fail data, uid={}, deductNo={}, deductExecNo={}, record={}, flows={}",
                    manualDeductContext.getUid(), manualDeductContext.getDeductNo(), manualDeductContext.getDeductExecNo(),
                    manualDeductDataRecord.getHandleStatus(), manualDeductionFlows.size());
            //保存提交信息
            manualDeductCommonService.saveManualDeductSubmitInfo(manualDeductDataRecord, manualDeductionFlows);

        }

    }


    /**
     * 灰度落失败数据
     * <p>
     * 判断资方列表是否在灰度配置内
     *
     * @param bankList 资方列表
     * @return true-在灰度内，false-不在灰度内
     */
    public boolean writeFailDataGraySwitch(List<String> bankList) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getWriteFailDataGraySwitchConfigBo();
        log.debug("check write fail data gray, bankList={}, config={}", bankList, configBo);
        // 判断是否在灰度内
        if (CollectionUtils.isNotEmpty(bankList)) {
            return bankList.stream().allMatch(bank -> CommonGrayUtil.inGray(configBo, bank));
        }
        return false;
    }

    /**
     * 灰度落失败描述
     * <p>
     * 判断资方列表是否在失败描述灰度配置内
     *
     * @param bankList 资方列表
     * @return true-在灰度内，false-不在灰度内
     */
    public boolean writeFailDescribeGraySwitch(List<String> bankList) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getWriteFailDescribeGraySwitchConfigBo();
        log.debug("check write fail describe gray, bankList={}, config={}", bankList, configBo);
        // 判断是否在灰度内
        if (CollectionUtils.isNotEmpty(bankList)) {
            return bankList.stream().allMatch(bank -> CommonGrayUtil.inGray(configBo, bank));
        }
        return false;
    }

    /**
     * 构建人工扣款提交信息
     * <p>
     * 根据扣款上下文构建扣款记录对象
     *
     * @param manualDeductContext 扣款上下文
     * @param manualDeductResultEnum 扣款结果枚举
     * @param errorMsg 错误信息
     * @return 扣款记录
     */
    public ManualDeductDataRecord buildManualDeductDataRecord(ManualDeductContext manualDeductContext,
                                                               ManualDeductResultEnum manualDeductResultEnum,
                                                               String errorMsg) {
        String sceneCode = ManualDeductCommonService.convertSceneCode(manualDeductContext.getSubmitReq().getIsRequired());
        // 发起人登陆账号
        String operator = manualDeductContext.getSubmitReq().getOperator();
        ManualDeductDataRecord manualDeductDataRecord = new ManualDeductDataRecord();
        manualDeductDataRecord.setDeductNo(manualDeductContext.getDeductNo());
        manualDeductDataRecord.setBizserial(manualDeductContext.getBizserial());
        manualDeductDataRecord.setDeductExecNo(manualDeductContext.getDeductExecNo());
        manualDeductDataRecord.setUid(manualDeductContext.getUid());
        manualDeductDataRecord.setCusDeductAmount(manualDeductContext.getSubmitReq().getDeductAmount());
        manualDeductDataRecord.setDeductAmount(manualDeductContext.getRepayApplySubmitReq().getRepayAmount());
        manualDeductDataRecord.setDeductSucessAmt(0);
        manualDeductDataRecord.setSceneCode(sceneCode);
        manualDeductDataRecord.setDeductQueryType(manualDeductContext.getSubmitReq().getDeductTag());
        manualDeductDataRecord.setDeductCardId(manualDeductContext.getSubmitReq().getDeductCardId());
        manualDeductDataRecord.setHandleStatus(manualDeductResultEnum.name());
        if (StringUtils.isNotBlank(errorMsg)) {
            manualDeductDataRecord.setStatusDesc(errorMsg);
        } else {
            manualDeductDataRecord.setStatusDesc(manualDeductResultEnum.getDesc());
        }
        manualDeductDataRecord.setDeductChanel("");
        manualDeductDataRecord.setBatchNo(manualDeductContext.getBatchNo());
        manualDeductDataRecord.setCreatedBy(operator);
        manualDeductDataRecord.setOrderInfo(JSON.toJSONString(manualDeductContext.getAcutalOrderInfoList()));
        manualDeductDataRecord.setTradeType(TradeTypeEnum.ORDER.name());
        // 发起人id
        manualDeductDataRecord.setCreatedId(innerssoVoFeignClientProxy.getUserIdByUsername(operator));

        String entrance = StringUtils.isNotBlank(manualDeductContext.getEntrance()) ? manualDeductContext.getEntrance() : ManualDeductEntranceEnum.O.name();
        manualDeductDataRecord.setEntrance(entrance);

        Org org = innerssoVoFeignClientProxy.getUserOrgByUserName(operator);
        manualDeductDataRecord.setCreatedGroup(Objects.nonNull(org) ? org.getPathLabel() : null);
        manualDeductDataRecord.setExtraOperator(manualDeductContext.getSubmitReq().getExtraOperator());

        return manualDeductDataRecord;

    }

    /**
     * 构建扣款流水信息
     * <p>
     * 根据扣款上下文构建扣款流水列表
     *
     * @param manualDeductContext 人工扣款上下文
     * @param status 扣款状态
     * @param caption 扣款描述
     * @return 扣款流水列表
     */
    public List<ManualDeductionFlow> buildManualDeductionFlow(ManualDeductContext manualDeductContext, String status, String caption) {
        Map<String, List<RepayApplySubmitReq.StagePlanItem>> submitOrderMap = manualDeductContext.getRepayApplySubmitReq().getStagePlanItemList().stream().collect(Collectors.groupingBy(RepayApplySubmitReq.StagePlanItem::getStageOrderNo));
        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoMap();
        List<ManualDeductionFlow> manualDeductionFlows = new ArrayList<>();
        submitOrderMap.forEach((k, v) -> {
            Integer deductAmount = v.stream().mapToInt(RepayApplySubmitReq.StagePlanItem::getAmount).sum();
            ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
            manualDeductionFlow.setBizSerial(UUID.randomUUID().toString());
            manualDeductionFlow.setUid(manualDeductContext.getUid());
            manualDeductionFlow.setOrderNo(k);
            manualDeductionFlow.setDeductAmount(deductAmount);
            manualDeductionFlow.setDeductCard(manualDeductContext.getSubmitReq().getDeductCardId());
            manualDeductionFlow.setStatus(status);
            manualDeductionFlow.setStatusDesc(caption);
            manualDeductionFlow.setDeductDetail(StringUtils.left(JSON.toJSONString(manualDeductContext.getSubmitReq()), AccountingoperationConstants.MANUAL_DEDUCT_DETAIL_MAX_SIZE));
            manualDeductionFlow.setCreatedBy(manualDeductContext.getSubmitReq().getOperator());

            manualDeductionFlow.setDeductItemType("normal");
            manualDeductionFlow.setDeductNo(manualDeductContext.getDeductNo());
            manualDeductionFlow.setBank(ordersInfoMap.get(k).getBank());
            manualDeductionFlow.setAssetId(ordersInfoMap.get(k).getAssetId());
            manualDeductionFlow.setBatchNo(manualDeductContext.getBatchNo());
            manualDeductionFlow.setDeductExecNo(manualDeductContext.getDeductExecNo());

            manualDeductionFlows.add(manualDeductionFlow);

        });

        return manualDeductionFlows;

    }

    /**
     * 保存失败数据（享花卡场景）
     * <p>
     * 当享花卡扣款提交失败时，保存失败记录到数据库
     *
     * @param manualDeductContext 扣款上下文
     * @param message 错误描述
     */

    public void saveFailManualDeductSubmitInfo(EnjoyManualDeductContext manualDeductContext, String message) {
        log.debug("save fail manual deduct info, uid={}, deductNo={}, deductExecNo={}, message={}",
                manualDeductContext.getUid(), manualDeductContext.getDeductNo(), manualDeductContext.getDeductExecNo(), message);
        // 获取资方
        List<String> orderList = manualDeductContext.getRepayApplySubmitReq().getStagePlanItemList().stream().map(RepayApplySubmitReq.StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        Map<String, String> orderToBankMap = manualDeductContext.getOrderNoInfoTnqBill().stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, LoanInfoNewItemFeign::getBank));
        List<String> bankList = orderList.stream().map(orderToBankMap::get).collect(Collectors.toList());
        log.info("人工扣款提交保存失败资方信息,uid[{}],deductNo[{}],deductExecNo[{}], bankList[{}]" ,manualDeductContext.getUid(),manualDeductContext.getDeductNo(), manualDeductContext.getDeductExecNo(), JSON.toJSONString(bankList));
        // 灰度落失败数据
        if (writeFailDataGraySwitch(bankList)) {
            log.info("灰度落失败数据,uid[{}],deductNo[{}],deductExecNo[{}]" ,manualDeductContext.getUid(),manualDeductContext.getDeductNo(), manualDeductContext.getDeductExecNo());
            String errorMsg = ManualDeductResultEnum.SUBMIT_RE_FAILURE.getDesc();
            String caption = RepayStatus.FAILURE.getCaption();
            if (writeFailDescribeGraySwitch(bankList)) {
                errorMsg = StringUtils.left(message, 120);
                caption =  StringUtils.left(message, 120);
            }
            // 组装 manual_deduct_data_record
            ManualDeductDataRecord manualDeductDataRecord = manualDeductCommonService.buildManualDeductDataRecord(manualDeductContext, manualDeductContext.getRepayApplySubmitReq(), manualDeductContext.getDeductQueryType(), ManualDeductResultEnum.SUBMIT_RE_FAILURE, errorMsg);
            // 组装 manual_deduction_flow
            List<ManualDeductionFlow> manualDeductionFlows = manualDeductCommonService.buildManualDeductionFlow(manualDeductContext, manualDeductContext.getRepayApplySubmitReq(), manualDeductContext.getOrderNoInfoTnqBill(), RepayStatus.FAILURE.name(), caption);
            log.debug("write fail data, uid={}, deductNo={}, deductExecNo={}, record={}, flows={}",
                    manualDeductContext.getUid(), manualDeductContext.getDeductNo(), manualDeductContext.getDeductExecNo(),
                    manualDeductDataRecord.getHandleStatus(), manualDeductionFlows.size());
            //保存提交信息
            manualDeductCommonService.saveManualDeductSubmitInfo(manualDeductDataRecord, manualDeductionFlows);

        }
    }


    /**
     * 组装 manual_deduct_data_record（享花卡场景）
     * <p>
     * 根据享花卡扣款上下文构建扣款记录对象
     *
     * @param manualDeductContext 扣款上下文
     * @param repayApplySubmitReq 还款请求
     * @param deductQueryType 扣款类型
     * @param manualDeductResultEnum 扣款状态枚举
     * @param errorMsg 错误信息
     * @return 扣款记录
     */
    public ManualDeductDataRecord buildManualDeductDataRecord(EnjoyManualDeductContext manualDeductContext,
                                                               RepayApplySubmitReq repayApplySubmitReq,
                                                               String deductQueryType, ManualDeductResultEnum manualDeductResultEnum,
                                                              String errorMsg) {
        String sceneCode = ManualDeductCommonService.convertSceneCode(manualDeductContext.getSubmitReq().getIsRequired());
        List<EnjoyTrailBO> enjoyTrailRespList = manualDeductContext.getEnjoyTrailRespList();
        // 借据信息
        List<Map<String, String>> orderInfo = new ArrayList<>();
        // 账单信息
        List<Map<String, String>> stmtInfo = new ArrayList<>();

        for (EnjoyTrailBO enjoyTrailBO : enjoyTrailRespList) {
            Map<String, String> orderInfoMap = new HashMap<>();
            orderInfoMap.put("orderNo", enjoyTrailBO.getOrderNo());
            orderInfoMap.put("stagePlanNo", enjoyTrailBO.getTermId());
            orderInfo.add(orderInfoMap);

            Map<String, String> stmtInfoMap = new HashMap<>();
            stmtInfoMap.put("stmtNo", enjoyTrailBO.getStmtNo());
            stmtInfo.add(stmtInfoMap);
        }

        // 去重
        List<Map<String, String>> stmtInfoDistinct = stmtInfo.stream().distinct().collect(Collectors.toList());

        ManualDeductDataRecord manualDeductDataRecord = new ManualDeductDataRecord();
        manualDeductDataRecord.setDeductNo(manualDeductContext.getDeductNo());
        manualDeductDataRecord.setBizserial(manualDeductContext.getBizserial());
        manualDeductDataRecord.setDeductExecNo(manualDeductContext.getDeductExecNo());
        manualDeductDataRecord.setUid(manualDeductContext.getUid());
        manualDeductDataRecord.setCusDeductAmount(manualDeductContext.getSubmitReq().getDeductAmount());
        manualDeductDataRecord.setDeductAmount(repayApplySubmitReq.getRepayAmount());
        manualDeductDataRecord.setDeductSucessAmt(0);
        manualDeductDataRecord.setSceneCode(sceneCode);
        manualDeductDataRecord.setDeductQueryType(deductQueryType);
        manualDeductDataRecord.setDeductCardId(manualDeductContext.getSubmitReq().getDeductCardId());
        manualDeductDataRecord.setHandleStatus(manualDeductResultEnum.name());
        if (StringUtils.isNotBlank(errorMsg)) {
            manualDeductDataRecord.setStatusDesc(errorMsg);
        } else {
            manualDeductDataRecord.setStatusDesc(manualDeductResultEnum.getDesc());
        }
        manualDeductDataRecord.setDeductChanel("");
        manualDeductDataRecord.setBatchNo(manualDeductContext.getDeductNo());
        manualDeductDataRecord.setCreatedBy(manualDeductContext.getOperator());
        manualDeductDataRecord.setOrderInfo(JSON.toJSONString(orderInfo));
        manualDeductDataRecord.setTradeType(TradeTypeEnum.STMT.name());
        manualDeductDataRecord.setStmtInfo(JSON.toJSONString(stmtInfoDistinct));
        // 发起人id
        manualDeductDataRecord.setCreatedId(innerssoVoFeignClientProxy.getUserIdByUsername(manualDeductContext.getOperator()));

        String entrance = StringUtils.isNotBlank(manualDeductContext.getEntrance()) ? manualDeductContext.getEntrance() : ManualDeductEntranceEnum.O.name();
        manualDeductDataRecord.setEntrance(entrance);
        Org org = innerssoVoFeignClientProxy.getUserOrgByUserName(manualDeductContext.getOperator());
        manualDeductDataRecord.setCreatedGroup(Objects.nonNull(org) ? org.getPathLabel() : null);
        manualDeductDataRecord.setExtraOperator(manualDeductContext.getSubmitReq().getExtraOperator());

        return manualDeductDataRecord;

    }



    /**
     * 组装 manual_deduction_flow（享花卡场景）
     * <p>
     * 根据享花卡扣款上下文构建扣款流水列表
     *
     * @param manualDeductContext 扣款上下文
     * @param repayApplySubmitReq RE请求req
     * @param orderNoInfoTnqBill 订单信息
     * @param status 扣款状态
     * @param caption 扣款描述
     * @return 扣款流水列表
     */
    public List<ManualDeductionFlow> buildManualDeductionFlow(EnjoyManualDeductContext manualDeductContext,
                                                               RepayApplySubmitReq repayApplySubmitReq,
                                                               List<LoanInfoNewItemFeign> orderNoInfoTnqBill, String status, String caption) {
        // 还款分期列表
        Map<String, List<RepayApplySubmitReq.StagePlanItem>> submitOrderMap = repayApplySubmitReq.getStagePlanItemList().stream().collect(Collectors.groupingBy(RepayApplySubmitReq.StagePlanItem::getStageOrderNo));
        // 订单信息
        Map<String, LoanInfoNewItemFeign> ordersInfoMap = orderNoInfoTnqBill.stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, Function.identity()));

        List<ManualDeductionFlow> manualDeductionFlows = new ArrayList<>();
        submitOrderMap.forEach((k, v) -> {
            Integer deductAmount = v.stream().mapToInt(RepayApplySubmitReq.StagePlanItem::getAmount).sum();
            ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
            manualDeductionFlow.setBizSerial(UUID.randomUUID().toString());
            manualDeductionFlow.setUid(manualDeductContext.getUid());
            manualDeductionFlow.setOrderNo(k);
            manualDeductionFlow.setDeductAmount(deductAmount);
            manualDeductionFlow.setDeductCard(manualDeductContext.getSubmitReq().getDeductCardId());
            manualDeductionFlow.setStatus(status);
            manualDeductionFlow.setStatusDesc(caption);
            manualDeductionFlow.setDeductDetail(StringUtils.left(JSON.toJSONString(manualDeductContext.getSubmitReq()), AccountingoperationConstants.MANUAL_DEDUCT_DETAIL_MAX_SIZE));
            manualDeductionFlow.setCreatedBy(manualDeductContext.getOperator());

            manualDeductionFlow.setDeductItemType("normal");
            manualDeductionFlow.setDeductNo(manualDeductContext.getDeductNo());
            manualDeductionFlow.setBank(ordersInfoMap.get(k).getBank());
            manualDeductionFlow.setAssetId(ordersInfoMap.get(k).getAssetId());
            manualDeductionFlow.setBatchNo("");
            manualDeductionFlow.setDeductExecNo(manualDeductContext.getDeductExecNo());
            manualDeductionFlows.add(manualDeductionFlow);

        });
        return manualDeductionFlows;
    }

    /**
     * 保存失败的扣款记录（享花卡场景）
     * <p>
     * 根据当前扣款结果枚举判断失败类型，并保存相应的失败记录
     *
     * @param enjoyManualDeductContext 扣款上下文
     * @param errorInfo 错误信息
     */
    public void saveFailManualDeductDataRecord(EnjoyManualDeductContext enjoyManualDeductContext, String errorInfo) {
        ManualDeductResultEnum currentManualDeductResultEnum = enjoyManualDeductContext.getCurrentManualDeductResultEnum();
        if (currentManualDeductResultEnum == ManualDeductResultEnum.SUBMIT_RE_FAILURE) {
            log.debug("uid={}, call RE failed: {}", enjoyManualDeductContext.getUid(), errorInfo);
            saveFailManualDeductSubmitInfo(enjoyManualDeductContext, errorInfo);
        } else if (currentManualDeductResultEnum == ManualDeductResultEnum.PREPARE_FAILURE) {
            log.debug("uid={}, prepare failed: {}", enjoyManualDeductContext.getUid(), errorInfo);
            saveAOFailManualDeductSubmitInfo(enjoyManualDeductContext, errorInfo);
        } else {
            log.debug("uid={}, other failure: {}", enjoyManualDeductContext.getUid(), errorInfo);
        }
    }

    /**
     * 保存AO失败的扣款记录（享花卡场景）
     * <p>
     * 当AO层失败时，保存失败记录到数据库
     *
     * @param enjoyManualDeductContext 扣款上下文
     * @param message 错误信息
     */
    public void saveAOFailManualDeductSubmitInfo(EnjoyManualDeductContext enjoyManualDeductContext, String message) {
        log.debug("save AO fail manual deduct info, uid={}, deductNo={}, deductExecNo={}, message={}",
                enjoyManualDeductContext.getUid(), enjoyManualDeductContext.getDeductNo(), enjoyManualDeductContext.getDeductExecNo(), message);
        // 获取灰度配置
        CommonGraySwitchConfigBo failDataGraySwitchConfig = configs.getWriteFailDataGraySwitchConfigBo();
        CommonGraySwitchConfigBo failDescribeGraySwitchConfig = configs.getWriteFailDescribeGraySwitchConfigBo();
        log.debug("gray config, failDataConfig={}, failDescribeConfig={}", failDataGraySwitchConfig, failDescribeGraySwitchConfig);
        // 灰度落失败数据
        if (CommonGrayUtil.inGray(failDataGraySwitchConfig, null)) {
            log.debug("write fail data in gray, uid={}, deductNo={}, deductExecNo={}",
                    enjoyManualDeductContext.getUid(), enjoyManualDeductContext.getDeductNo(), enjoyManualDeductContext.getDeductExecNo());
            String errorMsg = ManualDeductResultEnum.PREPARE_FAILURE.getDesc();
            String caption = RepayStatus.FAILURE.getCaption();
            if (CommonGrayUtil.inGray(failDescribeGraySwitchConfig, null)) {
                errorMsg = StringUtils.left(message, 120);
                caption =  StringUtils.left(message, 120);
            }
            // 组装 manual_deduct_data_record
            ManualDeductDataRecord manualDeductDataRecord = manualDeductCommonService.buildManualDeductDataRecord(enjoyManualDeductContext, enjoyManualDeductContext.getRepayApplySubmitReq(), enjoyManualDeductContext.getDeductQueryType(), ManualDeductResultEnum.PREPARE_FAILURE, errorMsg);
            // 组装 manual_deduction_flow
            // List<ManualDeductionFlow> manualDeductionFlows = manualDeductCommonService.buildManualDeductionFlow(manualDeductContext, manualDeductContext.getRepayApplySubmitReq(), manualDeductContext.getOrderNoInfoTnqBill(), RepayStatus.FAILURE.name(), caption);
            log.debug("write fail data, uid={}, deductNo={}, deductExecNo={}, record={}",
                    enjoyManualDeductContext.getUid(), enjoyManualDeductContext.getDeductNo(), enjoyManualDeductContext.getDeductExecNo(),
                    manualDeductDataRecord.getHandleStatus());
            //保存提交信息
            manualDeductCommonService.saveManualDeductSubmitInfo(manualDeductDataRecord, Collections.emptyList());

        }
    }

    /**
     * 人工扣款提交失败记录
     * <p>
     * 根据当前扣款结果枚举判断失败类型，并保存相应的失败记录
     *
     * @param manualDeductContext 扣款上下文
     * @param s 错误信息
     */
    private void saveFailManualDeductDataRecord(ManualDeductContext manualDeductContext, String s) {
        ManualDeductResultEnum currentManualDeductResultEnum = manualDeductContext.getCurrentManualDeductResultEnum();
        if (currentManualDeductResultEnum == ManualDeductResultEnum.SUBMIT_RE_FAILURE) {
            log.debug("uid={}, call RE failed: {}", manualDeductContext.getUid(), s);
            saveFailManualDeductSubmitInfo(manualDeductContext, s);
        } else if (currentManualDeductResultEnum == ManualDeductResultEnum.PREPARE_FAILURE) {
            log.debug("uid={}, prepare failed: {}", manualDeductContext.getUid(), s);
            saveAOFailManualDeductSubmitInfo(manualDeductContext, s);
        } else {
            log.debug("uid={}, after RE failed: {}", manualDeductContext.getUid(), s);
        }
    }

    /**
     * 增强拆单信息
     * <p>
     * 根据扣款上下文中的逾期和未逾期订单信息，构建拆单事实并增强到提交请求中
     *
     * @param submitReq 还款提交请求
     * @param manualDeductContext 扣款上下文
     */
    public void enhanceSplitFact(RepayApplySubmitReq submitReq, ManualDeductContext manualDeductContext) {
        try {
            if (manualDeductContext.getSplitFactBo() != null) {
                // 直接用外部的
                enhanceSplitFact(submitReq, manualDeductContext.getSplitFactBo());
                manualDeductContext.setCurrentSplitFactBo(manualDeductContext.getSplitFactBo());
            }
            List<TrailOrderInfo> overDueOrderInfoList = manualDeductContext.getOverDueOrderInfoList();
            List<TrailOrderInfo> unDueOrderInfoList = manualDeductContext.getUnDueOrderInfoList();
            if (CollectionUtils.isNotEmpty(overDueOrderInfoList) && CollectionUtils.isNotEmpty(unDueOrderInfoList)) {
                List<String> overDueOrderNoList = overDueOrderInfoList.stream().map(TrailOrderInfo::getOrderNo).distinct().collect(Collectors.toList());
                List<String> unDueOrderNoList = unDueOrderInfoList.stream().map(TrailOrderInfo::getOrderNo).distinct().collect(Collectors.toList());
                ArrayList<String> intersectionOrderList = new ArrayList<>(CollectionUtils.intersection(overDueOrderNoList, unDueOrderNoList));
                if (CollectionUtils.isNotEmpty(intersectionOrderList)) {
                    DeductTagEnum deductTag = Indicator.Y.name().equals(manualDeductContext.getContinueDeduct()) ? DeductTagEnum.O : DeductTagEnum.A;
                    SplitFactBo newSplitFactBo = new SplitFactBo();
                    newSplitFactBo.setDeductTag(deductTag);
                    newSplitFactBo.setOrderList(intersectionOrderList);
                    newSplitFactBo.setDependentSerial(manualDeductContext.getDeductExecNo());
                    enhanceSplitFact(submitReq, newSplitFactBo);
                    manualDeductContext.setCurrentSplitFactBo(newSplitFactBo);

                }
            }
        } catch (Exception e) {
            log.error("enhance split fact error, deductNo={}", manualDeductContext.getDeductNo(), e);
        }
    }

    /**
     * 增强拆单事实到提交请求
     * <p>
     * 将拆单事实信息添加到提交请求的扩展信息中
     *
     * @param submitReq 还款提交请求
     * @param newSplitFactBo 拆单事实对象
     */
    private static void enhanceSplitFact(RepayApplySubmitReq submitReq, SplitFactBo newSplitFactBo) {
        Map<String, String> extInfoMap = submitReq.getExtInfoMap();
        extInfoMap.put(Constants.DEDUCT_TAG_SPLIT_FACT, JSON.toJSONString(newSplitFactBo));
        submitReq.setExtInfoMap(extInfoMap);
        log.debug("enhance split fact: {}", newSplitFactBo);
    }


}