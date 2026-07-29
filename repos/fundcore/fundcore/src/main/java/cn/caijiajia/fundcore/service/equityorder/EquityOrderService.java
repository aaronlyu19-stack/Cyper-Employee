package cn.caijiajia.fundcore.service.equityorder;

import cn.caijiajia.bankgateway.common.bo.EquityOrderInfoBo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.EquityOrderInfoReq;
import cn.caijiajia.bankgateway.common.resp.EquityOrderInfoResp;
import cn.caijiajia.fundcore.bo.common.EquityNotifyCallBackBo;
import cn.caijiajia.fundcore.bo.common.FundEquityOrderInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.equity.EquityExtendInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.CommRespCode;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.equity.EquityStatus;
import cn.caijiajia.fundcore.infrustracture.mq.producer.EquityProducer;
import cn.caijiajia.fundcore.repository.EquityOrderLogRepository;
import cn.caijiajia.fundcore.repository.EquityOrderRepository;
import cn.caijiajia.fundcore.repository.EquityRepayPlanRepository;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 权益订单服务类
 *
 * @auth ：majc
 * @date ：2025/6/19
 **/
@Slf4j
@Service
public class EquityOrderService {


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private EquityOrderLogRepository equityOrderLogRepository;
    @Autowired
    private EquityRepayPlanRepository equityRepayPlanRepository;
    @Autowired
    private EquityOrderRepository equityOrderRepository;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private EquityProducer equityProducer;
    @Autowired
    protected FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;


    private static final String EQUITY_ORDER_NOTIFY_LOCK_KEY = "EQUITY_ORDER_NOTIFY_%s";

    /**
     * 处理权益订单回调
     *
     * @param equityNotifyCallBackBo 权益回调
     */

    @Transactional(rollbackFor = Exception.class)
    public void handNotify(EquityNotifyCallBackBo equityNotifyCallBackBo) {
        if (equityNotifyCallBackBo == null ||
                StringUtils.isAllBlank(equityNotifyCallBackBo.getTransSerialNo(),equityNotifyCallBackBo.getEquityNo())) {
            throw new RuntimeException("交易流水号/权益订单号不能为空");
        }
        StageOrder stageOrder;
        if(StringUtils.isBlank(equityNotifyCallBackBo.getTransSerialNo())
                && StringUtils.isNotBlank(equityNotifyCallBackBo.getEquityNo())){
            // 查询权益订单信息，衔接后续流程
            EquityOrder equityOrder = equityOrderRepository.getEquityOrderByBankEquityOrderNo(equityNotifyCallBackBo.getEquityNo());
            if (equityOrder == null) {
                log.warn("未匹配到权益订单信息");
                return;
            }
            stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(equityOrder.getStageOrderNo());
        }else{
            stageOrder = stageOrderService.getStageOrderWithBLOBByTransSerialNo(equityNotifyCallBackBo.getTransSerialNo());
        }
        checkNotify(equityNotifyCallBackBo, stageOrder);
        String lockKey = String.format(EQUITY_ORDER_NOTIFY_LOCK_KEY, equityNotifyCallBackBo.getEquityNo());

        try {
            // 分布式锁
            distributedLock.lock(lockKey);
            // 查询是否存在权益信息
            EquityOrder equityOrder = equityOrderRepository.getEquityOrderByStageOrderNo(stageOrder.getStageOrderNo());
            if (equityOrder == null) {
                log.warn("未匹配到权益订单信息");
                return;
            }
            //调资方权益订单信息查询
            FundEquityOrderInfoBo fundEquityOrderInfo = this.queryFundEquityOrder(equityNotifyCallBackBo.getEquityNo(), stageOrder, equityOrder);
            if(Objects.isNull(fundEquityOrderInfo)){
                fundEquityOrderInfo = new FundEquityOrderInfoBo();
                BeanUtils.copyProperties(equityNotifyCallBackBo,fundEquityOrderInfo);
                //手动拷贝列表，因为list的泛型不一致导致深拷贝list属性失效
                if (CollectionUtils.isNotEmpty(equityNotifyCallBackBo.getEquityPlanInfoList())) {
                    List<FundEquityOrderInfoBo.EquityPlanInfo> equityPlanInfoList =
                            equityNotifyCallBackBo.getEquityPlanInfoList().stream()
                                    .map(sourceItem -> {
                                        FundEquityOrderInfoBo.EquityPlanInfo targetItem = new FundEquityOrderInfoBo.EquityPlanInfo();
                                        BeanUtils.copyProperties(sourceItem, targetItem);
                                        return targetItem;
                                    })
                                    .collect(Collectors.toList());
                    fundEquityOrderInfo.setEquityPlanInfoList(equityPlanInfoList);
                }
                // 同样需要手动拷贝 contractInfoList
                if (CollectionUtils.isNotEmpty(equityNotifyCallBackBo.getContractInfoList())) {
                    List<FundEquityOrderInfoBo.ContractInfo> contractInfoList =
                            equityNotifyCallBackBo.getContractInfoList().stream()
                                    .map(sourceItem -> {
                                        FundEquityOrderInfoBo.ContractInfo targetItem = new FundEquityOrderInfoBo.ContractInfo();
                                        BeanUtils.copyProperties(sourceItem, targetItem);
                                        return targetItem;
                                    })
                                    .collect(Collectors.toList());
                    fundEquityOrderInfo.setContractInfoList(contractInfoList);
                }
            }
            //更新权益订单信息
            Boolean updateFlag =  this.updateEquityOrderInfo(fundEquityOrderInfo,stageOrder,equityOrder);
            if(updateFlag){
                sendEquityChangeNotify(equityOrder.getEquityOrderNo());
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 调资方接口查询权益订单信息
     *
     * @param equityNo 资方权益订单号
     * @param stageOrder 订单信息
     * @param equityOrder 权益订单
     * @return 权益信息
     */
    private FundEquityOrderInfoBo queryFundEquityOrder(String equityNo, StageOrder stageOrder, EquityOrder equityOrder) {
        if(fundGatewayAdaptor.getFundGwConfigByKey(equityOrder.getBank(), TransCodeEnum.EQUITY_QUERY) == null){
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("benefitNo", equityNo);
        jsonObject.put("transSerial", stageOrder.getTransSerial());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund()).build());
        jsonObject.put("creditInfo", creditInfo);
        return fundGatewayAdaptor.sendMsg(equityOrder.getBank(), TransCodeEnum.EQUITY_QUERY, jsonObject.toJSONString(), FundEquityOrderInfoBo.class);
    }

    /**
     * 查询权益订单信息
     *
     * @param fundEquityOrderInfoBo 资方权益信息
     * @param stageOrder 订单信息
     * @param equityOrder 权益订单
     * @return  是否更新完成
     */
    private boolean updateEquityOrderInfo(FundEquityOrderInfoBo fundEquityOrderInfoBo,StageOrder stageOrder, EquityOrder equityOrder){
        // 记录权益信息变更日志
        saveEquityOrderLog(fundEquityOrderInfoBo, stageOrder, equityOrder);
        EquityStatus equityStatus = EquityStatus.getByStatus(fundEquityOrderInfoBo.getEquityStatus());
        EquityStatus currentStatus = EquityStatus.getByStatus(equityOrder.getEquityStatus());

        // 判断当前状态是否可以变更，检查权益状态的级别，级别大则更新
        if (equityStatus.getLevel() >= currentStatus.getLevel()) {
            // 更新权益信息
            // 记录权益日志
            // 更新权益分期计划
            updateEquityOrderInfo(fundEquityOrderInfoBo, equityOrder);
            updateEquityRepayPlan(fundEquityOrderInfoBo, equityOrder);

            return true;
        } else {
            log.warn("EquityOrderService,权益状态变更顺序异常,{},{}", JSONObject.toJSONString(fundEquityOrderInfoBo), JSONObject.toJSONString(equityOrder));
        }
        return false;
    }

    /**
     * 发送权益变更通知
     *
     * @param equityOrderNo 权益订单号
     */
    private void sendEquityChangeNotify(String equityOrderNo) {
        EquityOrder equityOrder = equityOrderRepository.getEquityOrderByEquityStageOrderNo(equityOrderNo);
        EquityOrderInfoBo equityOrderInfoBo = getEquityOrderInfoBo(equityOrder);
        equityProducer.sendEquityChangeNotify(equityOrderInfoBo);

    }


    /**
     * 记录权益信息变更日志
     *
     * @param fundEquityOrderInfoBo 资方权益信息
     * @param stageOrder            订单信息
     * @param equityOrder 权益订单信息
     */
    private void saveEquityOrderLog(FundEquityOrderInfoBo fundEquityOrderInfoBo, StageOrder stageOrder, EquityOrder equityOrder) {
        EquityOrderLog equityOrderLog = new EquityOrderLog();
        equityOrderLog.setEquityOrderNo(equityOrder.getEquityOrderNo());
        equityOrderLog.setEquityStatus(fundEquityOrderInfoBo.getEquityStatus());
        equityOrderLog.setBankEquityOrderNo(fundEquityOrderInfoBo.getEquityNo());
        equityOrderLog.setEquityOrderStatus(fundEquityOrderInfoBo.getEquityOrderStatus());
        equityOrderLog.setBank(stageOrder.getFund());
        equityOrderLog.setContent(JSONObject.toJSONString(fundEquityOrderInfoBo));
        equityOrderLogRepository.saveLog(equityOrderLog);
    }

    /**
     * 更新权益信息
     *
     * @param fundEquityOrderInfoBo 资方权益信息
     * @param localEquityOrder      权益信息
     */
    private void updateEquityOrderInfo(FundEquityOrderInfoBo fundEquityOrderInfoBo, EquityOrder localEquityOrder) {
        EquityOrder updateEquityOrder = new EquityOrder();
        updateEquityOrder.setBankEquityOrderNo(fundEquityOrderInfoBo.getEquityNo());
        updateEquityOrder.setEquityStatus(fundEquityOrderInfoBo.getEquityStatus());
        updateEquityOrder.setEquityName(fundEquityOrderInfoBo.getEquityName());
        updateEquityOrder.setEquityAmount(fundEquityOrderInfoBo.getEquityAmount());
        updateEquityOrder.setEquityStartTime(toDateTime(fundEquityOrderInfoBo.getEquityStartTime()));
        updateEquityOrder.setEquityEndTime(toDateTime(fundEquityOrderInfoBo.getEquityEndTime()));
        updateEquityOrder.setEquityOrderStatus(fundEquityOrderInfoBo.getEquityOrderStatus());
        updateEquityOrder.setTotalStage(fundEquityOrderInfoBo.getTotalStage());
        updateEquityOrder.setExtendInfo(buildExtendInfo(fundEquityOrderInfoBo));
        equityOrderRepository.updateEquityOrder(updateEquityOrder, localEquityOrder.getId());
    }

    /**
     * 构建权益信息扩展信息
     *
     * @param fundEquityOrderInfoBo 资方权益信息
     * @return
     */
    private String buildExtendInfo(FundEquityOrderInfoBo fundEquityOrderInfoBo) {
        if (StringUtils.isBlank(fundEquityOrderInfoBo.getUseEquityUrl()) && CollectionUtils.isEmpty(fundEquityOrderInfoBo.getContractInfoList())) {
            return null;
        }
        EquityExtendInfoBo equityExtendInfoBo = new EquityExtendInfoBo();
        equityExtendInfoBo.setEquityUrl(fundEquityOrderInfoBo.getUseEquityUrl());
        equityExtendInfoBo.setEquityNumber(fundEquityOrderInfoBo.getEquityNumber());
        equityExtendInfoBo.setEquityParValue(fundEquityOrderInfoBo.getEquityParValue());
        equityExtendInfoBo.setEquitySupplierAbbreviation(fundEquityOrderInfoBo.getEquitySupplierAbbreviation());
        equityExtendInfoBo.setEquitySupplierFullName(fundEquityOrderInfoBo.getEquitySupplierFullName());
        equityExtendInfoBo.setEquitySupplierCustomerServiceLine(fundEquityOrderInfoBo.getEquitySupplierCustomerServiceLine());
        if (CollectionUtils.isNotEmpty(fundEquityOrderInfoBo.getContractInfoList())) {
            equityExtendInfoBo.setContractInfoList(fundEquityOrderInfoBo.getContractInfoList().stream().map(a -> {
                EquityExtendInfoBo.ExtendContractInfo contractInfo = new EquityExtendInfoBo.ExtendContractInfo();
                contractInfo.setUrl(a.getUrl());
                contractInfo.setContractName(a.getContractName());
                return contractInfo;
            }).collect(Collectors.toList()));
        }
        return JSONObject.toJSONString(equityExtendInfoBo);
    }


    /**
     * 更新权益分期计划
     *
     * @param fundEquityOrderInfoBo 资方权益信息
     * @param equityOrder            权益订单
     */
    private void updateEquityRepayPlan(FundEquityOrderInfoBo fundEquityOrderInfoBo, EquityOrder equityOrder) {
        if (CollectionUtils.isEmpty(fundEquityOrderInfoBo.getEquityPlanInfoList())) {
            return;
        }
        List<FundEquityOrderInfoBo.EquityPlanInfo> benefitPlanInfoList = fundEquityOrderInfoBo.getEquityPlanInfoList();
        List<EquityRepayPlan> equityRepayPlans = equityRepayPlanRepository.listEquityRepayPlanByStage(equityOrder.getEquityOrderNo());

        // 新增权益分期
        if (CollectionUtils.isEmpty(equityRepayPlans)) {
            benefitPlanInfoList.stream().forEach(a -> {
                EquityRepayPlan equityRepayPlan = new EquityRepayPlan();
                equityRepayPlan.setEquityOrderNo(equityOrder.getEquityOrderNo());
                equityRepayPlan.setBankEquityOrderNo(fundEquityOrderInfoBo.getEquityNo());
                equityRepayPlan.setBank(equityOrder.getBank());
                equityRepayPlan.setStageNo(a.getStageNo());
                equityRepayPlan.setStageStatus(a.getStageStatus());
                equityRepayPlan.setRepayDate(DateUtils.stringToDate(a.getRepayDate(), DateStyle.YYYY_MM_DD));
                equityRepayPlan.setRepaidTime(toDateTime(a.getRepaidTime()));
                equityRepayPlan.setRefundTime(toDateTime(a.getRefundTime()));
                equityRepayPlan.setDueAmount(a.getDueAmount());
                equityRepayPlan.setRepaidAmount(a.getRepaidAmount());
                equityRepayPlan.setRefundAmount(a.getRefundAmount());
                equityRepayPlanRepository.saveEquityRepayPlan(equityRepayPlan);
            });
            return;
        }

        // 更新权益分期
        Map<Integer, EquityRepayPlan> stage2Plan = equityRepayPlans.stream().collect(Collectors.toMap(a -> a.getStageNo(), a -> a));

        benefitPlanInfoList.stream().forEach(a -> {
            EquityRepayPlan updateRepayPlan = new EquityRepayPlan();
            updateRepayPlan.setStageStatus(a.getStageStatus());
            updateRepayPlan.setRepaidTime(toDateTime(a.getRepaidTime()));
            updateRepayPlan.setRepaidTime(toDateTime(a.getRepaidTime()));
            updateRepayPlan.setRefundTime(toDateTime(a.getRefundTime()));
            updateRepayPlan.setDueAmount(a.getDueAmount());
            updateRepayPlan.setRepaidAmount(a.getRepaidAmount());
            updateRepayPlan.setRefundAmount(a.getRefundAmount());
            equityRepayPlanRepository.updateEquityRepayPlan(updateRepayPlan, stage2Plan.get(a.getStageNo()));
        });
    }

    private Date toDateTime(String dateTime) {
        if (StringUtils.isBlank(dateTime)) {
            return null;
        }
        return DateUtils.stringToDate(dateTime, DateStyle.YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 检查权益信息的合规性
     *
     * @param equityNotifyCallBackBo 权益回调
     * @param stageOrder             订单信息
     */
    private void checkNotify(EquityNotifyCallBackBo equityNotifyCallBackBo, StageOrder stageOrder) {
        if (stageOrder == null) {
            log.warn("EquityOrderService,未匹配到订单,{}", JSONObject.toJSONString(equityNotifyCallBackBo));
            throw new RuntimeException("未匹配到订单");
        }
        String extend = stageOrder.getExtend();
        if (extend == null) {
            log.warn("EquityOrderService,非权益订单,{}", JSONObject.toJSONString(stageOrder));
            throw new RuntimeException("非权益订单");
        }
        JSONObject jsonObject = JSONObject.parseObject(extend);
        Boolean hasUsedEquity = Optional.ofNullable(jsonObject.getBoolean("hasUsedEquity")).orElse(false);
        if (!hasUsedEquity) {
            log.warn("EquityOrderService,非权益订单,{}", JSONObject.toJSONString(stageOrder));
            throw new RuntimeException("非权益订单");
        }
    }

    /**
     * 获取权益订单信息
     *
     * @param equityOrderInfoReq 请求
     * @return 权益订单信息
     */
    public EquityOrderInfoResp getEquityOrderInfo(EquityOrderInfoReq equityOrderInfoReq) {
        EquityOrder equityOrder = equityOrderRepository.getEquityOrderByEquityStageOrderNo(equityOrderInfoReq.getEquityOrderNo());
        if (equityOrder == null) {
            log.warn("EquityOrderService,未匹配到权益订单,{}", JSONObject.toJSONString(equityOrderInfoReq));
            return EquityOrderInfoResp.builder().respCode(CommRespCode.CHECK_PARAM_ERROR.getCode()).respMsg("未匹配到订单").build();
        }
        EquityStatus equityStatus = EquityStatus.getByStatus(equityOrder.getEquityStatus());
        if (equityStatus == EquityStatus.UNKNOWN) {
            return EquityOrderInfoResp.builder().respCode(CommRespCode.SUCCESS.getCode()).respMsg("权益状态未知").build();
        }

        EquityOrderInfoBo build = getEquityOrderInfoBo(equityOrder);
        //状态为"6-已关闭"，不查资方，返回以表数据为准
        if(equityStatus == EquityStatus.CLOSED){
            equityProducer.sendEquityChangeNotify(build);
            return EquityOrderInfoResp.builder().respCode(CommRespCode.SUCCESS.getCode()).respMsg("成功").equityOrderInfoBo(build).build();
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(equityOrder.getStageOrderNo());
        //查询资方权益订单信息
        FundEquityOrderInfoBo fundEquityOrderInfoBo = queryFundEquityOrder(equityOrder.getBankEquityOrderNo(),stageOrder,equityOrder);
        if (fundEquityOrderInfoBo != null) {
            //更新权益订单信息
            this.updateEquityOrderInfo(fundEquityOrderInfoBo,stageOrder,equityOrder);
            build = getEquityOrderInfoBo(equityOrderRepository.getEquityOrderByEquityStageOrderNo(equityOrderInfoReq.getEquityOrderNo()));
            equityProducer.sendEquityChangeNotify(build);
        }
        return EquityOrderInfoResp.builder().respCode(CommRespCode.SUCCESS.getCode()).respMsg("成功").equityOrderInfoBo(build).build();
    }

    /**
     * 获取权益订单信息
     *
     * @param equityOrder 权益订单
     * @return 权益订单信息
     */
    private EquityOrderInfoBo getEquityOrderInfoBo(EquityOrder equityOrder) {
        EquityOrderInfoBo build = EquityOrderInfoBo.builder()
                .bankCode(equityOrder.getBank())
                .bankName(fundConfigService.getFundsPartner(equityOrder.getBank()).getBankName())
                .equityOrderNo(equityOrder.getEquityOrderNo())
                .bankEquityOrderNo(equityOrder.getBankEquityOrderNo())
                .equityStatus(equityOrder.getEquityStatus())
                .equityName(equityOrder.getEquityName())
                .equityAmount(equityOrder.getEquityAmount())
                .equityStartTime(equityOrder.getEquityStartTime())
                .equityEndTime(equityOrder.getEquityEndTime())
                .build();
        if (StringUtils.isNotBlank(equityOrder.getExtendInfo())) {
            EquityExtendInfoBo equityExtendInfoBo = JSONObject.parseObject(equityOrder.getExtendInfo(), EquityExtendInfoBo.class);
            build.setUseEquityUrl(equityExtendInfoBo.getEquityUrl());
            build.setEquityParValue(equityExtendInfoBo.getEquityParValue());
            build.setEquityNumber(equityExtendInfoBo.getEquityNumber());
            build.setEquitySupplierAbbreviation(equityExtendInfoBo.getEquitySupplierAbbreviation());
            build.setEquitySupplierFullName(equityExtendInfoBo.getEquitySupplierFullName());
            build.setEquitySupplierCustomerServiceLine(equityExtendInfoBo.getEquitySupplierCustomerServiceLine());
            if (equityExtendInfoBo.getContractInfoList() != null) {
                build.setContractInfoList(equityExtendInfoBo.getContractInfoList().stream().map(a -> {
                    EquityOrderInfoBo.ContractInfo contractInfo = new EquityOrderInfoBo.ContractInfo();
                    contractInfo.setContractName(a.getContractName());
                    contractInfo.setUrl(a.getUrl());
                    return contractInfo;
                }).collect(Collectors.toList()));
            }
        }
        return build;
    }


    /**
     * 初始化权益订单
     *
     * @param lendForm lendForm
     */
    @Transactional(rollbackFor = Exception.class)
    public void initEquityOrder(LendForm lendForm) {
        try {
            boolean ifLightAsset = fundConfigService.ifLightAsset(lendForm.getBank());
            if (!ifLightAsset) {
                return;
            }
            if (!lendForm.isHasUsedEquity() || StringUtils.isBlank(lendForm.getEquityOrderNo())) {
                if (lendForm.isHasUsedEquity()) {
                    log.warn("initEquityOrder异常，使用权益，但没有权益订单号");
                }
                return;
            }

            EquityOrder equityOrder = new EquityOrder();
            equityOrder.setEquityOrderNo(lendForm.getEquityOrderNo());
            equityOrder.setStageOrderNo(lendForm.getStageOrderNo());
            equityOrder.setEquityStatus(EquityStatus.UNKNOWN.getStatus());
            equityOrder.setBank(lendForm.getBank());
            equityOrderRepository.initEquityOrder(equityOrder);
        } catch (Exception e) {
            log.warn("initEquityOrder,创建订单异常,{}", JSONObject.toJSONString(lendForm), e);
        }
    }

    /**
     * 设置权益订单失败
     *
     * @param stageOrderNo 订单号
     */
    public void setEquityOderFailed(String stageOrderNo) {
        String lockKey = null;
        try {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(stageOrderNo);

            // 仅处理 轻资产权益订单
            boolean ifLightAsset = fundConfigService.ifLightAsset(stageOrder.getFund());
            if (!ifLightAsset) {
                return;
            }
            String extend = stageOrder.getExtend();
            if (StringUtils.isBlank(extend)) {
                return;
            }
            OrderExtendBo orderExtendBo = JSONObject.parseObject(extend, OrderExtendBo.class);
            // 如果是非权益订单，则直接返回
            if (!orderExtendBo.isHasUsedEquity()) {
                return;
            }

            // 根据订单号匹配权益订单，如果没有对应权益订单则不处理
            EquityOrder equityOrder = equityOrderRepository.getEquityOrderByStageOrderNo(stageOrder.getStageOrderNo());
            if (equityOrder == null) {
                return;
            }
            lockKey = String.format(EQUITY_ORDER_NOTIFY_LOCK_KEY, equityOrder.getBankEquityOrderNo());
            // 分布式锁拦截
            distributedLock.lock(lockKey);

            // 判断是否可以根据订单失败，处理权益订单为已关闭，如果权益订单已经是终态，则无需处理
            EquityStatus equityStatus = EquityStatus.CLOSED;
            EquityStatus currentStatus = EquityStatus.getByStatus(equityOrder.getEquityStatus());

            if (equityStatus.getLevel() <= currentStatus.getLevel()) {
                return;
            }
            // 更新权益订单为已关闭
            EquityOrder updateEquityOrder = new EquityOrder();
            updateEquityOrder.setEquityStatus(equityStatus.getStatus());
            equityOrderRepository.updateEquityOrder(updateEquityOrder, equityOrder.getId());
            sendEquityChangeNotify(equityOrder.getEquityOrderNo());
        } catch (Exception e) {
            log.warn("initEquityOrder,订单置失败异常,{}", stageOrderNo, e);
        } finally {
            if (StringUtils.isNotBlank(lockKey)) {
                distributedLock.unlock(lockKey);
            }
        }
    }

    /**
     * 判断该订单是否使用权益
     *
     * @param lendTransBo
     * @return
     */
    public boolean ifUserEquity(LendTransBo lendTransBo) {
        try {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(lendTransBo.getStageOrderNo());
            JSONObject extend = getExtendJson(stageOrder.getExtend());
            if (extend != null) {
                try {
                    Boolean hasUsedEquity = Optional.ofNullable(extend.getBoolean("hasUsedEquity")).orElse(false);
                    return hasUsedEquity;
                } catch (Exception e) {
                    log.warn("EquityOrderService,ifUserEquityOrder异常,{}", extend.toJSONString());
                }
            }
            return false;
        } catch (Exception e) {
            log.warn("ifUserEquityOrder,异常,{}", JSONObject.toJSONString(lendTransBo));
            return false;
        }
    }

    private JSONObject getExtendJson(String extend) {
        try {
            if (StringUtils.isBlank(extend)) {
                return null;
            }
            return JSONObject.parseObject(extend);
        } catch (Exception e) {
            log.warn("getExtendJson,异常,{}", extend);
            return null;
        }
    }

    /**
     * 放款成功，若权益订单号返回则更新权益订单信息
     *
     * @param lendTransBo
     */
    public void updateEquityOrderSuccess(LendTransBo lendTransBo){
        // 仅处理 轻资产权益订单
        boolean ifLightAsset = fundConfigService.ifLightAsset(lendTransBo.getBank());
        if (!ifLightAsset) {
            return;
        }
        EquityOrder equityOrder = equityOrderRepository.getEquityOrderByStageOrderNo(lendTransBo.getStageOrderNo());
        if (equityOrder == null) {
            log.warn("未匹配到权益订单信息");
            return;
        }

        QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();
        if(StringUtils.isNotBlank(quotaHandleResult.getBenefitNo())){
            EquityOrder equityOrderUpdate = new EquityOrder();
            equityOrderUpdate.setStageOrderNo(lendTransBo.getStageOrderNo());
            equityOrderUpdate.setBank(lendTransBo.getBank());
            equityOrderUpdate.setBankEquityOrderNo(quotaHandleResult.getBenefitNo());
            equityOrderRepository.updateEquityOrder(equityOrderUpdate,equityOrder.getId());
        }
    }


    /**
     * 查询权益订单信息
     *
     * @param orderNo 订单号
     * @return 权益订单信息
     */
    public EquityOrder queryEquityOrderInfoByOrderNo(String orderNo) {
        return equityOrderRepository.getEquityOrderByStageOrderNo(orderNo);
    }

    /**
     * 根据权益订单创建时间查询数据
     * @param date 日期
     * @return 权益订单列表
     */
    public List<EquityOrder> queryEquityOrderInfoByCreatedAt(Date date) {
        return equityOrderRepository.queryEquityOrderInfoByCreatedAt(date);
    }

    /**
     * 修复权益订单JOB使用
     * @param order 订单信息
     * @param equityOrder 权益订单信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void fixEquityOrderHandler(StageOrder order, EquityOrder equityOrder) {
        if (equityOrder == null  || !EquityStatus.UNKNOWN.getStatus().equals(equityOrder.getEquityStatus())) {
            log.info("资方:{}, 订单:{} 已处理", order.getFund(), order.getStageOrderNo());
            return;
        }

        if (StageOrderStatus.UNKNOWN.name().equals(order.getHbStatus())) {
            log.info("资方:{}, 订单:{} 状态未知", order.getFund(), order.getStageOrderNo());
            return;
        }

        log.info("开始权益订单修复,资方:{}, 权益订单:{}", order.getFund(), equityOrder.getEquityOrderNo());
        if (BankEnum.ORANGEFUND.name().equals(order.getFund()) && StageOrderStatus.FAILED.name().equals(order.getHbStatus())) {
            EquityNotifyCallBackBo equityNotifyCallBackBo = new EquityNotifyCallBackBo();
            equityNotifyCallBackBo.setStatus(StatusEnum.SUCCESS);
            equityNotifyCallBackBo.setEquityNo(order.getTransSerial());
            equityNotifyCallBackBo.setTransSerialNo(order.getTransSerial());
            equityNotifyCallBackBo.setContractInfoList(new ArrayList<>());
            equityNotifyCallBackBo.setEquityPlanInfoList(new ArrayList<>());
            equityNotifyCallBackBo.setEquityStatus(EquityStatus.CLOSED.getStatus());
            equityNotifyCallBackBo.setEquityName("优益卡");
            handNotify(equityNotifyCallBackBo);
        }

        if (BankEnum.YQGFUND.name().equals(order.getFund())) {

            if (!StageOrderStatus.UNKNOWN.name().equals(order.getHbStatus())) {
                // 更新权益订单为开通中
                EquityOrder updateEquityOrder = new EquityOrder();
                updateEquityOrder.setEquityStatus(EquityStatus.INIT.getStatus());
                equityOrderRepository.updateEquityOrder(updateEquityOrder, equityOrder.getId());
            }

            EquityOrderInfoReq equityOrderInfoReq = new EquityOrderInfoReq();
            equityOrderInfoReq.setBank(order.getFund());
            equityOrderInfoReq.setEquityOrderNo(equityOrder.getEquityOrderNo());
            getEquityOrderInfo(equityOrderInfoReq);
        }
    }
}
