package cn.caijiajia.accountingoperation.service.manualdeduct;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductDataRecordManage;
import cn.caijiajia.accountingoperation.bo.manualdeduct.DeductDetailBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskDetailBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskRequestBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.BillTrialItem;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.OrderTrialItem;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfoOutResult;
import cn.caijiajia.accountingoperation.common.bo.querycard.DeductInfo;
import cn.caijiajia.accountingoperation.common.constants.SparklingFact;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresTrailReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionSubmitInput;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionSubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryAllResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OverDueStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.converter.ManualDeductConverter;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountingoperation.util.FactsUtils;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.EnumUtil;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 人工扣款任务服务
 * <p>
 * 提供人工扣款任务的核心业务功能，包括：
 * 1. 扣款任务试算：支持订单制和账单制的试算
 * 2. 扣款任务提交：构建扣款请求并提交
 * 3. 扣款结果查询：查询扣款执行结果
 * 4. 扣款任务管理：任务状态更新、扣款详情组装等
 * 5. 卡策略解析：解析银行卡扣款策略
 * 6. 金额校验：校验扣款金额的合法性
 * 7. 扣款明细拆分：按逾期/未逾期拆分扣款明细
 * </p>
 * <p>
 * 该服务支持批量扣款和单笔扣款两种模式，
 * 并提供了订单制和账单制两种扣款方式的处理逻辑。
 * </p>
 *
 * @author Xia Yu
 * @date 2024/4/7
 */
@Service
@Slf4j
public class ManualDeductTaskService {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private EnjoyService enjoyService;

    @Autowired
    private ManualDeductDataRecordManage manualDeductDataRecordManage;

    @Autowired
    private EnjoyTrialService enjoyTrialService;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    @Autowired
    private ManualDeductConverter manualDeductConverter;

    @Resource(name = "manualDeductExecutor")
    private ThreadPoolTaskExecutor manualDeductExecutor;

    /**
     * 人工扣款任务明细试算
     * <p>
     * 根据扣款类型对订单制和账单制分别进行试算，
     * 并将试算结果放入上下文中供后续流程使用。
     * </p>
     *
     * @param manualDeductTaskContext 人工扣款任务上下文，包含扣款任务信息和扣款详情
     */
    public void manualDeductTaskDetailTrial(ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskBo manualDeductTaskBo = manualDeductTaskContext.getManualDeductTaskBo();
        DeductTagEnum deductType = Optional.ofNullable(manualDeductTaskContext.getCurrentDeductTag()).orElse(DeductTagEnum.O);
        DeductDetailBo currentDeductDetailBo = manualDeductTaskContext.getCurrentDeductDetailBo();
        DeductTagEnum currentDeductTag = manualDeductTaskContext.getCurrentDeductTag();
        List<String> deductOrders = null;
        List<String> deductStmtNos = null;
        if (currentDeductTag != null) {
            deductOrders = currentDeductDetailBo.getOrderInfos().stream().map(DeductDetailBo.OrderInfo::getOrderNo).collect(Collectors.toList());
            deductStmtNos = currentDeductDetailBo.getStmtInfos().stream().map(DeductDetailBo.StmtInfo::getStmtNo).collect(Collectors.toList());
        }
        Integer deductOrderAmount = manualDeductTaskBo.getDeductOrderAmount();
        Integer deductBillAmount = manualDeductTaskBo.getDeductBillAmount();
        log.info("扣款任务开始试算，uid{}, 扣款类型{}, 订单扣款请求金额{}, 账单扣款金额{}", manualDeductTaskBo.getUid(), deductType, deductOrderAmount, deductBillAmount);
        // 订单制试算
        List<OrderTrialItem> orderTrialItems = manualDeductTaskDetailTrialOrder(deductType, deductOrderAmount, manualDeductTaskContext.getUid(), deductOrders);
        // 账单制试算
        BillTrialItem billTrialItem = null;
        try {
            billTrialItem = manualDeductTaskDetailTrialBill(deductType, deductBillAmount, manualDeductTaskContext.getUid(), deductStmtNos);
        } catch (Exception e) {
            log.warn("账单试算异常， uid{},deductNo[{}]", manualDeductTaskBo.getUid(), manualDeductTaskBo.getDeductNo(), e);
            if (ManualDeductRequestTypeEnum.MANUAL_DEDUCT == manualDeductTaskContext.getRequestType()) {
                manualDeductTaskContext.getManualDeductionAresSubmitResp().getBillSubmitDetails().add(manualDeductCommonService.buildBillSubmitDetail(Boolean.FALSE, e.getMessage(), null));
            }
        }
        // 将试算结果放入上下文
        manualDeductTaskContext.setOrderTrialItems(orderTrialItems);
        manualDeductTaskContext.setBillTrialItem(billTrialItem);
        log.debug("扣款任务试算结果，uid{}, 扣款类型{}, 订单扣款试算明细{}, 账单试算明细{}", manualDeductTaskBo.getUid(), deductType, JSON.toJSONString(orderTrialItems), JSON.toJSONString(billTrialItem));


    }

    /**
     * 获取下一个扣款阶段
     * <p>
     * 根据当前扣款阶段确定下一个扣款阶段，扣款顺序为：逾期(O) -> 提前结清(A)。
     * 如果下一个阶段的扣款明细为空，则递归查找再下一个阶段。
     * </p>
     *
     * @param currentDeductTag   当前扣款阶段，null表示还未开始扣款
     * @param splitDeductDetails 拆分后的扣款明细列表
     * @return 下一个扣款阶段枚举，如果没有下一个阶段则返回null
     */
    public DeductTagEnum getNextDeductTagEnum(DeductTagEnum currentDeductTag, List<DeductDetailBo> splitDeductDetails) {
        if (CollectionUtils.isEmpty(splitDeductDetails)) {
            return null;
        }
        DeductTagEnum nextDeductTag = null;
        if (currentDeductTag == null) {
            nextDeductTag = DeductTagEnum.O;
        } else if (currentDeductTag == DeductTagEnum.O) {
            nextDeductTag = DeductTagEnum.A;
        }
        if (nextDeductTag == null) {
            return null;
        }
        DeductDetailBo nextDeductDetailBo = getDeductDetailBo(nextDeductTag, splitDeductDetails);
        if(nextDeductDetailBo != null) {
            return nextDeductTag;
        }

        return getNextDeductTagEnum(nextDeductTag, splitDeductDetails);
    }

    /**
     * 获取指定扣款类型的扣款明细
     *
     * @param currentDeductTag   当前扣款类型
     * @param splitDeductDetails 拆分后的扣款明细列表
     * @return 对应扣款类型的明细Bo，如果不存在则返回null
     */
    public DeductDetailBo getDeductDetailBo(DeductTagEnum currentDeductTag, List<DeductDetailBo> splitDeductDetails) {
        Map<DeductTagEnum, DeductDetailBo> deductDetailBoMap = splitDeductDetails.stream().collect(Collectors.toMap(DeductDetailBo::getDeductType, Function.identity()));
        return deductDetailBoMap.get(currentDeductTag);
    }

    /**
     * 账单制试算
     * <p>
     * 查询还享花账单信息并进行试算，根据扣款金额分配到各个账期。
     * 试算过程会检查是否存在扣款中的账单，并按账期顺序分配扣款金额。
     * </p>
     *
     * @param deductType       扣款类型，逾期扣款或提前结清
     * @param deductBillAmount 账单扣款金额
     * @param uid              用户ID
     * @param deductStmtNos    指定扣款的账单号列表，如果为空则扣所有可扣账单
     * @return 账单试算结果，包含扣款金额和账期列表，如果无可扣账期则返回null
     */
    private BillTrialItem manualDeductTaskDetailTrialBill(DeductTagEnum deductType, Integer deductBillAmount, String uid, List<String> deductStmtNos) {
        if (deductStmtNos != null && CollectionUtils.isEmpty(deductStmtNos)) {
            return null;
        }
        List<String> stmtNos = new ArrayList<>();
        int deductAmount = 0;
        //查询账单信息
        EnjoyQueryAllResp enjoyQueryAllResp = enjoyService.enjoyQueryBillInfo(uid, deductType);
        if (Objects.isNull(enjoyQueryAllResp) || CollectionUtils.isEmpty(enjoyQueryAllResp.getList())){
            return null;
        }
        //校验是否存在扣款中账单
        List<ManualDeductDataRecord> records = manualDeductDataRecordManage.queryManualDeductDataRecords(uid, null, null, null, null);
        records = records.stream().filter(it-> ManualDeductResultEnum.HANDLING.name().equals(it.getHandleStatus()) || Constants.INIT.equals(it.getHandleStatus())).collect(Collectors.toList());
        Checker.checkAndThrowException(CollectionUtils.isNotEmpty(records), "存在扣款中账单，请稍后重试");
        List<EnjoyQueryResp> enjoyQueryRespList = enjoyQueryAllResp.getList();
        List<String> stmtNoList = enjoyQueryRespList.stream().map(EnjoyQueryResp::getStmtNo).collect(Collectors.toList());
        // 格式处理
        List<String> stmtNosTrial = stmtNoList.stream().map(s -> s.replace("-", "")).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(deductStmtNos)) {
            stmtNosTrial = new ArrayList<>(CollUtil.intersection(stmtNosTrial, deductStmtNos));
        }
        // 获取账单试算结果
        List<EnjoyTrailBO> enjoyTrailRespList = enjoyTrialService.handleBillRepayTrial(uid,
                stmtNosTrial,
                null, null);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(enjoyTrailRespList), "无可扣账期");
        List<String> stmtList = enjoyTrailRespList.stream().map(EnjoyTrailBO::getStmtNo).distinct().sorted().collect(Collectors.toList());
        Map<String, List<EnjoyTrailBO>> enjoyTrailRespMap = enjoyTrailRespList.stream().collect(Collectors.groupingBy(EnjoyTrailBO::getStmtNo));
        //账单分配金额
        int billAmount = deductBillAmount;
        for (String stmtNo : stmtList) {
            List<EnjoyTrailBO> enjoyTrailBOS = enjoyTrailRespMap.get(stmtNo);
            int trailRepayAmount = enjoyTrailBOS.stream().mapToInt(enjoyTrailBO -> IntegerUtil.nullToZeroInt(enjoyTrailBO.getRepayAmount())).sum();
            if (billAmount <= 0 || trailRepayAmount <= 0){
                // 扣完、当前账期金额为0退出
                break;
            }
            int currentDeductBillAmount = Math.min(trailRepayAmount, billAmount);
            billAmount = billAmount - currentDeductBillAmount;
            deductAmount += currentDeductBillAmount;
            stmtNos.add(stmtNo);


        }
        if (deductAmount == 0 || CollectionUtils.isEmpty(stmtNos)){
            return null;
        } else {
            return BillTrialItem.builder()
                    .uid(uid)
                    .deductAmount(deductAmount)
                    .stmtList(stmtNos).build();
        }

    }

    /**
     * 订单制试算
     * <p>
     * 查询Ares订单信息并进行试算，根据扣款金额和订单优先级分配扣款。
     * 订单排序规则：按逾期阶段降序、放款时间升序。
     * 支持并发试算提高性能。
     * </p>
     *
     * @param deductType        扣款类型，逾期扣款或提前结清
     * @param deductOrderAmount 订单扣款金额
     * @param uid               用户ID
     * @param deductOrders      指定扣款的订单号列表，如果为空则扣所有可扣订单
     * @return 订单试算结果列表，每个订单包含扣款金额和分期明细
     */
    private List<OrderTrialItem> manualDeductTaskDetailTrialOrder(DeductTagEnum deductType, Integer deductOrderAmount, String uid, List<String> deductOrders) {
        // 查询客户信息
        CustomerInfoRes customerResp = manualDeductCommonService.getCustomerInfo(uid, null, null);
        //查询订单信息
        ManualDeductInfoQueryResp aresInfoQueryResp = manualDeductCommonService.manualdeductAresQuery(customerResp, deductType, deductOrders);
        if (Objects.isNull(aresInfoQueryResp) || CollectionUtils.isEmpty(aresInfoQueryResp.getOrderInfoList())){
            return Collections.emptyList();
        }
        List<OrderTrialItem> orderTrialItems = new ArrayList<>();
        List<ManualDeductInfoQueryResp.OrderInfo> orderInfoList = aresInfoQueryResp.getOrderInfoList();
        //订单重排序，按逾期阶段降序、放款时间升序
        orderInfoList.sort(Comparator.comparing(ManualDeductInfoQueryResp.OrderInfo::getOrderOverDueSatge).reversed().thenComparing(ManualDeductInfoQueryResp.OrderInfo::getLoanDate));
        int orderAmount = deductOrderAmount;
        //订单制试算
        List<ManualDeductionTrailResp> trailRespList = trialOrderConcurrent(deductType, uid, orderInfoList);
        Map<String, ManualDeductionTrailResp> orderMap = trailRespList.stream().collect(Collectors.toMap(e -> e.getOrderInfoList().get(0).getOrderNo(), Function.identity()));
        for (ManualDeductInfoQueryResp.OrderInfo orderInfo : orderInfoList) {
            try {
                ManualDeductionTrailResp trailResp = orderMap.get(orderInfo.getOrderNo());
                if (orderAmount <= 0){
                    break;
                }
                //组装人工扣款提交参数
                OrderTrialItem orderTrialItem = manualDeductCommonService.convertOrderTrialItem(orderAmount, trailResp.getCanPartDeduct(), trailResp.getOrderInfoList());
                orderAmount -= orderTrialItem.getDeductAmount();
                orderTrialItems.add(orderTrialItem);
            }catch (Exception ex){
                log.warn("Ares订单制扣款提交异常 orderNo:{} ex:{}", orderInfo.getOrderNo(), ex.getMessage());
            }
        }
        return orderTrialItems;
    }

    /**
     * 并发试算订单列表
     * <p>
     * 使用线程池并发调用试算接口，提高多订单试算的性能。
     * </p>
     *
     * @param deductType    扣款类型
     * @param uid           用户ID
     * @param orderInfoList 订单信息列表
     * @return 试算结果列表
     * @throws CjjClientException 如果试算过程发生异常
     */
    private List<ManualDeductionTrailResp> trialOrderConcurrent(DeductTagEnum deductType, String uid, List<ManualDeductInfoQueryResp.OrderInfo> orderInfoList) {
        try {
            List<ManualDeductionTrailResp> trailRespList = new ArrayList<>();
            List<CompletableFuture<ManualDeductionTrailResp>> futureList = orderInfoList.stream().map(orderInfo -> CompletableFuture.supplyAsync(() ->
                    manualDeductCommonService.manualDeductTrail(manualDeductCommonService.buildCardLoopManualDeductionTrailReq(null, uid, orderInfo, deductType)), manualDeductExecutor)).collect(Collectors.toList());
            futureList.forEach(future -> trailRespList.add(future.join()));
            return trailRespList;
        } catch (Exception e) {
            throw new CjjClientException(12001, "试算异常", e);
        }
    }

    /**
     * 批量扣款任务明细试算
     * <p>
     * 先调用Ares试算接口获取用户的订单和账单可扣金额范围，
     * 然后根据扣款金额分配到订单和账单，最后调用明细试算获取具体扣款明细。
     * </p>
     *
     * @param manualDeductTaskContext 人工扣款任务上下文
     */
    public void batchManualDeductTaskDetailTrial(ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = manualDeductTaskContext.getManualDeductTaskRequestBo();
        ManualDeductTaskBo manualDeductTaskBo = manualDeductTaskContext.getManualDeductTaskBo();
        // 先试算用户的订单金额范围和账单金额范围
        ManualDeductionAresTrailReq manualDeductionAresTrailReq = new ManualDeductionAresTrailReq();
        manualDeductionAresTrailReq.setUid(manualDeductTaskContext.getUid());
        DeductTagEnum deductType = Optional.ofNullable(manualDeductTaskContext.getCurrentDeductTag()).orElse(DeductTagEnum.O);
        manualDeductionAresTrailReq.setDeductTagEnum(deductType);
        manualDeductionAresTrailReq.setOperator(manualDeductTaskRequestBo.getOperator());
        log.debug("uid:{},调用试算:{}", manualDeductTaskContext.getUid(), JSON.toJSONString(manualDeductionAresTrailReq));
        ManualDeductionAresTrailResp manualDeductionAresTrailResp = manualDeductCommonService.manualDeductAresTrail(manualDeductionAresTrailReq);
        log.debug("uid:{},调用试算结果:{}", manualDeductTaskContext.getUid(), JSON.toJSONString(manualDeductionAresTrailResp));
        // 获得订单扣款金额、账单扣款金额
        int minOrderAmount = manualDeductionAresTrailResp.getMinOrderAmount();
        int maxOrderAmount = manualDeductionAresTrailResp.getMaxOrderAmount();
        int minBillAmount = manualDeductionAresTrailResp.getMinBillAmount();
        int maxBillAmount = manualDeductionAresTrailResp.getMaxBillAmount();
        // 订单扣款金额
        Integer deductOrderAmount = 0;
        // 账单扣款金额
        Integer deductBillAmount = 0;
        Integer deductAmount = manualDeductTaskBo.getDeductAmount();
        if (deductAmount >= minOrderAmount && deductAmount <= maxOrderAmount){
            deductOrderAmount = deductAmount;
        } else if (deductAmount > maxOrderAmount ){
            deductOrderAmount = maxOrderAmount;
        }
        deductAmount -= deductOrderAmount;
        if (deductAmount >= minBillAmount && deductAmount <= maxBillAmount){
            deductBillAmount = deductAmount;
        } else if (deductAmount > maxBillAmount ){
            deductBillAmount = maxBillAmount;
        }
        deductAmount -= deductBillAmount;
        log.info("uid:{},调用试算结果:deductOrderAmount:{}, deductBillAmount:{}, leftDeductAmount:{}", manualDeductTaskContext.getUid(), deductOrderAmount, deductBillAmount, deductAmount);
        // 保存扣款金额到扣款任务表
        manualDeductTaskRepository.updateTrialAmountToManualDeductTask(deductOrderAmount, deductBillAmount, manualDeductTaskBo.getRequestSerial(), manualDeductTaskBo.getDeductNo());
        // 试算金额
        manualDeductTaskBo.setDeductOrderAmount(deductOrderAmount);
        manualDeductTaskBo.setDeductBillAmount(deductBillAmount);
        manualDeductTaskDetailTrial(manualDeductTaskContext);
    }


    /**
     * 转换试算结果为扣款信息列表
     * <p>
     * 将订单试算结果和账单试算结果转换为统一的扣款信息格式，
     * 用于传递给卡策略服务进行卡选择。
     * </p>
     *
     * @param orderTrialItems 订单试算结果列表
     * @param billTrialItem   账单试算结果
     * @return 扣款信息列表，包含业务流水号、银行、资产ID、渠道、扣款金额等
     */
    public List<DeductInfo> convertToDeductInfo(List<OrderTrialItem> orderTrialItems, BillTrialItem billTrialItem) {
        int serialNo = 1;
        List<DeductInfo> deductInfoList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(orderTrialItems)) {
            List<String> orderList = orderTrialItems.stream().map(OrderTrialItem::getOrderNo).distinct().collect(Collectors.toList());
            TnqBillRespFeignV2 respFeignV2 = tnqBillClientProxy.findByBillsV2(orderList, RangeType.L);
            Map<String, LoanInfoNewItemFeignV2> loanInfoNewItemFeignV2Map = respFeignV2.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
            for (OrderTrialItem orderTrialItem : orderTrialItems) {
                LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = loanInfoNewItemFeignV2Map.get(orderTrialItem.getOrderNo());
                DeductInfo deductInfo = new DeductInfo();
                deductInfo.setBizserial(orderTrialItem.getOrderNo());
                deductInfo.setBank(loanInfoNewItemFeignV2.getBank());
                deductInfo.setAssertId(loanInfoNewItemFeignV2.getAssetId());
                deductInfo.setChannel(loanInfoNewItemFeignV2.getChannel());
                deductInfo.setSerialNo(String.valueOf(serialNo++));
                deductInfo.setPayAmount(orderTrialItem.getDeductAmount());
                deductInfoList.add(deductInfo);
            }
        }
       if (Objects.nonNull(billTrialItem) && CollectionUtils.isNotEmpty(billTrialItem.getStmtList()) && billTrialItem.getDeductAmount() > 0) {
           DeductInfo deductInfo = new DeductInfo();
           deductInfo.setBizserial(billTrialItem.getStmtList().get(0));
           deductInfo.setSerialNo(String.valueOf(serialNo));
           deductInfo.setPayAmount(billTrialItem.getDeductAmount());
           deductInfo.setChannel("HB");
           deductInfoList.add(deductInfo);
       }
        return deductInfoList;
    }

    /**
     * 解析卡策略结果
     * <p>
     * 从流程上下文中获取卡策略输出结果，校验是否允许人工扣款，
     * 并提取可扣卡列表和扣款策略组。
     * </p>
     *
     * @param processContext          流程上下文
     * @param manualDeductTaskContext 人工扣款任务上下文
     * @throws CjjClientException 如果不允许扣款或卡列表为空
     */
    public void parseCardStrategyResult(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        CardInfoOutResult cardInfoOutResult = FactsUtils.getFactsObj(processContext.getFacts(), SparklingFact.OUTPUT_FACT, new TypeToken<CardInfoOutResult>(){});
        log.debug("requestSerial[{}]deductNo[{}], 卡策略输出信息：{}", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), JSON.toJSONString(cardInfoOutResult));
        Checker.checkAndThrowException(!Indicator.Y.name().equals(cardInfoOutResult.getManualDeductFlag()), cardInfoOutResult.getMessage());
        Checker.checkAndThrowException(CollectionUtils.isEmpty(cardInfoOutResult.getManualDeductList()), "无可扣卡列表");
        List<CardInfoOutResult.ManualDeductGroup> manualDeductGroupList = cardInfoOutResult.getManualDeductList().stream().filter(manualDeductGroup -> CollectionUtils.isNotEmpty((manualDeductGroup.getBizserialList()))).collect(Collectors.toList());
        Checker.checkAndThrowException(CollectionUtils.isEmpty(manualDeductGroupList), "扣款策略为空");
        if (Objects.nonNull(manualDeductTaskContext.getCurrentDeductDetailBo())) {
            manualDeductTaskContext.getCurrentDeductDetailBo().setManualDeductGroupList(manualDeductGroupList);
        }
        manualDeductTaskContext.setManualDeductList(manualDeductGroupList);
    }

    /**
     * 构建人工扣款任务详情
     * <p>
     * 根据试算结果和卡策略，构建扣款任务详情记录。
     * 每个订单或账单对应一条详情记录，记录中包含支持的卡策略组。
     * </p>
     *
     * @param manualDeductTaskContext 人工扣款任务上下文
     * @return 扣款任务详情记录列表
     */
    public List<ManualDeductTaskDetailWithBLOBs> buildManualDeductTaskDetail(ManualDeductTaskContext manualDeductTaskContext) {
        List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetails = Lists.newArrayList();
        String requestSerial = manualDeductTaskContext.getRequestSerial();
        String deductNo = manualDeductTaskContext.getDeductNo();
        String deductTag = Optional.ofNullable(manualDeductTaskContext.getCurrentDeductTag()).map(DeductTagEnum::name).orElse(null);
        List<OrderTrialItem> orderTrialItems = manualDeductTaskContext.getOrderTrialItems();
        BillTrialItem billTrialItem = manualDeductTaskContext.getBillTrialItem();
        List<CardInfoOutResult.ManualDeductGroup> mannulDeductList = manualDeductTaskContext.getManualDeductList();
        // （扣款组,扣款组内的订单号集合）
        Map<String, List<String>> manualDeductGroupToBizSerialList = mannulDeductList.stream().collect(
                Collectors.toMap(CardInfoOutResult.ManualDeductGroup::getDeductGroup,
                        e -> e.getBizserialList().stream().map(CardInfoOutResult.BizSerialInfo::getBizserial).collect(Collectors.toList())
                )
        );
        // 先遍历订单，将订单号和订单信息组装到订单组中
        if (CollectionUtils.isNotEmpty(orderTrialItems)) {
            for (OrderTrialItem orderTrialItem : orderTrialItems) {
                // 获取订单号对应的扣款组
                List<String> groupList = Lists.newArrayList();
                manualDeductGroupToBizSerialList.forEach((group, bizSerialList) -> {
                    if (bizSerialList.contains(orderTrialItem.getOrderNo())) {
                        groupList.add(group);
                    }
                });
                if (CollectionUtils.isEmpty(groupList)) {
                    log.error("requestSerial[{}]deductNo[{}], 订单号[{}]未找到对应的扣款组", requestSerial, deductNo, orderTrialItem.getOrderNo());
                    continue;
                }
                ManualDeductTaskDetailWithBLOBs manualDeductTaskDetail = new ManualDeductTaskDetailWithBLOBs();
                manualDeductTaskDetail.setRequestSerial(requestSerial);
                manualDeductTaskDetail.setDeductNo(deductNo);
                manualDeductTaskDetail.setDeductTag(deductTag);
                manualDeductTaskDetail.setTradeType(TradeTypeEnum.ORDER.name());
                manualDeductTaskDetail.setOrderNo(orderTrialItem.getOrderNo());
                manualDeductTaskDetail.setSequence(String.valueOf(0));
                manualDeductTaskDetail.setDeductAmount(orderTrialItem.getDeductAmount());
                manualDeductTaskDetail.setDeductDetail(JSON.toJSONString(orderTrialItem.getTrailOrderInfoList()));
                manualDeductTaskDetail.setSupportCardStrategy(JSON.toJSONString(groupList));
                manualDeductTaskDetail.setStatus(ManualDeductTaskStatus.INIT.name());
                manualDeductTaskDetail.setStatusDesc(ManualDeductTaskStatus.INIT.getDesc());
                manualDeductTaskDetail.setBizserial(UUID.randomUUID().toString());
                manualDeductTaskDetails.add(manualDeductTaskDetail);
            }

        }
        // 组装账单信息
        if (Objects.nonNull(billTrialItem) && CollectionUtils.isNotEmpty(billTrialItem.getStmtList()) && AmountUtil.null2Zero(billTrialItem.getDeductAmount()) > 0) {
            // 获取账单号对应的扣款组
            List<String> groupList = Lists.newArrayList();
            manualDeductGroupToBizSerialList.forEach((group, bizSerialList) -> {
                if (bizSerialList.contains(billTrialItem.getStmtList().get(0))) {
                    groupList.add(group);
                }
            });
            if (CollectionUtils.isEmpty(groupList)) {
                log.error("requestSerial[{}]deductNo[{}], 账期[{}]未找到对应的扣款组", requestSerial, deductNo, JSON.toJSONString(billTrialItem.getStmtList()));
                return manualDeductTaskDetails;
            }
            ManualDeductTaskDetailWithBLOBs manualDeductTaskDetail = new ManualDeductTaskDetailWithBLOBs();
            manualDeductTaskDetail.setRequestSerial(requestSerial);
            manualDeductTaskDetail.setDeductNo(deductNo);
            manualDeductTaskDetail.setDeductTag(deductTag);
            manualDeductTaskDetail.setTradeType(TradeTypeEnum.STMT.name());
            manualDeductTaskDetail.setOrderNo(billTrialItem.getStmtList().get(0));
            manualDeductTaskDetail.setSequence(String.valueOf(0));
            manualDeductTaskDetail.setDeductAmount(billTrialItem.getDeductAmount());
            manualDeductTaskDetail.setDeductDetail(JSON.toJSONString(billTrialItem.getStmtList()));
            manualDeductTaskDetail.setSupportCardStrategy(JSON.toJSONString(groupList));
            manualDeductTaskDetail.setStatus(ManualDeductTaskStatus.INIT.name());
            manualDeductTaskDetail.setStatusDesc(ManualDeductTaskStatus.INIT.getDesc());
            manualDeductTaskDetail.setBizserial(UUID.randomUUID().toString());
            manualDeductTaskDetails.add(manualDeductTaskDetail);
        }
        return manualDeductTaskDetails;
    }

    /**
     * 获取当前扣款任务所属的扣款组
     *
     * @param requestSerial 请求流水号
     * @param deductNo      扣款流水号
     * @return 当前扣款组信息，包含卡ID和扣款组标识
     */
    public CardInfoOutResult.ManualDeductGroup getCurrentDeductGroup(String requestSerial, String deductNo) {
        List<ManualDeductTaskWithBLOBs> manualDeductTaskWithBLOBsList = manualDeductTaskRepository.getManualDeductTaskWithBLOBs(requestSerial, deductNo,null);
        Checker.checkAndThrowException(CollectionUtils.size(manualDeductTaskWithBLOBsList) != 1, "人工扣款任务数据异常");
        ManualDeductTaskWithBLOBs manualDeductTaskWithBLOBs = manualDeductTaskWithBLOBsList.get(0);
        return StringUtils.isNotBlank(manualDeductTaskWithBLOBs.getCurrentCardStrategy()) ? JSON.parseObject(manualDeductTaskWithBLOBs.getCurrentCardStrategy(), CardInfoOutResult.ManualDeductGroup.class) : null;

    }

    /**
     * 遍历获取下一个扣款组
     * <p>
     * 根据当前扣款组在列表中的位置，返回下一个扣款组。
     * 如果当前扣款组已是最后一个，则返回null。
     * </p>
     *
     * @param manualDeductGroupList 扣款组列表
     * @param currentDeductGroup    当前扣款组
     * @return 下一个扣款组，如果没有则返回null
     */
    public CardInfoOutResult.ManualDeductGroup getNextDeductGroup(List<CardInfoOutResult.ManualDeductGroup> manualDeductGroupList, CardInfoOutResult.ManualDeductGroup currentDeductGroup) {
        String deductGroup = currentDeductGroup.getDeductGroup();
        for (int i = 0; i < manualDeductGroupList.size(); i++) {
            if (deductGroup.equals(manualDeductGroupList.get(i).getDeductGroup())) {
                if (i == manualDeductGroupList.size() - 1) {
                    return null;
                }
                return manualDeductGroupList.get(i + 1);
            }
        }
        return null;

    }

    /**
     * 获取属于当前扣款组的任务详情列表
     * <p>
     * 从任务详情列表中筛选出支持当前扣款组的详情记录。
     * </p>
     *
     * @param manualDeductTaskDetailWithBLOBs 任务详情列表
     * @param currentDeductGroup              当前扣款组
     * @return 属于当前扣款组的任务详情列表
     */
    public List<ManualDeductTaskDetailWithBLOBs> getTaskDetailsOfCurrentDeductGroup(List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs, CardInfoOutResult.ManualDeductGroup currentDeductGroup) {
        String deductGroup = currentDeductGroup.getDeductGroup();
        return manualDeductTaskDetailWithBLOBs.stream().filter(manualDeductTaskDetail -> {
            if (StringUtils.isNotBlank(manualDeductTaskDetail.getSupportCardStrategy())) {
                List<String> supportCardStrategyList = JSON.parseArray(manualDeductTaskDetail.getSupportCardStrategy(), String.class);
                return supportCardStrategyList.contains(deductGroup);
            }
            return false;
        }).collect(Collectors.toList());
    }

    /**
     * 转换任务详情为业务对象
     * <p>
     * 将数据库实体转换为业务对象，并设置当前扣款组、扣款序号等信息。
     * </p>
     *
     * @param currentManualDeductTaskDetail 当前任务详情实体
     * @param currentDeductGroup            当前扣款组
     * @return 任务详情业务对象
     */
    public ManualDeductTaskDetailBo convertToManualDeductTaskDetailBo(ManualDeductTaskDetailWithBLOBs currentManualDeductTaskDetail, CardInfoOutResult.ManualDeductGroup currentDeductGroup) {
        ManualDeductTaskDetailBo taskDetailBo = ManualDeductTaskDetailBo.builder()
                .bizserial(currentManualDeductTaskDetail.getBizserial())
                .requestSerial(currentManualDeductTaskDetail.getRequestSerial())
                .deductNo(currentManualDeductTaskDetail.getDeductNo())
                .deductTag(currentManualDeductTaskDetail.getDeductTag())
                .orderNo(currentManualDeductTaskDetail.getOrderNo())
                .deductDetail(currentManualDeductTaskDetail.getDeductDetail())
                .currentDeductGroup(currentDeductGroup)
                .status(ManualDeductTaskStatus.PROCESSING)
                .tradeType(EnumUtil.fromString(TradeTypeEnum.class, currentManualDeductTaskDetail.getTradeType()))
                .deductAmount(currentManualDeductTaskDetail.getDeductAmount())
                .supportCardStrategy(JSON.parseArray(currentManualDeductTaskDetail.getSupportCardStrategy(),String.class))
                .build();
        Integer currentSequence = (StringUtils.isNotBlank(currentManualDeductTaskDetail.getSequence()) ? Integer.parseInt(currentManualDeductTaskDetail.getSequence()) : 0 ) + 1;
        taskDetailBo.setSequence(currentSequence);
        String currentSubmitDeductNo = taskDetailBo.getBizserial() + "_" + currentSequence;
        taskDetailBo.setCurrentSubmitDeductNo(currentSubmitDeductNo);
        return taskDetailBo;
    }

    /**
     * 转换订单制扣款提交请求
     * <p>
     * 根据任务上下文构建订单制人工扣款提交请求对象。
     * </p>
     *
     * @param manualDeductTaskContext 人工扣款任务上下文
     * @return 订单制扣款提交请求对象
     */
    public ManualDeductionSubmitInput convertDeductSubmitReq(ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = manualDeductTaskContext.getManualDeductTaskRequestBo();
        ManualDeductTaskBo manualDeductTaskBo = manualDeductTaskContext.getManualDeductTaskBo();
        ManualDeductTaskDetailBo currentManualDeductTaskDetailBo = manualDeductTaskContext.getCurrentManualDeductTaskDetailBo();
        CardInfoOutResult.ManualDeductGroup currentDeductGroup = manualDeductTaskContext.getCurrentDeductGroup();
        ManualDeductionSubmitReq req = new ManualDeductionSubmitReq();
        req.setUid(manualDeductTaskContext.getUid());
        req.setIsRequired(manualDeductTaskRequestBo.getUserRequired());
        req.setOperator(manualDeductTaskRequestBo.getOperator());
        req.setExtraOperator(manualDeductTaskRequestBo.getExtraOperator());
        req.setDeductCardId(currentDeductGroup.getCardId());
        DeductTagEnum deductTagEnum = Optional.ofNullable(manualDeductTaskContext.getCurrentDeductTag()).orElse(DeductTagEnum.O);
        req.setDeductTag(deductTagEnum.name());
        req.setCardNumberBeEmpty(Constants.N);
        req.setDeductAmount(currentManualDeductTaskDetailBo.getDeductAmount());
        req.setTrailOrderInfoList(JSON.parseArray(currentManualDeductTaskDetailBo.getDeductDetail(), TrailOrderInfo.class));

        ManualDeductionSubmitInput input = new ManualDeductionSubmitInput();
        input.setBatch(ManualDeductRequestTypeEnum.BATCH_MANUAL_DEDUCT == manualDeductTaskRequestBo.getRequestType());
        input.setBatchNo(manualDeductTaskRequestBo.getBatchNo());
        input.setEntrance(manualDeductTaskRequestBo.getEntrance().name());
        input.setDeductNo(manualDeductTaskBo.getDeductNo());
        input.setBizserial(manualDeductTaskContext.getCurrentSubmitDeductNo());
        input.setManualDeductionSubmitReq(req);
        input.setSplitFactBo(getSplitFactBo(currentManualDeductTaskDetailBo.getOrderNo(), manualDeductTaskContext.getSplitFactBoMap()));
        return input;
    }

    /**
     * 获取指定订单号对应的拆分信息
     *
     * @param orderNo        订单号
     * @param splitFactBoMap 拆分信息Map
     * @return 对应的拆分信息，如果不存在则返回null
     */
    private SplitFactBo getSplitFactBo(String orderNo, Map<String, SplitFactBo> splitFactBoMap) {
        if (splitFactBoMap != null && StringUtils.isNotBlank(orderNo)) {
            SplitFactBo splitFactBo = splitFactBoMap.get(orderNo);
            if (splitFactBo != null) {
                SplitFactBo newSplitFactBo = new SplitFactBo();
                BeanUtils.copyProperties(splitFactBo, newSplitFactBo);
                return newSplitFactBo;
            }
        }
        return null;
    }

    /**
     * 转换账单制扣款提交请求
     * <p>
     * 根据任务上下文构建账单制（还享花）人工扣款提交请求对象。
     * </p>
     *
     * @param manualDeductTaskContext 人工扣款任务上下文
     * @return 账单制扣款提交请求对象
     */
    public EnjoySubmitReq convertSTMTDeductSubmitReq(ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = manualDeductTaskContext.getManualDeductTaskRequestBo();
        ManualDeductTaskDetailBo currentManualDeductTaskDetailBo = manualDeductTaskContext.getCurrentManualDeductTaskDetailBo();
        ManualDeductTaskBo manualDeductTaskBo = manualDeductTaskContext.getManualDeductTaskBo();
        CardInfoOutResult.ManualDeductGroup currentDeductGroup = manualDeductTaskContext.getCurrentDeductGroup();
        EnjoySubmitReq req = new EnjoySubmitReq();
        req.setUid(manualDeductTaskContext.getUid());
        req.setIsRequired(manualDeductTaskRequestBo.getUserRequired());
        req.setEntrance(manualDeductTaskRequestBo.getEntrance().name());
        req.setOperator(manualDeductTaskRequestBo.getOperator());
        req.setExtraOperator(manualDeductTaskRequestBo.getExtraOperator());
        DeductTagEnum deductType = Optional.ofNullable(manualDeductTaskContext.getCurrentDeductTag()).orElse(DeductTagEnum.O);
        req.setDeductTag(deductType.name());
        req.setDeductAmount(currentManualDeductTaskDetailBo.getDeductAmount());
        req.setStmtNoList(JSON.parseArray(currentManualDeductTaskDetailBo.getDeductDetail(), String.class));
        req.setTradeType(TradeTypeEnum.STMT.name());
        req.setDeductCardId(currentDeductGroup.getCardId());
        req.setDeductNo(manualDeductTaskBo.getDeductNo());
        req.setBizserial(manualDeductTaskContext.getCurrentSubmitDeductNo());
        return req;
    }

    /**
     * 查询扣款数据记录
     *
     * @param deductNo  扣款流水号
     * @param bizserial 业务流水号
     * @return 扣款数据记录列表
     * @throws CjjClientException 如果记录不存在
     */
    public List<ManualDeductDataRecord> queryManualDeductDataRecord(String deductNo, String bizserial) {
        List<ManualDeductDataRecord> manualDeductDataRecords = manualDeductDataRecordManage.queryManualDeductDataRecordByDeductNo(deductNo, bizserial);
        if (CollectionUtils.isEmpty(manualDeductDataRecords))
            Checker.throwClientException("扣款记录数量不正确");
        return manualDeductDataRecords;
    }

    /**
     * 判断扣款任务详情是否成功
     *
     * @param manualDeductTaskDetailWithBLOBs 扣款任务详情
     * @return 如果状态为成功或部分成功则返回true，否则返回false
     */
    public boolean manualDeductTaskDetailSuccess(ManualDeductTaskDetailWithBLOBs manualDeductTaskDetailWithBLOBs) {
        String status = manualDeductTaskDetailWithBLOBs.getStatus();
        return ManualDeductTaskStatus.SUCCESS.name().equals(status) || ManualDeductTaskStatus.PART_SUCCESS.name().equals(status);
    }

    /**
     * 处理人工扣款Ares提交响应
     * <p>
     * 根据扣款任务详情列表，组装响应结果，
     * 包括订单制和账单制的提交详情。
     * </p>
     *
     * @param manualDeductTaskDetailWithBLOBs 扣款任务详情列表
     * @param manualDeductTaskContext         人工扣款任务上下文
     */
    public void handleManualDeductionAresSubmitResp(List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs, ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductionAresSubmitResp manualDeductionAresSubmitResp = manualDeductTaskContext.getManualDeductionAresSubmitResp();
        manualDeductionAresSubmitResp.setResult(Boolean.TRUE);
        Map<String, List<ManualDeductTaskDetailWithBLOBs>> map = manualDeductTaskDetailWithBLOBs.stream().collect(Collectors.groupingBy(ManualDeductTaskDetailWithBLOBs::getTradeType));
        List<ManualDeductTaskDetailWithBLOBs> orderInfo = map.getOrDefault(TradeTypeEnum.ORDER.name(), new ArrayList<>());
        List<ManualDeductTaskDetailWithBLOBs> stmtInfo = map.getOrDefault(TradeTypeEnum.STMT.name(), new ArrayList<>());
        List<ManualDeductionAresSubmitResp.OrderSubmitDetail> orderSubmitDetailList = orderInfo.stream().map(order -> manualDeductCommonService.buildOrderSubmitDetail(Boolean.TRUE, null, order.getOrderNo())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(manualDeductionAresSubmitResp.getBillSubmitDetails()))
            manualDeductionAresSubmitResp.setResult(Boolean.FALSE);
        if (CollectionUtils.isNotEmpty(stmtInfo)) {
            ManualDeductTaskDetailWithBLOBs manualDeductTaskDetail = stmtInfo.get(0);
            List<String> bills = JSON.parseArray(manualDeductTaskDetail.getDeductDetail(), String.class);
            List<ManualDeductionAresSubmitResp.BillSubmitDetail> billSubmitDetails = bills.stream().map(bill -> manualDeductCommonService.buildBillSubmitDetail(Boolean.TRUE, null, bill)).collect(Collectors.toList());
            manualDeductionAresSubmitResp.setBillSubmitDetails(billSubmitDetails);
        }
        manualDeductionAresSubmitResp.setOrderSubmitDetails(orderSubmitDetailList);
    }


    /**
     * 转换扣款任务请求对象
     *
     * @param manualDeductTaskRequest 扣款任务请求
     * @return 扣款任务请求业务对象
     */
    public ManualDeductTaskRequestBo convertToManualDeductTaskRequestBo(ManualDeductTaskRequest manualDeductTaskRequest) {
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = ManualDeductTaskRequestBo.builder()
                .requestSerial(manualDeductTaskRequest.getRequestSerial())
                .entrance(EnumUtil.fromString(ManualDeductEntranceEnum.class, manualDeductTaskRequest.getEntrance()))
                .requestType(EnumUtil.fromString(ManualDeductRequestTypeEnum.class, manualDeductTaskRequest.getRequestType()))
                .operator(manualDeductTaskRequest.getOperator())
                .extraOperator(manualDeductTaskRequest.getExtraOperator())
                .deductType(EnumUtil.fromString(DeductTagEnum.class, manualDeductTaskRequest.getDeductType()))
                .manualDeductTaskStatus(EnumUtil.fromString(ManualDeductTaskStatus.class, manualDeductTaskRequest.getRequestStatus()))
                .batchNo(manualDeductTaskRequest.getBatchNo())
                .userRequired(manualDeductTaskRequest.getUserRequired()).build();
        log.debug("manualDeductionAresSubmitReq:{}, manualDeductTaskRequestBo:{}", JSON.toJSONString(manualDeductTaskRequest), JSON.toJSONString(manualDeductTaskRequestBo));
        return manualDeductTaskRequestBo;
    }

    /**
     * 转换扣款任务实体为业务对象
     *
     * @param manualDeductTaskWithBLOBs 扣款任务实体
     * @return 扣款任务业务对象
     */
    public ManualDeductTaskBo convertToManualDeductTaskBo(ManualDeductTaskWithBLOBs manualDeductTaskWithBLOBs) {
        ManualDeductTaskBo manualDeductTaskBo = ManualDeductTaskBo.builder()
                .requestSerial(manualDeductTaskWithBLOBs.getRequestSerial())
                .deductNo(manualDeductTaskWithBLOBs.getDeductNo())
                .uid(manualDeductTaskWithBLOBs.getUid())
                .deductAmount(manualDeductTaskWithBLOBs.getDeductAmount())
                .manualDeductTaskStatus(EnumUtil.fromString(ManualDeductTaskStatus.class, manualDeductTaskWithBLOBs.getStatus()))
                .build();
        log.debug("uid:{}, manualDeductTaskBo:{}", manualDeductTaskWithBLOBs.getUid(), JSON.toJSONString(manualDeductTaskBo));
        return manualDeductTaskBo;
    }

    /**
     * 设置扣款响应为失败状态
     *
     * @param manualDeductionAresSubmitResp 扣款响应对象
     * @param requestSerial                 请求流水号
     * @param deductNo                      扣款流水号
     */
    public void failManualDeductionAresSubmitResp(ManualDeductionAresSubmitResp manualDeductionAresSubmitResp, String requestSerial, String deductNo) {
        log.debug("失败人工扣款响应, requestSerial[{}], deductNo[{}]", requestSerial, deductNo);
        manualDeductionAresSubmitResp.setResult(Boolean.FALSE);
        manualDeductionAresSubmitResp.getOrderSubmitDetails().forEach(e -> e.setResult(Boolean.FALSE));
    }

    /**
     * 校验扣款金额是否合法
     * <p>
     * 对于提前结清扣款，必须扣清所有欠款，
     * 校验扣款金额是否满足最小还款金额要求。
     * </p>
     *
     * @param manualDeductTaskContext 扣款任务上下文
     * @throws CjjClientException 如果金额不满足要求
     */
    public void checkAmount(ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskBo manualDeductTaskBo = manualDeductTaskContext.getManualDeductTaskBo();
        ManualDeductTaskRequestBo manualDeductTaskRequestBo = manualDeductTaskContext.getManualDeductTaskRequestBo();
        ManualDeductionAresTrailResp manualDeductionAresTrailResp = manualDeductTaskContext.getManualDeductionAresTrailResp();
        int repayAmountTotal = AmountUtil.null2ZeroAdd(manualDeductionAresTrailResp.getMaxOrderAmount(), manualDeductionAresTrailResp.getMaxBillAmount());
        Checker.checkAndThrowException(repayAmountTotal <= 0, Constants.MANUAL_DEDUCT_TASK_SUBMIT_FAIL_AMOUNT_NOT_ENOUGH);
        if (manualDeductTaskRequestBo.getDeductType() == DeductTagEnum.A) {
            int deductAmount = manualDeductTaskBo.getDeductAmount();
            Checker.checkAndThrowException(deductAmount < repayAmountTotal, Constants.MANUAL_DEDUCT_TASK_SUBMIT_FAIL_DEDUCT_AMOUNT_NOT_ENOUGH);
            Checker.checkAndThrowException(manualDeductTaskBo.getDeductOrderAmount() < manualDeductionAresTrailResp.getMaxOrderAmount(), Constants.MANUAL_DEDUCT_TASK_SUBMIT_FAIL_DEDUCT_AMOUNT_NOT_ENOUGH);
            Checker.checkAndThrowException(manualDeductTaskBo.getDeductBillAmount() < manualDeductionAresTrailResp.getMaxBillAmount(), Constants.MANUAL_DEDUCT_TASK_SUBMIT_FAIL_DEDUCT_AMOUNT_NOT_ENOUGH);

        }
    }

    /**
     * 拆分扣款明细为逾期和未逾期两部分
     * <p>
     * 根据试算结果，将订单和账单按逾期状态拆分为两组扣款明细，
     * 用于分阶段执行扣款。
     * </p>
     *
     * @param manualDeductTaskContext 扣款任务上下文
     * @return 拆分后的扣款明细列表，包含逾期明细和未逾期明细
     * @throws CjjClientException 如果没有可扣款的明细
     */
    public List<DeductDetailBo> splitDeductDetail(ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductionAresTrailResp manualDeductionAresTrailResp = manualDeductTaskContext.getManualDeductionAresTrailResp();
        if (manualDeductionAresTrailResp.getOrderDetails() == null) {
            manualDeductionAresTrailResp.setOrderDetails(Lists.newArrayList());
        }
        if (manualDeductionAresTrailResp.getBillDetails() == null) {
            manualDeductionAresTrailResp.setBillDetails(Lists.newArrayList());
        }
        List<OrderTrailDetail> orderDetailsDeductAble = manualDeductionAresTrailResp.getOrderDetails().stream().filter(OrderTrailDetail::isResult).collect(Collectors.toList());
        List<BillTrailDetail> billDetailsDeductAble = manualDeductionAresTrailResp.getBillDetails().stream().filter(BillTrailDetail::isResult).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderDetailsDeductAble) && CollectionUtils.isEmpty(billDetailsDeductAble)) {
            Checker.throwClientException(Constants.MANUAL_DEDUCT_TASK_SUBMIT_FAIL_NO_DEDUCT_DETAIL);
        }
        DeductDetailBo overdueDeductDetail = getDeductDetail(orderDetailsDeductAble, billDetailsDeductAble, DeductTagEnum.O);
        DeductDetailBo undueDeductDetail = getDeductDetail(orderDetailsDeductAble, billDetailsDeductAble, DeductTagEnum.A);
        List<DeductDetailBo> deductDetailBoList = new ArrayList<>();
        if (overdueDeductDetail != null) {
            deductDetailBoList.add(overdueDeductDetail);
        }
        if (undueDeductDetail != null) {
            deductDetailBoList.add(undueDeductDetail);
        }
        return deductDetailBoList;
    }

    /**
     * 过滤订单试算结果，只保留逾期或未逾期的分期
     *
     * @param orderTrailDetail 订单试算结果
     * @param deductTagEnum    扣款类型，O-逾期，A-未逾期（提前结清）
     * @return 过滤后的订单试算结果
     */
    private OrderTrailDetail filterOverduePlan(OrderTrailDetail orderTrailDetail, DeductTagEnum deductTagEnum) {
        OrderTrailDetail newOrderTrailDetail = new OrderTrailDetail();
        BeanUtils.copyProperties(orderTrailDetail, newOrderTrailDetail);
        if (CollectionUtils.isNotEmpty(newOrderTrailDetail.getPlanInfos())) {
            List<PlanInfo> planInfos = null;
            if (deductTagEnum == DeductTagEnum.O) {
                planInfos = newOrderTrailDetail.getPlanInfos()
                        .stream().filter(planInfo ->
                                DateUtil.compareDate(planInfo.getPmtDueDate(), new Date()) < 0
                        ).collect(Collectors.toList());
            } else if (deductTagEnum == DeductTagEnum.A) {
                planInfos = newOrderTrailDetail.getPlanInfos()
                        .stream().filter(planInfo ->
                                DateUtil.compareDate(planInfo.getPmtDueDate(), new Date()) >= 0
                        ).collect(Collectors.toList());
            }
            newOrderTrailDetail.setPlanInfos(planInfos);
        }
        return newOrderTrailDetail;
    }

    /**
     * 获取指定扣款类型的扣款明细
     *
     * @param orderDetailsDeductAble 可扣款的订单列表
     * @param billDetailsDeductAble  可扣款的账单列表
     * @param deductTagEnum          扣款类型
     * @return 扣款明细Bo，如果没有可扣款明细则返回null
     */
    private DeductDetailBo getDeductDetail(List<OrderTrailDetail> orderDetailsDeductAble, List<BillTrailDetail> billDetailsDeductAble, DeductTagEnum deductTagEnum) {
        DeductDetailBo deductDetailBo = new DeductDetailBo();
        List<DeductDetailBo.OrderInfo> orderInfoList = getOrderInfos(orderDetailsDeductAble, deductTagEnum);
        List<DeductDetailBo.StmtInfo> stmtInfoList = getStmtInfos(billDetailsDeductAble, deductTagEnum);
        if (CollectionUtils.isEmpty(orderInfoList) && CollectionUtils.isEmpty(stmtInfoList)) {
            return null;
        }
        deductDetailBo.setDeductType(deductTagEnum);
        deductDetailBo.setOrderInfos(orderInfoList);
        deductDetailBo.setStmtInfos(stmtInfoList);
        return deductDetailBo;
    }

    /**
     * 获取账单扣款信息列表
     *
     * @param billDetailsDeductAble 可扣款的账单列表
     * @param deductTagEnum         扣款类型
     * @return 账单扣款信息列表
     */
    private List<DeductDetailBo.StmtInfo> getStmtInfos(List<BillTrailDetail> billDetailsDeductAble, DeductTagEnum deductTagEnum) {
        List<BillTrailDetail> filterListStmt = billDetailsDeductAble.stream().filter(e -> filterStmt(e, deductTagEnum)).collect(Collectors.toList());
        return filterListStmt.stream().map(manualDeductConverter::convertStmtInfo).collect(Collectors.toList());
    }

    private List<DeductDetailBo.OrderInfo> getOrderInfos(List<OrderTrailDetail> orderDetailsDeductAble, DeductTagEnum deductTagEnum) {
        List<OrderTrailDetail> filterListOrder = orderDetailsDeductAble.stream().map(e ->filterOverduePlan(e, deductTagEnum)).collect(Collectors.toList());
        filterListOrder.removeIf(e -> CollectionUtils.isEmpty(e.getPlanInfos()));
        return filterListOrder.stream().map(manualDeductConverter::convertOrderInfo).collect(Collectors.toList());
    }

    private boolean filterStmt(BillTrailDetail stmtTrailDetail, DeductTagEnum deductTagEnum) {
        if (deductTagEnum == DeductTagEnum.O) {
            return OverDueStatusEnum.O.name().equals(stmtTrailDetail.getIsOverDue());
        } else {
            return OverDueStatusEnum.N.name().equals(stmtTrailDetail.getIsOverDue()) || OverDueStatusEnum.U.name().equals(stmtTrailDetail.getIsOverDue());
        }
    }

    /**
     * 是否继续扣款
     * @param manualDeductTaskContext 上下文
     * @return true/false
     */
    public boolean isContinueDeductTask(ManualDeductTaskContext manualDeductTaskContext) {
        if (manualDeductTaskContext.getCurrentTaskDetailStatus() != ManualDeductTaskStatus.SUCCESS) {
            // 不全部成功不继续执行
            return false;
        }
        DeductTagEnum nextDeductTag = getNextDeductTagEnum(manualDeductTaskContext.getCurrentDeductTag(), manualDeductTaskContext.getSplitDeductDetails());
        // 下一个扣款类型为空，不继续执行
        return nextDeductTag != null;
    }

    /**
     * 更新任务状态为失败
     * @param requestSerial requestSerial
     * @param deductNo deductNo
     * @param exception ex
     */
    public void updateManualDeductTaskFail(String requestSerial, String deductNo, Exception exception) {
        String message = manualDeductCommonService.getShortMessage(exception.getMessage());
        manualDeductTaskRepository.updateManualDeductTaskStatus(requestSerial, deductNo, ManualDeductTaskStatus.FAILURE, null, message);
    }

    /**
     * 获取拆分信息
     * @param splitDeductDetails 拆分信息
     * @return 拆分信息
     */
    public List<SplitFactBo> getSplitFactBos(List<DeductDetailBo> splitDeductDetails) {
        List<SplitFactBo> splitFactBoList = new ArrayList<>();
        if (CollectionUtils.isEmpty(splitDeductDetails) || CollectionUtils.size(splitDeductDetails) < 2) {
            return splitFactBoList;
        }
        List<String> overDueOrderNo = splitDeductDetails.stream().filter(e -> e.getDeductType() == DeductTagEnum.O).map(DeductDetailBo::getOrderInfos).flatMap(Collection::stream).map(DeductDetailBo.OrderInfo::getOrderNo).collect(Collectors.toList());
        List<String> unDueOrderNo = splitDeductDetails.stream().filter(e -> e.getDeductType() == DeductTagEnum.A).map(DeductDetailBo::getOrderInfos).flatMap(Collection::stream).map(DeductDetailBo.OrderInfo::getOrderNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(overDueOrderNo) || CollectionUtils.isEmpty(unDueOrderNo)) {
            return splitFactBoList;
        }
        ArrayList<String> splitOrders = new ArrayList<>(CollectionUtils.intersection(overDueOrderNo, unDueOrderNo));
        return splitOrders.stream().map(order -> buildSplitFactBo(CollectionUtil.newArrayList(order), DeductTagEnum.O, null)).collect(Collectors.toList());
    }

    private SplitFactBo buildSplitFactBo(List<String> orders, DeductTagEnum deductTagEnum, String dependentSerial) {
        SplitFactBo splitFactBo = new SplitFactBo();
        splitFactBo.setDeductTag(deductTagEnum);
        splitFactBo.setOrderList(orders);
        splitFactBo.setDependentSerial(dependentSerial);
        return splitFactBo;
    }

    public Map<String, SplitFactBo> getSplitFactBosMap(List<DeductDetailBo> splitDeductDetails) {
        List<SplitFactBo> splitFactBos = getSplitFactBos(splitDeductDetails);
        // 如果有重复的 order，保留现有的
        return splitFactBos.stream()
                .flatMap(bo -> bo.getOrderList().stream()
                        .map(order -> new AbstractMap.SimpleEntry<>(order, bo)))
                .collect(Collectors.toMap(
                        AbstractMap.SimpleEntry::getKey,
                        AbstractMap.SimpleEntry::getValue,
                        (existing, replacement) -> existing // 如果有重复的 order，保留现有的
                ));

    }

    public void updateSplitFactBoInfo(String orderNo, ManualDeductTaskContext manualDeductTaskContext, ManualDeductTaskStatus currentTaskDetailStatus) {
        Map<String, SplitFactBo> splitFactBoMap = manualDeductTaskContext.getSplitFactBoMap();
        if(splitFactBoMap == null || !splitFactBoMap.containsKey(orderNo) || currentTaskDetailStatus != ManualDeductTaskStatus.SUCCESS) {
            return;
        }
        SplitFactBo splitFactBo = splitFactBoMap.get(orderNo);
        ManualDeductDataRecord manualDeductDataRecord = queryManualDeductDataRecord(manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentSubmitDeductNo()).get(0);
        String deductExecNo = manualDeductDataRecord.getDeductExecNo();
        splitFactBo.setDependentSerial(deductExecNo);
        splitFactBo.setDeductTag(DeductTagEnum.A);


    }
}
