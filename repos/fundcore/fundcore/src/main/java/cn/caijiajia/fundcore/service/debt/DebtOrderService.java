package cn.caijiajia.fundcore.service.debt;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.TrustDebtBalanceResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ErrorResponse.DEBT_TRANSFER_CHECK_ERROR_MSG;
import static cn.caijiajia.fundcore.constant.ErrorResponse.DEBT_TRANSFER_QUERY_BALANCE_ERROR_CODE;

/**
 * 债转订单处理
 */
@Slf4j
@Service
public class DebtOrderService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private List<DebtOrderFilterHandler> debtOrderFilterHandlers;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private DebtOrderService debtOrderService;

    @Autowired
    private ClearingRepayRepository clearingRepayRepository;

    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private Configs configs;

    private static final String CURRENT_DAY_DEBT_BALANCE_REDIS_KEY = "trust:%s_day:%s_debtbalance";

    /**
     * 债转文件生成开始时间
     */
    private static final String DEBT_APPLY_FILE_START_TIME_KEY = "trust:%s_starttime:%s";

    private static final String REPAY_CHECK_FAIL = "还款校验不通过";
    private static final String COLON = ":";

    /**
     * 查询债转余额，并将余额设置到缓存，缓存24小时
     * @param bankCode 资方
     * @return 债转余额
     */
    public Long queryDebtBalance(String bankCode) {
        JSONObject dataJson = new JSONObject();
        // 封装网关参数
        dataJson.put(GwParamKeyConstant.BANK, bankCode);
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, UUID.randomUUID());

        // 调用网关
        TrustDebtBalanceResult resp = fundGatewayAdaptor.sendMsg(bankCode, TransCodeEnum.TRUST_DEBT_BALANCE, JSON.toJSONString(dataJson), TrustDebtBalanceResult.class);

        if (resp == null || !StatusEnum.SUCCESS.equals(resp.getStatus())) {
            throw new CjjClientException(DEBT_TRANSFER_QUERY_BALANCE_ERROR_CODE);
        }

        return resp.getDebtBalance().longValue();

    }



    /**
     * 获取指定资金包的还款规则配置，若首次获取失败则尝试休眠后重试。
     * 若重试后仍无法获取，则抛出系统异常。/**
     * 处理并准备债转订单，包括读取文件、筛选符合条件的订单、排序并执行债转操作。
     *
     * <p>该方法主要完成以下功能：
     * 1. 从指定路径读取债转DP文件；
     * 2. 解析文件内容并封装为对象；
     * 3. 根据条件筛选出可债转的订单；
     * 4. 对筛选后的订单按金额排序；
     * 5. 扣除可用债转金额并更新订单状态。
     *
     * @param debtAssetIdList     资金包ID集合
     * @param transferInBank  债转转入资方
     * @param bucketName  OSS桶名
     * @param ossPath     OSS文件路径
     * @return 处理后的订单列表
     */
    public List<DebtTransferContext> processAndPrepareDebtOrders(List<String> debtAssetIdList, String transferInBank, String bucketName, String ossPath) {

        List<StageOrderInfo> stageOrderInfos = readAndParseDebtOriginFiles(bucketName, ossPath);
        if (CollectionUtils.isEmpty(stageOrderInfos)) {
            log.info("无待处理订单文件，bucketName {}, ossPatch {}", bucketName, ossPath);
            return null;
        }

        // 清除当天预代偿的数据，重复执行
        debtOrderService.clearMarked(new Date(),DbKeyThreadlocalStore.getBankThreadLocal(), DebtTransferLabelEnum.TRANSFER_PRE.name(), null);

        // 获取债转余额
        Long debtBalance = debtOrderService.queryDebtBalance(transferInBank);

        List<DebtTransferContext> finalDebtTransferOrderList = new ArrayList<>();

        debtAssetIdList.forEach(assetId -> {

            FundConfigFundRepayRule fundConfigFundRepayRule = getFundRepayRule(assetId);
            List<DebtTransferContext> matchDebtConditionOrderList = filterValidDebtOrders(stageOrderInfos, fundConfigFundRepayRule, assetId);
            List<DebtTransferContext> debtTransferOrderList = processAndApplyDebtOrders(matchDebtConditionOrderList, debtBalance);
            Optional.of(debtTransferOrderList).ifPresent(finalDebtTransferOrderList::addAll);
        });

        return finalDebtTransferOrderList;
    }

    /**
     * 债转确认订单处理 处理成功返回true
     * @param debtTransferInBank    转入资方
     * @param debtTransferInAssetId 转入资金包
     * @param bucketName  桶名
     * @param ossPath     路径
     */
    public void debtTransferConfirmationProcessor(String debtTransferInBank, String debtTransferInAssetId, String bucketName,
                                                  String ossPath, Date debtTransferDate) {
        List<DebtConfirmation> debtConfirmationList = readAndParseDebtConfirmFiles(bucketName, ossPath);
        if (CollectionUtils.isEmpty(debtConfirmationList)) {
            // 如果有债转 且文件为空则抛出异常
            if (hasTransferOrder()) {
                log.info("有债转，无债转确认文件，日期{}", DateUtils.dateToString(debtTransferDate, DateStyle.YYYYMMDD));
                throw new CjjClientException(ErrorResponse.DEBT_TRANSFER_CONFIRM_FILE_IS_EMPTY_CODE, ErrorResponse.DEBT_TRANSFER_CONFIRM_FILE_IS_EMPTY_MSG);
            }
            log.info("债转确认文件为空文件，bucketName {}, ossPatch {}", bucketName, ossPath);
            return;
        }

        debtConfirmationList.stream()
                // 过滤确认结果为成功
                .filter(debtConfirmation -> debtConfirmation.getResult().equals("01"))
                .forEach(debtConfirmation -> {
                    StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByLoanReceiptNo(debtConfirmation.getLoanReceiptNo());
                    debtOrderService.debtOrderTransferOutHandler(debtTransferInBank, debtTransferInAssetId, stageOrder, debtTransferDate);
                });
    }


    /**
     * 是否有债转订单
     *
     * @return boolean
     */
    private boolean hasTransferOrder() {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andDebtTransferLabelEqualTo(DebtTransferLabelEnum.TRANSFER_PRE.name())
                .andTransferDateEqualTo(new DateTime().withTimeAtStartOfDay().toDate());
        List<StageOrder> stageOrdersByExample = stageOrderService.getStageOrdersByExample(stageOrderExample);
        return stageOrdersByExample != null && stageOrdersByExample.size() > 0;
    }

    /**
     * 逐笔处理每笔债转订单
     * @param debtTransferInBank    债转转入资方
     * @param debtTransferInAssetId 债转转入资金包
     * @param stageOrder  处理的订单
     */
    @Transactional
    public void debtOrderTransferOutHandler(String debtTransferInBank, String debtTransferInAssetId, StageOrder stageOrder, Date debtTransferDate) {
        if (!DebtTransferLabelEnum.TRANSFER_PRE.name().equals(stageOrder.getDebtTransferLabel())) {
            log.warn("订单非预债转{}, {}", stageOrder.getLoanReceiptNo(), stageOrder.getBizSerial());
            return;
        }

        // 修改订单转让
        StageOrder updateStageOrder = new StageOrder();
        updateStageOrder.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_OUT.name());
        updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.name());
        updateStageOrder.setTransferDate(debtTransferDate);
        stageOrderService.updateOrderByOrderNo(updateStageOrder, stageOrder.getStageOrderNo());

        // repayPlan
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());

        // 更新在债转期间发生还款的数据 (将bank 由西藏改为中诚)
        updateInDebtTransferRepayData(stageOrder, repayPlanItemBos);

        // 转出分期
        List<RepayPlanItemBo> debtTransferOutRepayPlanItemBos = repayPlanItemBos.stream()
                .filter(repayPlanItemBo -> DebtTransferLabelEnum.TRANSFER_PRE.name().equals(repayPlanItemBo.getDebtTransferLabel()))
                .map(repayPlanItemBo -> {
                    RepayPlanItemBo updatedBo = new RepayPlanItemBo();
                    // 复制原有对象属性
                    BeanUtils.copyProperties(repayPlanItemBo, updatedBo);
                    updatedBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                    updatedBo.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_OUT.name());
                    updatedBo.setDebtTransferDate(debtTransferDate);
                    return updatedBo;
                })
                .collect(Collectors.toList());
        // 修改repay_plan 并 发送快照事件
        clearingRepayRepository.updateRepayPlanByTransferOut(debtTransferOutRepayPlanItemBos, repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity())));

        // stagePlan
        List<StagePlan> stagePlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        List<Integer> updateStageNoList = stagePlans.stream()
                .filter(stagePlan -> stagePlan.getDebtTransferLabel().equals(DebtTransferLabelEnum.TRANSFER_PRE.name()))
                .map(StagePlan::getStageNo)
                .collect(Collectors.toList());

        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        updateStagePlan.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_OUT.name());
        updateStagePlan.setDebtTransferDate(debtTransferDate);

        StagePlanExample example = new StagePlanExample();
        example.createCriteria()
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andStageNoIn(updateStageNoList)
                .andFundEqualTo(stageOrder.getFund());

        stagePlanService.updateStagePlanSelective(updateStagePlan, example);

        // 新增中诚订单和分期 并 发送快照事件

        StageOrder debtTransferStageOrder = new StageOrder();
        BeanUtils.copyProperties(stageOrder, debtTransferStageOrder);
        debtTransferStageOrder.setId(null);
        debtTransferStageOrder.setCreatedAt(null);
        debtTransferStageOrder.setUpdatedAt(null);
        debtTransferStageOrder.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_IN.name());
        debtTransferStageOrder.setTransferDate(debtTransferDate);
        debtTransferStageOrder.setFund(debtTransferInBank);
        debtTransferStageOrder.setAssetId(debtTransferInAssetId);
        stageOrderService.insertSelective(debtTransferStageOrder);

        // repayPlanItemBo
        List<RepayPlanItemBo> zctrustRepayPlanItemLists = repayPlanItemBos.stream().map(repayPlanItemBo -> {
            RepayPlanItemBo updatedBo = new RepayPlanItemBo();
            // 复制原有对象属性
            BeanUtils.copyProperties(repayPlanItemBo, updatedBo);
            if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlanItemBo.getFundStatus()
                    && !Objects.equals(DebtTransferLabelEnum.TRANSFER_PRE.name(), repayPlanItemBo.getDebtTransferLabel())) {
                updatedBo.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_IN_PAID.name());
            } else {
                updatedBo.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_IN.name());
            }
            updatedBo.setOrderId(debtTransferStageOrder.getId().longValue());
            updatedBo.setDebtTransferDate(debtTransferDate);
            updatedBo.setActualLabel(null);
            updatedBo.setDueLabel(null);
            updatedBo.setVersion(-1);
            updatedBo.setFund(debtTransferInBank);
            updatedBo.setAssetId(debtTransferInAssetId);
            return updatedBo;
        }).collect(Collectors.toList());

        clearingRepayRepository.saveRepayPlanByTransferIn(zctrustRepayPlanItemLists);

        // stagePlan
        List<StagePlan> zctrustStagePlan = stagePlans.stream().map(stagePlan -> {
            StagePlan updatedStagePlan = new StagePlan();
            BeanUtils.copyProperties(stagePlan, updatedStagePlan);
            if (StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())
                    && !Objects.equals(DebtTransferLabelEnum.TRANSFER_PRE.name(), stagePlan.getDebtTransferLabel())) {
                updatedStagePlan.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_IN_PAID.name());
            } else {
                updatedStagePlan.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_IN.name());
            }
            updatedStagePlan.setDebtTransferDate(debtTransferDate);
            updatedStagePlan.setId(null);
            updatedStagePlan.setCreatedAt(null);
            updatedStagePlan.setUpdatedAt(null);
            updatedStagePlan.setFund(debtTransferInBank);
            updatedStagePlan.setAssetId(debtTransferInAssetId);
            return updatedStagePlan;
        }).collect(Collectors.toList());

        stagePlanService.insertStagePlanSelective(zctrustStagePlan);
    }

    /**
     * 更新在债转期间发生还款的数据
     *
     * @param stageOrder 阶段顺序
     * @param repayPlanItemBos repayPlanItemBos
     */
    private void updateInDebtTransferRepayData(StageOrder stageOrder ,List<RepayPlanItemBo> repayPlanItemBos) {
        try {
            updateInDebtTransferRepayDetailLog(repayPlanItemBos);
            updateInDebtTransferRepayTransLog(stageOrder, repayPlanItemBos);
        } catch (Exception e) {
            log.error("更新在债转期间发生还款的数据异常", e);
        }
    }

    /**
     * 债务转移偿还详细信息日志中更新
     *
     * @param repayPlanItemBos repayPlanItemBos
     */
    private void updateInDebtTransferRepayDetailLog(List<RepayPlanItemBo> repayPlanItemBos) {
        Map debtConfig = JSON.parseObject(configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal())
                .get("debtConfig").toString(), Map.class);
        String debtTransferInBank = debtConfig.get("debtTransferInBank").toString();
        String debtTransferInAssetId = debtConfig.get("debtTransferInAssetId").toString();
        Map<String, List<Integer>> stageOrderNoStageNoListMap = repayPlanItemBos.stream()
                .filter(repayPlanItemBo -> DebtTransferLabelEnum.TRANSFER_PRE.name().equals(repayPlanItemBo.getDebtTransferLabel()))
                .collect(Collectors.groupingBy(RepayPlanItemBo::getStageOrderNo,
                        Collectors.mapping(RepayPlanItemBo::getStageNo, Collectors.toList())));
        stageOrderNoStageNoListMap.forEach((stageOrderNo, stageNoList) ->
                repayDetailLogService.updateDetailLogBankAndAssetIdByStageNoAndOrderNo(stageNoList, stageOrderNo,
                        debtTransferInBank, debtTransferInAssetId)
        );
    }

    /**
     * 债务转移偿还交易日志中更新
     *
     * @param stageOrder 阶段顺序
     * @param repayPlanItemBos repayPlanItemBos
     */
    private void updateInDebtTransferRepayTransLog(StageOrder stageOrder, List<RepayPlanItemBo> repayPlanItemBos) {
        Map debtConfig = JSON.parseObject(configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal())
                .get("debtConfig").toString(), Map.class);
        String debtTransferInBank = debtConfig.get("debtTransferInBank").toString();
        String debtTransferInAssetId = debtConfig.get("debtTransferInAssetId").toString();
        Integer minStageNo = repayPlanItemBos.stream().filter(repayPlanItemBo ->
                DebtTransferLabelEnum.TRANSFER_PRE.name().equals(repayPlanItemBo.getDebtTransferLabel())
        ).min(Comparator.comparingInt(RepayPlanItemBo::getStageNo)).map(RepayPlanItemBo::getStageNo).orElse(0);

        Integer maxStageNo = repayPlanItemBos.stream().filter(repayPlanItemBo ->
                DebtTransferLabelEnum.TRANSFER_PRE.name().equals(repayPlanItemBo.getDebtTransferLabel())
        ).max(Comparator.comparingInt(RepayPlanItemBo::getStageNo)).map(RepayPlanItemBo::getStageNo).orElse(0);

        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andBeginStageGreaterThanOrEqualTo(minStageNo)
                .andEndStageLessThanOrEqualTo(maxStageNo)
                .andTransTypeEqualTo(TransCodeEnum.REPAY.name())
                .andMerchDateEqualTo(new DateTime().withTimeAtStartOfDay().toDate())
                .andResultEqualTo(StatusEnum.FAILED.name());
        List<TransLog> transLogs = transLogService.selectTransLogsWithBlobs(transLogExample);
        transLogs.forEach(transLog -> {
            if (StringUtils.isNotBlank(transLog.getRespInfo())) {
                RepayResult repayResult = JSON.parseObject(transLog.getRespInfo(), RepayResult.class);
                if (Objects.equals(repayResult.getRetMsg(), REPAY_CHECK_FAIL + COLON + DEBT_TRANSFER_CHECK_ERROR_MSG)) {
                    TransLog newTransLog = new TransLog();
                    newTransLog.setBank(debtTransferInBank);
                    newTransLog.setAssetId(debtTransferInAssetId);
                    newTransLog.setTransSerial(transLog.getTransSerial());
                    transLogService.updateByPrimaryKeySelective(newTransLog);
                }
            }
        });
    }


    /**
     * 读取并解析DP产出的债转OSS文件内容。
     *
     * @param bucketName  OSS桶名
     * @param ossPath     OSS文件路径
     * @return 解析后的StageOrderInfo列表
     */
    private List<StageOrderInfo> readAndParseDebtOriginFiles(String bucketName, String ossPath) {
        return s3FileTransferService.processFiles(bucketName, ossPath, initializeDebtOriginFileIndexMap(), StageOrderInfo.class);
    }

    /**
     * 读取并解析资方提供的债转确认文件内容。
     *
     * @param bucketName  OSS桶名
     * @param ossPath     OSS文件路径
     * @return 解析后的StageOrderInfo列表
     */
    private List<DebtConfirmation> readAndParseDebtConfirmFiles(String bucketName, String ossPath) {
        String[] fileNames = new String[]{"orderProjectNo", "debtTransferPoolProjectNo", "creditApplyNo", "loanReceiptNo", "result"};

        return s3FileTransferService.processFiles(bucketName, ossPath, initializeFileIndexMap(fileNames), DebtConfirmation.class);
    }


    /**
     * 筛选出符合条件的债转订单。
     *
     * @param stageOrderInfos      解析后的订单信息列表
     * @param fundConfigFundRepayRule 资金配置中心还款规则
     * @return 符合债转条件的上下文列表
     */
    private List<DebtTransferContext> filterValidDebtOrders(List<StageOrderInfo> stageOrderInfos, FundConfigFundRepayRule fundConfigFundRepayRule, String assetId) {
        List<DebtTransferContext> debtTransferOrderList = new ArrayList<>();

        stageOrderInfos.forEach(stageOrderInfo -> {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderInfo.getStageOrderNo());
            // 标 + 时间（7-14）
            List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getId().longValue());

            DebtTransferContext context = DebtTransferContext.builder()
                    .assetId(assetId)
                    .stageOrder(stageOrder)
                    .fundConfigFundRepayRule(fundConfigFundRepayRule)
                    .originRepayPlanItemBoList(repayPlanItemBos)
                    .build();

            boolean shouldProcessOrder = shouldDebtTransferOrder(context);
            if (shouldProcessOrder) {
                debtTransferOrderList.add(context);
            }
        });

        return debtTransferOrderList;
    }

    /**
     * 对筛选后的债转订单进行排序并执行扣除操作。
     *
     * @param debtTransferOrderList 符合债转条件的上下文列表
     * @return 处理后的订单列表
     */
    private List<DebtTransferContext> processAndApplyDebtOrders(List<DebtTransferContext> debtTransferOrderList, Long debtBanlance) {
        List<DebtTransferContext> finalDebtOrderList = new ArrayList<>();
        // 对满足债转的订单，按债转金额进行排序
        debtTransferOrderList.sort(Comparator.comparing(DebtTransferContext::getDebtTotalAmount).reversed());

        for (DebtTransferContext context : debtTransferOrderList) {
            int requiredAmount = context.getDebtTotalAmount();

            if (debtBanlance > 0 && debtBanlance >= requiredAmount) {
                debtBanlance -= requiredAmount;

                debtOrderService.updateDebtOrderAndPlans(context);

                finalDebtOrderList.add(context);
            }
        }

        log.info("债转余额判断，债转余额{},请求订单{}，满足余额订单{}", debtBanlance, debtTransferOrderList.size(), finalDebtOrderList.size());
        return finalDebtOrderList;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void updateDebtOrderAndPlans(DebtTransferContext context) {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_PRE.name());
        // 使用更精确的时间API
        LocalDateTime transferDateTime = LocalDateTime.now();
        stageOrder.setTransferDate(Date.from(transferDateTime.atZone(ZoneId.systemDefault()).toInstant()));

        // 打预债转标
        stageOrderService.updateOrderByOrderNo(stageOrder, context.getStageOrder().getStageOrderNo());

        // repayPlan
        List<RepayPlanItemBo> updateRepayPlanItemBos = Optional.ofNullable(context.getDebtRepayPlanItemBoList()).orElse(Collections.emptyList())
                .stream().map(v -> {
                    RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
                    repayPlanItemBo.setOrderId(v.getOrderId());
                    repayPlanItemBo.setStageOrderNo(v.getStageOrderNo());
                    repayPlanItemBo.setStagePlanNo(v.getStagePlanNo());
                    repayPlanItemBo.setStageNo(v.getStageNo());
                    repayPlanItemBo.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_PRE.name());
                    repayPlanItemBo.setDebtTransferDate(new Date());
                    repayPlanItemBo.setFund(v.getFund());
                    return repayPlanItemBo;
                }).collect(Collectors.toList());
        repayPlanService.updateRepayPlan(updateRepayPlanItemBos);

        // stagePlan
        StagePlan stagePlan = new StagePlan();
        stagePlan.setDebtTransferLabel(DebtTransferLabelEnum.TRANSFER_PRE.name());
        stagePlan.setDebtTransferDate(new Date());

        StagePlanExample example = new StagePlanExample();

        context.getDebtRepayPlanItemBoList().forEach(v -> {
            example.clear(); // 复用example对象，先清除之前的条件
            example.createCriteria().andStageOrderNoEqualTo(v.getStageOrderNo())
                    .andStageNoEqualTo(v.getStageNo())
                    .andStagePlanNoEqualTo(v.getStagePlanNo())
                    .andFundEqualTo(v.getFund());
            stagePlanService.updateStagePlanSelective(stagePlan, example);
        });
    }

    /**
     @param     assetId 资产包
     *@return FundConfigFundRepayRule 还款规则配置对象
     *@throws CjjClientException 当无法获取还款规则时抛出系统异常
     */
    private FundConfigFundRepayRule getFundRepayRule(String assetId) {
        return fundConfigService.getFundConfigFundRepayRuleByConfplus(DbKeyThreadlocalStore.getBankThreadLocal(), assetId);
    }

    /**
     * 判断该笔订单是否需要债转
     * @param contextParam 上下文参数
     * @return boolean true满足债转订单，false不需要债转订单
     */
    private boolean shouldDebtTransferOrder(DebtTransferContext contextParam) {
        StageOrder stageOrder = contextParam.getStageOrder();

        // 如果订单已经债转，则不处理
        if (DebtTransferLabelEnum.TRANSFER_PRE.name().equals(stageOrder.getDebtTransferLabel())
                || DebtTransferLabelEnum.TRANSFER_OUT.name().equals(stageOrder.getDebtTransferLabel())) {
            log.info("订单转让标签已为预债转或转出{},{}", stageOrder.getStageOrderNo(), stageOrder.getBizSerial());
            return false;
        }

        // 执行过滤处理器
        if (!executeFilterHandlers(contextParam)) {
            return false;
        }

        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        // 获取未打实标的最小还款计划
        RepayPlanItemBo repayPlanItemBo = findFirstUnActualLabelRepayPlan(repayPlanItemBos);
        if (repayPlanItemBo == null) {
            return false;
        }

        // 还款时间是否早于债转申请时间
//        if (isRepaymentTimeBeforeDebtApplyTime(repayPlanItemBo, contextParam)) {
//            log.info("还款时间早于债转申请时间{}", repayPlanItemBo.getStageOrderNo());
//            return false;
//        }

        // 计算债转金额
        Integer debtStartStageNo = repayPlanItemBo.getStageNo();

        List<RepayPlanItemBo> debtRepayItemBo = repayPlanItemBos.stream()
                .filter(itemBo -> itemBo.getStageNo() >= debtStartStageNo).collect(Collectors.toList());
        // 债转分期
        contextParam.setDebtRepayPlanItemBoList(debtRepayItemBo);

        // 剩余未还总本金
        int remainTotalPrincipal = debtRepayItemBo.stream().mapToInt(RepayPlanItemBo::getDuePrincipal).sum();
        contextParam.setDebtTotalPrincipal(remainTotalPrincipal);

        Date useDaysStartDate = determineUseDaysStartDate(repayPlanItemBos, stageOrder, debtStartStageNo);
        if (useDaysStartDate == null) {
            log.warn("起始日期为空，无法计算占用天数");
            return false;
        }

        // 占用天数
        int usedDays = DateUtils.getIntervalDays(useDaysStartDate, new Date());
        if (stageOrder.getGuaranteeFeePointcut() == null) {
            log.warn("订单没有保费切割点{}", stageOrder.getStageOrderNo());
            return false;
        }

        // 债转利息
//        BigDecimal debtInterest = BigDecimal.valueOf(remainTotalPrincipal)
//                .multiply(BigDecimal.valueOf(usedDays))
//                .multiply(stageOrder.getGuaranteeFeePointcut().divide(BigDecimal.valueOf(100)).divide(new BigDecimal(360), 15, RoundingMode.HALF_UP))
//                .setScale(0, RoundingMode.HALF_UP);
//        contextParam.setDebtTotalInterest(debtInterest.intValue());

        // 债转总金额
        contextParam.setDebtTotalAmount(remainTotalPrincipal);

        return true;
    }

    /**
     * 执行所有支持的债务订单过滤器。
     */
    private boolean executeFilterHandlers(DebtTransferContext contextParam) {
        List<DebtOrderFilterHandler> orderFilterHandlers = debtOrderFilterHandlers.stream()
                .filter(v -> contextParam.getAssetId().equals(contextParam.getStageOrder().getAssetId()))
                .sorted(Comparator.comparing(DebtOrderFilterHandler::getOrder))
                .collect(Collectors.toList());

        for (DebtOrderFilterHandler orderFilterHandler : orderFilterHandlers) {
            if (!orderFilterHandler.handle(contextParam)) {
                log.info("订单{}，流水号{}不支持债转，规则类{}", contextParam.getStageOrder().getStageOrderNo(), contextParam.getStageOrder().getBizSerial(), orderFilterHandler.getClass());
                return false;
            }
        }
        return true;
    }

    /**
     * 查找第一个实标为空的还款计划项。
     */
    private RepayPlanItemBo findFirstUnActualLabelRepayPlan(List<RepayPlanItemBo> repayPlanItemBos) {
        Optional<RepayPlanItemBo> firstOptional = repayPlanItemBos.stream()
                .filter(itemBo -> itemBo.getActualLabel() == null)
                .min(Comparator.comparing(RepayPlanItemBo::getStageNo));

        if (!firstOptional.isPresent()) {
            log.warn("未找到实标为空的还款计划");
            return null;
        }
        return firstOptional.get();
    }

    /**
     * 确定占用天数的起始日期。
     */
    private Date determineUseDaysStartDate(List<RepayPlanItemBo> repayPlanItemBos, StageOrder stageOrder, Integer debtStartStageNo) {
        if (debtStartStageNo == 1) {
            return stageOrder.getBizDate();
        } else {
            Optional<RepayPlanItemBo> previousOptional = repayPlanItemBos.stream()
                    .filter(itemBo -> itemBo.getStageNo() == debtStartStageNo - 1)
                    .findFirst();

            if (!previousOptional.isPresent()) {
                log.warn("未找到上一期的还款计划，期数:{}", debtStartStageNo - 1);
                return null;
            }
            return previousOptional.get().getAgreedRepayDate();
        }
    }

    private String buildRedisKey(String keyTemplate, String assetId) {
        String dateString = DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD);
        return String.format(keyTemplate, assetId, dateString);
    }

    private String buildDebtBalanceRedisKey(String bank) {
        return buildRedisKey(CURRENT_DAY_DEBT_BALANCE_REDIS_KEY, bank);
    }

    public String buildDebtFileStartTimeRedisKey(String assetId) {
        return buildRedisKey(DEBT_APPLY_FILE_START_TIME_KEY, assetId);
    }

    public void setDebtFileStartTimeRedisKey(List<String> debtAssetIdList) {
        debtAssetIdList.forEach(assetId -> {
            String debtFileStartTimeRedisKey = buildDebtFileStartTimeRedisKey(assetId);
            // 设置缓存
            redisSerivce.set(debtFileStartTimeRedisKey, "true", 1, TimeUnit.DAYS);
        });
    }

    public void deleteDebtFileStartTimeRedisKey(List<String> debtAssetIdList) {
        String[] keys = debtAssetIdList.stream()
                .map(this::buildDebtFileStartTimeRedisKey)
                .toArray(String[]::new);
        redisSerivce.delete(keys);
    }

    /**
     * 清理标记
     * @param clearDate  抹除时间
     * @param debtTransferOutBank 抹除原标记
     */
    @Transactional
    public void clearMarked(Date clearDate, String debtTransferOutBank, String debtTransferLabel, List<StageOrder> inputStageOrders) {
        List<StageOrder> stageOrderList = inputStageOrders;
        if (CollectionUtils.isEmpty(stageOrderList)) {
            StageOrderExample stageOrderExample = new StageOrderExample();
            stageOrderExample.createCriteria()
                    .andDebtTransferLabelEqualTo(debtTransferLabel)
                    .andTransferDateEqualTo(DateUtils.getStartTimeOfDay(clearDate))
                    .andFundEqualTo(debtTransferOutBank);

            stageOrderList = stageOrderService.getStageOrdersByExample(stageOrderExample);
        }

        if (CollectionUtils.isEmpty(stageOrderList)) {
            log.info("抹掉订单为空:{}, {}", clearDate, debtTransferOutBank);
            return;
        }

        log.info("抹掉待处理订单数:{}, {}", stageOrderList.size(), JSON.toJSONString(stageOrderList));
        if (!CollectionUtils.isEmpty(stageOrderList)) {
            stageOrderList.forEach(stageOrder -> {
                // 订单
                stageOrderService.clearStageDebtInfo(debtTransferOutBank, stageOrder.getId().longValue());

                // 分期计划
                RepayPlanExample example = new RepayPlanExample();
                example.createCriteria()
                        .andDebtTransferLabelEqualTo(debtTransferLabel)
                        .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                        .andFundEqualTo(debtTransferOutBank);

                List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listByExample(example);
                log.info("抹掉待处理repay_plan数:{}, {}", repayPlanItemBos.size(), JSON.toJSONString(repayPlanItemBos));
                if (!CollectionUtils.isEmpty(repayPlanItemBos)) {
                    repayPlanItemBos.forEach(repayPlanItemBo ->
                            repayPlanService.clearDebtInfo(repayPlanItemBo.getFund(), repayPlanItemBo.getRepayPlanId())
                    );
                }

                StagePlanExample stagePlanExample = new StagePlanExample();
                stagePlanExample.createCriteria().andFundEqualTo(debtTransferOutBank)
                        .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                        .andDebtTransferLabelEqualTo(debtTransferLabel);
                List<StagePlan> stagePlanList = stagePlanService.selectByExample(stagePlanExample);
                log.info("抹掉待处理stage_plan数:{}, {}", stagePlanList.size(), JSON.toJSONString(stagePlanList));
                if (!CollectionUtils.isEmpty(stagePlanList)) {
                    stagePlanList.forEach(stagePlan ->
                            stagePlanService.clearDebtInfo(stagePlan.getFund(), stagePlan.getId().longValue())
                    );
                }

            });

        }

    }

    private Map<String, Integer> initializeDebtOriginFileIndexMap() {
        // 创建一个初始容量为8的HashMap对象，用于存储字段名称和其对应的索引值
        Map<String, Integer> indexMap = new HashMap<>(8);

        // 为每个字段指定其索引值
        indexMap.put("stageOrderNo", 0);
        indexMap.put("uid", 1);

        // 返回包含字段与索引值映射关系的Map对象
        return indexMap;
    }

    public Map<String, Integer> initializeFileIndexMap(String[] fieldNames) {
        Map<String, Integer> fieldOrderMap = new LinkedHashMap<>();

        for (int i = 0; i < fieldNames.length; i++) {
            fieldOrderMap.put(fieldNames[i], i);
        }
        return fieldOrderMap;
    }

    /**
     * 订单信息
     */
    @Data
    public static class StageOrderInfo {
        /**
         * 订单号
         */
        private String stageOrderNo;

        /**
         * uid
         */
        private String uid;

    }

    /**
     * 债转确认文件
     */
    @Data
    public static class DebtConfirmation {
        /**
         * 订单所属项目编号
         */
        private String orderProjectNo;

        /**
         * 承接池项目编号
         */
        private String debtTransferPoolProjectNo;

        /**
         * 授信编号
         */
        private String creditApplyNo;

        /**
         * 借据号
         */
        private String loanReceiptNo;

        /**
         * 状态 00：失败 01：成功
         */
        private String result;
    }

}
