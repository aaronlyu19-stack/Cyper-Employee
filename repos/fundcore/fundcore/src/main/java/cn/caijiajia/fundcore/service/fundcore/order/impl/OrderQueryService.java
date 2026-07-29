package cn.caijiajia.fundcore.service.fundcore.order.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.dto.LendAndCreditDto;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.repay.DeductFlagEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.order.IOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.FeaturehubLabelAdaptor;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStageOrderExtendBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.bo.subloan.SubLoanOrderBo;
import cn.caijiajia.loanutil.constant.BankGatewayRespKey;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.Indicator;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

/**
 * 订单查询类
 *
 * @Author wangjingyuan
 * @Date 2019-05-14 15:01
 * @Version 1.0
 **/
@Slf4j
@Service
public class OrderQueryService implements IOrderQueryService {

    @Autowired
    private Configs configs;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private BfTaskThreadFactory threadFactory;
    @Autowired
    protected BankDockingProducer bankDockingProducer;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private FeaturehubLabelAdaptor hubLabelAdaptor;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StandIncomeHelper incomeHelper;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 查询订单信息
     *
     * @param getStageOrderReq
     * @return
     */
    @Override
    public BankStageOrderBo getStageOrder(GetStageOrderReqEx getStageOrderReq) {
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(getStageOrderReq.getOrderNo());
        if (order == null) {
            return null;
        }
        BankStageOrderBo bankStageOrderBo = buildBankStageOrderBo(order);

        return buildBankStageOrderBoByExt(order, getStageOrderReq, bankStageOrderBo);
    }

    /**
     * getStageOrder接口返回拓展字段
     *
     * @param order            订单信息
     * @param getStageOrderReq 请求req
     * @param bankStageOrderBo bankStageOrderBo
     * @return bankStageOrderBo
     */
    public BankStageOrderBo buildBankStageOrderBoByExt(StageOrder order, GetStageOrderReqEx getStageOrderReq, BankStageOrderBo bankStageOrderBo) {
        boolean isExtend = Optional.ofNullable(getStageOrderReq.getExtParam())
                .map(v -> v.get("isExtend"))
                .map(Object::toString)
                .map(Boolean::valueOf)
                .orElse(false);
        if (isExtend && StringUtils.isNotBlank(order.getExtend())) {
            BankStageOrderExtendBo bankStageOrderExtendBo = new BankStageOrderExtendBo();
            JSONObject extendJson = JSONObject.parseObject(order.getExtend());
            if (extendJson.containsKey("reverseGuaranteeEntity")) {
                bankStageOrderExtendBo.setReverseGuaranteeEntity(extendJson.getString("reverseGuaranteeEntity"));
            }
            if (extendJson.containsKey("unionMasterReverseGuaranteeEntity")) {
                bankStageOrderExtendBo.setUnionMasterReverseGuaranteeEntity(extendJson.getString("unionMasterReverseGuaranteeEntity"));
            }
            if (extendJson.containsKey("unionUnionReverseGuaranteeEntity")) {
                bankStageOrderExtendBo.setUnionUnionReverseGuaranteeEntity(extendJson.getString("unionUnionReverseGuaranteeEntity"));
            }
            bankStageOrderBo.setBankStageOrderExtendBo(bankStageOrderExtendBo);
        }
        return bankStageOrderBo;
    }

    /**
     * 根据借据号查询订单信息
     *
     * @param loanReceiptReq
     * @return
     */
    @Override
    public BankStageOrderBo getStageOrder(GetLoanReceiptReq loanReceiptReq) {
        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanReceiptReq.getLoanReceiptNo());
        if (order == null) {
            return null;
        }
        return buildBankStageOrderBo(order);
    }

    @Override
    public QueryOrderStatusResp getOrderInfos(GetOrderInfoBo getOrderInfoBo) {
        List<QueryOrderStatusResp.OrderInfo> orderInfos = new ArrayList<>();
        List<String> orderNos = getOrderInfoBo.getOrderNos();
        if (CollectionUtils.isNotEmpty(orderNos)) {
            for (String orderNo : orderNos) {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                if (stageOrder != null) {
                    orderInfos.add(buildOrderInfoBo(stageOrder, getOrderInfoBo));
                }
            }
        }
        List<String> contractNos = getOrderInfoBo.getContractNos();
        if (CollectionUtils.isNotEmpty(contractNos)) {
            for (String loanNo : contractNos) {
                StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
                if (stageOrder != null) {
                    orderInfos.add(buildOrderInfoBo(stageOrder, getOrderInfoBo));
                }
            }
        }

        // 这边的逻辑是针对大兴开发的，其他资方需要使用的时候看下是否适用
        List<String> transSerialList = getOrderInfoBo.getTransSerial();
        if (CollectionUtils.isNotEmpty(transSerialList)) {
            for (String transSerial : transSerialList) {
                StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(transSerial);
                if (stageOrder != null) {
                    QueryOrderStatusResp.OrderInfo orderInfo = buildOrderInfoBo(stageOrder, getOrderInfoBo);
                    TransLog transLog = transLogService.findLogByTransTypeAndEndStage(stageOrder.getStageOrderNo(), TransType.INCOME.name(), stageOrder.getTotalStage(), null);
                    if (transLog != null) {
                        JSONObject extParam = new JSONObject();
                        List<Integer> curStageNos = IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                                .boxed().collect(toList());
                        extParam.put("repayStageNoList", curStageNos);
                        orderInfo.setExtParam(extParam);
                    }

                    orderInfos.add(orderInfo);
                }
            }
        }
        Iterator<QueryOrderStatusResp.OrderInfo> iterator = orderInfos.iterator();
        Set<String> orderNoList = new HashSet<>();
        while (iterator.hasNext()) {
            QueryOrderStatusResp.OrderInfo orderInfo = iterator.next();
            if (!orderNoList.contains(orderInfo.getOrderNo())) {
                orderNoList.add(orderInfo.getOrderNo());
            } else {
                iterator.remove();
            }
        }
        return QueryOrderStatusResp.builder().orderInfoList(orderInfos).build();
    }

    @Override
    public Map<String, Object> queryLendOrder(String orderNo) {
        TransResultStatus resultStatus = TransResultStatus.UNKNOWN;
        BankStageOrderBo bankStageOrderBo = null;
        Date bizDate = null;
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
        if (stageOrder == null) {
            return null;
        }
        if (StageOrderStatus.LENDING.toString().equals(stageOrder.getHbStatus())) {
            bankStageOrderBo = buildBankStageOrderBo(stageOrder);
            //增加是否浮动利率处理
            addIsVariableInterestRate(bankStageOrderBo, stageOrder);
            //判断产品轻重属性，如果重资产 fundInterestRate做除以100处理
            if (!fundConfigService.ifLightAsset(stageOrder.getFund(), stageOrder.getAssetId()) && stageOrder.getFundInterestRate() != null) {
                bankStageOrderBo.setFundInterestRate(stageOrder.getFundInterestRate().divide(new BigDecimal(100), 8, RoundingMode.HALF_UP));
            }
            resultStatus = TransResultStatus.SUCCESS;
            bizDate = stageOrder.getBizDate();
        } else if (StageOrderStatus.FAILED.toString().equals(stageOrder.getHbStatus())) {
            resultStatus = TransResultStatus.FAILED;
        }
        Map<String, Object> resultMap = getResultMap(resultStatus.toString(), stageOrder.getBizSerial(), bankStageOrderBo, bizDate);
        resultMap.put("bank", stageOrder.getFund());
        return resultMap;
    }

    /**
     * 构造订单状态响应报文中的订单信息
     *
     * @param stageOrder     订单记录
     * @param getOrderInfoBo
     * @return
     */
    private QueryOrderStatusResp.OrderInfo buildOrderInfoBo(StageOrder stageOrder, GetOrderInfoBo getOrderInfoBo) {
        StagePlanCondition condition = StagePlanCondition.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .isMargin(true)
                .build();

        boolean isMargin = stagePlanService.countByCondition(condition) > 0;
        return QueryOrderStatusResp.OrderInfo.builder()
                .bank(stageOrder.getFund())
                .orderNo(stageOrder.getStageOrderNo())
                .fundStatus(stageOrder.getFundStatus())
                .loanNo(stageOrder.getLoanReceiptNo())
                .isMargin(isMargin)
                .uid(stageOrder.getUid())
                .transSerial(stageOrder.getTransSerial())
                .build();
    }

    /**
     * 查询交易状态
     *
     * @param req 查询交易请求报文
     * @return 交易状态
     */
    @Override
    public Map<String, Object> queryTradeStatus(QueryTradeReqEx req) {
        BfFlowInfoExample infoExample = new BfFlowInfoExample();
        infoExample.createCriteria().andBizSerialEqualTo(req.getBizSerial());
        List<BfFlowInfo> tasks = bfFlowInfoMapper.selectByExample(infoExample);
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBBizSerial(req.getBizSerial());
        BankStageOrderBo bankStageOrderBo = null;
        TransResultStatus resultStatus = TransResultStatus.UNKNOWN;
        if (CollectionUtils.isEmpty(tasks) && stageOrder == null) {
            resultStatus = TransResultStatus.NOT_FOUND;
        } else {
            if (CollectionUtils.isNotEmpty(tasks)) {
                BfFlowInfo task = tasks.get(0);
                if (BizFlowStatus.SUCCESS.toString().equals(task.getExecStatus())) {
                    resultStatus = getResultStatusWithHbStatus(stageOrder);
                    bankStageOrderBo = buildBankStageOrderBoByQueryTradeStatus(stageOrder);
                    sendLendEndMsg(stageOrder, resultStatus);
                } else {
                    if (synchronousLend()) {
                        dealLendPaused(req, task);
                    }
                }
            } else {
                if (!StageOrderStatus.UNKNOWN.name().equals(stageOrder.getHbStatus())) {
                    resultStatus = getResultStatusWithHbStatus(stageOrder);
                    bankStageOrderBo = buildBankStageOrderBoByQueryTradeStatus(stageOrder);
                    sendLendEndMsg(stageOrder, resultStatus);
                }
            }
        }

        return getResultMap(resultStatus.toString(), req.getBizSerial(), bankStageOrderBo, bankStageOrderBo != null ? bankStageOrderBo.getBizDate() : null);
    }

    /**
     * 通过订单表还呗状态返回交易状态
     */
    private TransResultStatus getResultStatusWithHbStatus(StageOrder stageOrder) {
        TransResultStatus resultStatus = TransResultStatus.UNKNOWN;
        if (stageOrder != null && LOAN_SUCCESS_FLAG.contains(stageOrder.getHbStatus())) {
            resultStatus = TransResultStatus.SUCCESS;
        } else if (stageOrder != null && StageOrderStatus.FAILED.toString().equals(stageOrder.getHbStatus())) {
            resultStatus = TransResultStatus.FAILED;
        }
        return resultStatus;
    }

    /**
     * 设置交易状态查询返回结果
     *
     * @param transState       事务状态
     * @param bizSerial        事务流水ID
     * @param bankStageOrderBo 订单BO
     * @return 交易状态查询结果
     */
    private Map<String, Object> getResultMap(String transState, String bizSerial, BankStageOrderBo bankStageOrderBo,
                                             Date bizDate) {
        TransLog transLog = getTransLog(bizSerial);
        Map<String, Object> result = Maps.newHashMap();
        result.put(BankGatewayRespKey.ORDER_STATUS_KEY, transState);
        result.put("result", transState);
        result.put("bankStageOrderBo", bankStageOrderBo);
        result.put("bizDate", bizDate);
        if (transLog != null) {
            result.put(BankGatewayRespKey.MESSAGE, transLog.getMessage());
            result.put("transSerial", bizSerial);
            result.put("thirdInfo", transLog.getRespInfo());
            result.put("merchSerial", transLog.getTransSerial());
            convertLendFundCode(transLog, result);
            if (StringUtils.isNotEmpty(transLog.getCardNo())) {
                result.put(BankGatewayRespKey.BIND_CARD_NO_KEY, transLog.getCardNo());
            }
        }
        return result;
    }

    private void convertLendFundCode(TransLog transLog, Map<String, Object> result) {
        if (StringUtils.isNotBlank(transLog.getRespInfo())) {
            try {
                if (transLog.getRespInfo().contains("lendFundCode")) {
                    JSONObject respJson = JSON.parseObject(transLog.getRespInfo());
                    result.put("lendFundCode", respJson.getString("lendFundCode"));
                }
            } catch (Exception e) {
                log.info("bank={}, lendFundCode返回异常, stageOrderNo={},e={}", transLog.getBank(), transLog.getStageOrderNo(), e);
            }
        }
    }

    /**
     * 获取事务日志
     *
     * @param bizSerial 业务流水ID
     * @return 事务日志
     */
    private TransLog getTransLog(String bizSerial) {
        TransLog transLog = transLogService.selectTransLogByBizSerial(bizSerial);
        if (transLog == null) {
            return null;
        }
        return transLog;
    }

    /**
     * 发送放款结束信息
     *
     * @param stageOrder        订单信息
     * @param transResultStatus 交易状态信息
     */
    public void sendLendEndMsg(StageOrder stageOrder, TransResultStatus transResultStatus) {
        LendAndCreditDto dto = LendAndCreditDto.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .assetId(stageOrder.getAssetId())
                .bank(stageOrder.getFund())
                .amount(stageOrder.getAmount())
                .bizSerial(stageOrder.getBizSerial())
                .lendEndTime(new Date())
                .lendStatus(transResultStatus)
                .type(TranType.LEND)
                .uid(stageOrder.getUid())
                .build();
        bankDockingProducer.sendLendAndCreditMsg(dto);
    }

    /**
     * 订单信息封装旧逻辑
     *
     * @param stageOrder 订单信息
     * @return 封装返回结果
     */
    public BankStageOrderBo buildBankStageOrderBo(StageOrder stageOrder) {
        Date bizDate = stageOrder.getBizDate();
        //添加起息日
        try {
            LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
            if (lendProcessParam != null) {
                QuotaHandleResult lendResult = lendProcessParam.getLendResult();
                if (lendResult != null && Objects.nonNull(lendResult.getBillingDate())) {
                    bizDate = lendResult.getBillingDate();
                }
            }
        } catch (Exception e) {
            log.warn("起息日取值失败", e);
        }
        BankStageOrderBo bo = BankStageOrderBo.builder()
                .accountNo(stageOrder.getAccountNo())
                .hbStatus(stageOrder.getHbStatus())
                .bankStatus(stageOrder.getFundStatus())
                .amount(stageOrder.getAmount())
                .principal(stageOrder.getAmount())
                .bank(stageOrder.getFund())
                .lendCardNo(stageOrder.getLendCardNo())
                .businessType(stageOrder.getBizType())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .createdAt(stageOrder.getCreatedAt())
                .orderNo(stageOrder.getStageOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .assetId(stageOrder.getAssetId())
                .bizSerial(stageOrder.getBizSerial())
                .bizDate(bizDate)
                .fundInterestRate(stageOrder.getFundInterestRate())
                .uid(stageOrder.getUid())
                .guaranteeModel(stageOrder.getGuaranteeModel())
                .guaranteeFeePointcut(stageOrder.getGuaranteeFeePointcut())
                .collaborativeEntity(stageOrder.getCollaborativeEntity())
                .build();
        bo.setStagePlans(getStagePlanBo(stageOrder));
        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        bo.setFzxdJointLoan(jointLoanService.isJointLoan(orderExtendBo) ? Indicator.Y : Indicator.N);
        if (Indicator.isTrue(bo.getFzxdJointLoan().name())) {
            bo.setFzxdJointLoan(Indicator.Y);
            bo.setSubLoanOrderBoList(buildSubLoanOrderBoList(stageOrder));
        }
        if (orderExtendBo != null && orderExtendBo.isWhetherAMC()) {
            bo.setWhetherAMC(orderExtendBo.isWhetherAMC());
            bo.setAmcCompanyCode(orderExtendBo.getAmcCompanyCode());
        }
        addDeductFlagForOrder(bo);
        return bo;
    }


    /**
     * 联合贷子借据数据
     *
     * @param stageOrder 订单
     * @return 子借据列表
     */
    private List<SubLoanOrderBo> buildSubLoanOrderBoList(StageOrder stageOrder) {
        return jointLoanService.buildSubLoanOrderBoList(stageOrder);
    }

    /**
     * 订单信息封装
     * 目前针对queryTradeStatus接口逻辑做利率特殊处理
     *
     * @param stageOrder 订单信息
     * @return 封装返回结果
     */
    public BankStageOrderBo buildBankStageOrderBoByQueryTradeStatus(StageOrder stageOrder) {
        Date bizDate = stageOrder.getBizDate();
        //添加起息日
        try {
            LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
            if (lendProcessParam != null) {
                QuotaHandleResult lendResult = lendProcessParam.getLendResult();
                if (lendResult != null && Objects.nonNull(lendResult.getBillingDate())) {
                    bizDate = lendResult.getBillingDate();
                }
            }
        } catch (Exception e) {
            log.warn("起息日取值失败", e);
        }
        BankStageOrderBo bo = BankStageOrderBo.builder()
                .accountNo(stageOrder.getAccountNo())
                .hbStatus(stageOrder.getHbStatus())
                .bankStatus(stageOrder.getFundStatus())
                .amount(stageOrder.getAmount())
                .principal(stageOrder.getAmount())
                .bank(stageOrder.getFund())
                .lendCardNo(stageOrder.getLendCardNo())
                .businessType(stageOrder.getBizType())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .createdAt(stageOrder.getCreatedAt())
                .orderNo(stageOrder.getStageOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .assetId(stageOrder.getAssetId())
                .bizSerial(stageOrder.getBizSerial())
                .bizDate(bizDate)
                .fundInterestRate(stageOrder.getFundInterestRate())
                .uid(stageOrder.getUid())
                .guaranteeModel(stageOrder.getGuaranteeModel())
                .guaranteeFeePointcut(stageOrder.getGuaranteeFeePointcut())
                .collaborativeEntity(stageOrder.getCollaborativeEntity())
                .build();

        bo.setStagePlans(getStagePlanBo(stageOrder));
        addDeductFlagForOrder(bo);
        //增加是否浮动利率处理
        addIsVariableInterestRate(bo, stageOrder);
        //判断产品轻重属性，如果重资产 fundInterestRate做除以100处理
        if (!fundConfigService.ifLightAsset(stageOrder.getFund(), stageOrder.getAssetId()) && stageOrder.getFundInterestRate() != null) {
            bo.setFundInterestRate(stageOrder.getFundInterestRate().divide(new BigDecimal(100), 8, RoundingMode.HALF_UP));
        }
        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        bo.setFzxdJointLoan(jointLoanService.isJointLoan(orderExtendBo) ? Indicator.Y : Indicator.N);
        if (Indicator.isTrue(bo.getFzxdJointLoan().name())) {
            bo.setSubLoanOrderBoList(buildSubLoanOrderBoList(stageOrder));
        }
        if (orderExtendBo != null && orderExtendBo.isWhetherAMC()) {
            bo.setWhetherAMC(orderExtendBo.isWhetherAMC());
            bo.setAmcCompanyCode(orderExtendBo.getAmcCompanyCode());
        }

        return bo;
    }

    /**
     * 订单计划查询
     *
     * @param stageOrder 订单信息
     * @return 返回订单的还款计划信息
     */
    private List<BankStagePlanBo> getStagePlanBo(StageOrder stageOrder) {
        List<BankStagePlanBo> bankStagePlanBos = new ArrayList<>();
        List<StagePlan> stagePlans = null;
        if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId())) {
            stagePlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        }
        if (stagePlans == null) {
            stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        }
        //这里众安担保费从stagePlan扩展表里获取
        if (BankEnum.ZHONGANBX.name().equals(stageOrder.getFund())) {
            stagePlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        }
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(stageOrder.getFund(), stageOrder.getAssetId());
        String deductLabel = getDeductLabel(stageOrder.getFund());
        List<String> holdLabels = Lists.newArrayList(RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE.name(), RepayCheckEnum.REPAY_ADVANCE.name());
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            for (StagePlan stagePlan : stagePlans) {
                BankStagePlanBo bankStagePlanBo = BankStagePlanBo.builder()
                        .isPreMargin(getFlag(stagePlan, fundConfigFundRepayRule, stagePlans, stageOrder))
                        .stageOrderNo(stagePlan.getStageOrderNo())
                        .stagePlanNo(stagePlan.getStagePlanNo())
                        .stageNo(stagePlan.getStageNo())
                        .totalStage(stagePlan.getTotalStage())
                        .repayDate(stagePlan.getRepayDate())
                        .principal(stagePlan.getPrincipal())
                        .interest(stagePlan.getInterest())
                        .totalAmount(add(stagePlan.getPrincipal(),
                                stagePlan.getInterest(),
                                stagePlan.getDamageFee(),
                                stagePlan.getFee()))
                        .hbStatus(stagePlan.getHbStatus())
                        .damageFee(add(stagePlan.getFee(), stagePlan.getDamageFee()))
                        .realRepayAmount(stagePlan.getActualAmount())
                        .realRepayDate(stagePlan.getHbRepaidTime())
                        .isClaim(Optional.ofNullable(stagePlan.getIsMargin()).orElse(Boolean.FALSE))
                        .fundStatus(stagePlan.getFundStatus())
                        .fundRepayTime(stagePlan.getFundRepaidTime())
                        .fundPreStatus(StringUtils.isNotEmpty(stagePlan.getFundPreStatus()) ? "1" : "0")
                        .createdAt(stagePlan.getCreatedAt())
                        .components(convertStagePlanComponents(stagePlan, stageOrder))
                        .realComponents(buildRealComponents(stagePlan, stageOrder))
                        .hbRepayTime(stagePlan.getHbRepaidTime())
                        .holdFlag(StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus()) && holdLabels.contains(stagePlan.getHbPreStatus()))
                        .build();
                addDeductFlagForPlan(bankStagePlanBo, deductLabel);
                //纯回灌担保费返回给上游
//                dealWarrantyFee(bankStagePlanBo,stagePlan);
                bankStagePlanBos.add(bankStagePlanBo);
            }
        }
        return bankStagePlanBos;
    }

    private Boolean getFlag(StagePlan stagePlan, FundConfigFundRepayRule fundConfigFundRepayRule, List<StagePlan> stagePlans, StageOrder stageOrder) {
        if (fundConfigFundRepayRule == null) {
            return false;
        }
        // 对资状态结清的 直接返回
        if (StagePlanStatus.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
            return !StagePlanStatus.PAY_OFF.name().equals(stagePlan.getHbStatus());
        }
        try {
            // 获取所有分期里最小没有结清的分期
            StagePlan minUnRepayPlan = stagePlans.stream()
                    .filter(s -> StagePlanStatus.LENDING.name().equals(s.getFundStatus()))
                    .min(Comparator.comparing(StagePlan::getStageNo)).orElse(null);
            String gracePeriodTime = fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineTime();
            int gracePeriod = fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineIntervalDays();
            // 判断最小资方未结清分期是否触发回购
            boolean minUnRepayPlanIsPreMargin = minUnRepayPlan != null
                    && incomeHelper.ifBuybackV2(stageOrder, fundConfigFundRepayRule)
                    && incomeHelper.checkGracePeriod(minUnRepayPlan, gracePeriod, gracePeriodTime);
            return incomeHelper.checkGracePeriod(stagePlan, gracePeriod, gracePeriodTime) || minUnRepayPlanIsPreMargin;
        } catch (Exception e) {
            log.info("获取预代偿标识异常！{}", e.getMessage());
            return false;
        }
    }

    /**
     * 如果对客已结清，拿repayPlan表里的实结金额
     *
     * @param stagePlan
     * @param stageOrder
     * @return
     */
    private List<BankStagePlanBo.BalanceItem> buildRealComponents(StagePlan stagePlan, StageOrder stageOrder) {
        List<BankStagePlanBo.BalanceItem> realComponents = null;
        try {
            if (StageOrderStatus.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
                RepayPlanItemBo repayPlanByOrderNo = repayPlanService.getRepayPlanByOrderNo(stagePlan.getStageOrderNo(), stagePlan.getStageNo());
                if (repayPlanByOrderNo == null) {
                    return realComponents;
                }
                // 实结本金
                Integer actualRepaidPrincipal = repayPlanByOrderNo.getActualRepaidPrincipal();
                // 实结利息
                Integer actualRepaidInterest = repayPlanByOrderNo.getActualRepaidInterest();
                // 实结罚息
                Integer actualRepaidPenalty = repayPlanByOrderNo.getActualRepaidPenalty();
                realComponents = Lists.newArrayList(new BankStagePlanBo.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), actualRepaidPrincipal),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.FEE.toString(), actualRepaidInterest),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.INTEREST.toString(), actualRepaidPenalty),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.AMOUNT.toString(), IntegerMathUtil.add(actualRepaidPrincipal, actualRepaidInterest, actualRepaidPenalty)));
            }
        } catch (Exception e) {
            log.warn("{},{}获取分期实结金额异常", stagePlan.getStageOrderNo(), stagePlan.getStageNo());
        }
        return realComponents;
    }

    private List<BankStagePlanBo.BalanceItem> convertStagePlanComponents(StagePlan stagePlan, StageOrder stageOrder) {
        if (Strings.isNullOrEmpty(stagePlan.getExtraParam())) {
            return null;
        }

        try {
            if (stageOrder.getFund().equals(BankEnum.FMBANK.name())) {
                if (stagePlan.getExtraParam().contains("repayPlan")) {
                    JSONObject extraParmJson = JSONObject.parseObject(stagePlan.getExtraParam());
                    return JSON.parseObject(extraParmJson.getJSONObject("repayPlan").toJSONString(), RepayPlanStoreResult.RepayPlan.class).getComponents();
                }
            } else {
                return JSON.parseObject(stagePlan.getExtraParam(), RepayPlanStoreResult.RepayPlan.class).getComponents();
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    /**
     * 累加金额
     *
     * @param amounts
     * @return
     */
    private Integer add(Integer... amounts) {
        return Stream.of(amounts)
                .filter(amount -> amount != null)
                .reduce(Math::addExact)
                .orElse(0);
    }

    /**
     * 这个方法控制是否异步放款
     */
    public boolean synchronousLend() {
        Map<String, BankInfoConfig> bankInfoConfigsMap = this.bankInfoConfigs.getBankInfoConfig();
        if (bankInfoConfigsMap == null) {
            return true;
        }
        BankInfoConfig bankInfoConfig = bankInfoConfigsMap.get(DbKeyThreadlocalStore.getBankThreadLocal());
        if (bankInfoConfig == null || bankInfoConfig.getSynchronousLend() == null) {
            return true;
        }
        return bankInfoConfig.getSynchronousLend();
    }

    /**
     * 默认恢复pipeline运行，如果是docking应用自己做重试，覆盖该方法，为空即可
     */
    public void dealLendPaused(QueryTradeReq req, BfFlowInfo task) {
        // 执行放款对应的bizFlowTask
        threadFactory.restoreTask(task.getBizSerial(), task.getBizKey(), req.getBank());
    }

    public void addDeductFlagForPlan(BankStagePlanBo bankStagePlan, String deductLabel) {
        try {
            if (StringUtils.isBlank(deductLabel)) {
                return;
            }
            if (hitPayment(bankStagePlan.getStagePlanNo(), deductLabel)) {
                bankStagePlan.setDeductFlag(DeductFlagEnum.PAYMENT.name());
            }
        } catch (Exception e) {
            log.warn("addDeductFlagForPlan error, stagePlanNo:{}", bankStagePlan.getStagePlanNo(), e);
        }
    }

    public void addDeductFlagForOrder(BankStageOrderBo bankStageOrder) {
        try {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            Map<String, Object> deductLabelMap = getDeductLabelMap();
            if (MapUtils.isEmpty(deductLabelMap)
                    || !deductLabelMap.containsKey(bank)
                    || bankStageOrder == null
                    || CollectionUtils.isEmpty(bankStageOrder.getStagePlans())) {
                return;
            }
            boolean hitPayment = bankStageOrder.getStagePlans()
                    .stream()
                    .anyMatch(v -> Objects.equals(v.getDeductFlag(), DeductFlagEnum.PAYMENT.name()));
            if (hitPayment) {
                bankStageOrder.setDeductFlag(DeductFlagEnum.PAYMENT.name());
            }
        } catch (Exception e) {
            log.warn("addDeductFlagForOrder error, stageOrderNo:{}", bankStageOrder.getOrderNo(), e);
        }
    }

    public void addIsVariableInterestRate(BankStageOrderBo bankStageOrderBo, StageOrder stageOrder) {
        try {
            if (configs.getBankAssetidList().containsKey(CommonConstant.IS_VARIABLE_INTEREST_RATE_BANKS)
                    && configs.getBankAssetidList().get(CommonConstant.IS_VARIABLE_INTEREST_RATE_BANKS).contains(stageOrder.getAssetId())) {
                bankStageOrderBo.setIsVariableInterestRate(true);
            }
        } catch (Exception e) {
            log.warn("获取订单是否为浮动利率异常, stageOrderNo:{}", stageOrder.getStageOrderNo(), e);
        }
    }

    public boolean hitPayment(String stagePlanNo, String deductLabel) {
        if (StringUtils.isBlank(stagePlanNo)) {
            return false;
        }
        String result = hubLabelAdaptor.obtainDataByFeaturehubV2("STG_PLN_NO", stagePlanNo, deductLabel);
        return Objects.equals(result, "1");
    }

    /**
     * 获取批扣兜底标签Map
     *
     * @return 先取配置，未配置则返回默认的指定资方的兜底标签
     */
    public Map<String, Object> getDeductLabelMap() {
        Map<String, Object> tagMap = configs.getBankProperties().get("stagePlanReserveTag");
        if (MapUtils.isNotEmpty(tagMap)) {
            return tagMap;
        }
        tagMap = new HashMap<>(5);
        tagMap.put(BankEnum.XYXJ.name(), "off_stg_pln_is_doudi");
        tagMap.put(BankEnum.NYFBCFC.name(), "off_stg_pln_is_nyfbdoudi");
        return tagMap;
    }

    public String getDeductLabel(String bank) {
        try {
            if (StringUtils.isBlank(bank)) {
                return "";
            }
            String deductLabel = (String) getDeductLabelMap().get(bank);
            return StringUtils.isBlank(deductLabel) ? "" : deductLabel;
        } catch (Exception e) {
            log.warn("getDeductLabel error, bank:{}", bank, e);
            return "";
        }
    }


    public void dealWarrantyFee(BankStagePlanBo bankStagePlanBo, StagePlan stagePlan) {
        try {
            if (configs.getBankAssetidList().containsKey(CommonConstant.IS_WARRANTY_FEE_PURE_RECHARGE)
                    && configs.getBankAssetidList().get(CommonConstant.IS_WARRANTY_FEE_PURE_RECHARGE).contains(stagePlan.getFund())) {
                JSONObject jsonObject = JSONObject.parseObject(stagePlan.getExtraParam());
                JSONArray components = jsonObject.getJSONArray("components");
                // 遍历 components 数组，查找 WARRANTY_FEE
                for (int i = 0; i < components.size(); i++) {
                    JSONObject component = components.getJSONObject(i);
                    if ("WARRANTY_FEE".equals(component.getString("type"))) {
                        int warrantyFeeAmount = component.getInteger("amount");
                        //本息保
                        bankStagePlanBo.setTotalAmount(bankStagePlanBo.getPrincipal() + bankStagePlanBo.getInterest() + warrantyFeeAmount);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("还款计划保费纯回灌处理异常, stagePlan:{}", stagePlan, e);
        }
    }

}
