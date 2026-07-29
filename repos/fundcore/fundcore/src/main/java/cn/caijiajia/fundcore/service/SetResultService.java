package cn.caijiajia.fundcore.service;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.bizflow.process.domain.BfProcessInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfProcessInfoMapper;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.req.StageOrderListReq;
import cn.caijiajia.fundcore.bo.setResult.SetResultOrder;
import cn.caijiajia.fundcore.bo.setResult.SetResultReq;
import cn.caijiajia.fundcore.bo.setResult.SetResultResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.flow.BizFlowConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.enums.repay.DeductChannelEnums;
import cn.caijiajia.fundcore.enums.repay.ProDeductEnums;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@Slf4j
public class SetResultService {

    /**
     * 支持还款卡单置失败的业务类型
     */
    private static final Set<String> REPAY_TRANS_TYPE = new HashSet<>(Arrays.asList(TransType.REPAY.name(), TransType.BATCH_DEDUCT.name(), TransType.INCOME.name()));

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private BfProcessInfoMapper bfProcessInfoMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private EquityOrderService equityOrderService;


    private final static String LEND_SUCCESS_TIME = "lendSuccessTime";

    public SetResultResp getOrderList(StageOrderListReq req) {
        try {
            if (StringUtils.isNotBlank(req.getCreditApplyNo())) {
                CreditInfo creditInfo = creditInfoService.getCreditInfoByRsv1(req.getCreditApplyNo());
                if (creditInfo == null) {
                    JSONObject data = (JSONObject) JSONObject.toJSON(new PageInfo<>(new ArrayList<>()));
                    data.put("bankCH", BankEnum.valueOf(req.getBank()).getBankName());
                    return SetResultResp.builder().code(200).message("查询成功").data(data).build();
                }
                req.setBizSerial(creditInfo.getRsv3());
            }
            PageHelper.startPage(req.getPage(), req.getPageSize());
            List<SetResultOrder> orderList = stageOrderService.getOrderList(req);
            orderList.forEach(lendOrder -> {
                lendOrder.setBank(req.getBank());
                CreditInfo info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(lendOrder.getUid()).bank(lendOrder.getBank())
                        .assetId(lendOrder.getAssetId()).build());
                StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(lendOrder.getOrderNo());
                if (StringUtils.isNotEmpty(stageOrder.getRespInfo())) {
                    JSONObject respInfo = JSON.parseObject(stageOrder.getRespInfo());
                    if (respInfo.containsKey(LEND_SUCCESS_TIME)) {
                        lendOrder.setFinalTransactionTime(respInfo.getDate(LEND_SUCCESS_TIME));
                    }
                }
                if (StringUtils.isNotEmpty(lendOrder.getProdName())) {
                    lendOrder.setProdName(ProDeductEnums.convertEnums(lendOrder.getProdName()));
                }
                lendOrder.setCreditNo(info != null ? info.getRsv1() : "");
            });
            JSONObject data = (JSONObject) JSONObject.toJSON(new PageInfo<>(orderList));
            data.put("bankCH", BankEnum.valueOf(req.getBank()).getBankName());
            return SetResultResp.builder().code(200).message("查询成功").data(data).build();
        } catch (Exception e) {
            log.warn(e.toString());
            return SetResultResp.builder().code(ErrorResponse.SQL_ERROR_CODE).message(ErrorResponse.SQL_ERROR_MSG).build();
        }
    }

    public SetResultResp getTransLog(StageOrderListReq req) {
        try {
            PageHelper.startPage(req.getPage(), req.getPageSize());
            TransLogExample example = new TransLogExample();
            example.createCriteria().andTransTypeIn(Arrays.asList(TransType.REPAY.name(), TransType.INCOME.name()))
                    .andStageOrderNoEqualTo(req.getOrderNo())
                    .andBankEqualTo(req.getBank());
            example.setOrderByClause("id desc");
            List<TransLog> transLogs = transLogService.selectTransLogsWithBlobs(example);
            transLogs.forEach(transLog -> {
                if (transLog.getDeductChannel().equals(transLog.getBank())) {
                    transLog.setDeductChannel(BankEnum.valueOf(transLog.getBank()).getBankName());
                } else {
                    transLog.setDeductChannel(DeductChannelEnums.valueOf(transLog.getDeductChannel()).getName());
                }
            });
            JSONObject data = (JSONObject) JSON.toJSON(new PageInfo<>(transLogs));
            return SetResultResp.builder().code(200).message("查询成功").data(data).build();
        } catch (Exception e) {
            log.warn(e.toString());
            return SetResultResp.builder().code(ErrorResponse.SQL_ERROR_CODE).message(ErrorResponse.SQL_ERROR_MSG).build();
        }
    }

    public SetResultResp getOrderDetail(String bank, String orderNo) {
        if (StringUtils.isEmpty(orderNo)) {
            return SetResultResp.builder().code(ErrorResponse.ORDER_NO_EMPTY_CODE).message(ErrorResponse.ORDER_NO_EMPTY_MSG).build();
        }
        try {
            //查找对应订单
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
            if (stageOrder == null) {
                return SetResultResp.builder().code(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE).message(ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG).build();
            }
            if (StringUtils.isNotEmpty(stageOrder.getBizType())) {
                stageOrder.setProduct(ProDeductEnums.convertEnums(stageOrder.getBizType()));
            }
            //查询交易记录
            TransLogExample transLogExample = new TransLogExample();
            TransLogExample.Criteria criteria = transLogExample.or().andStageOrderNoEqualTo(orderNo);
            if (transLogService.getCommonSwitch()) {
                criteria.andBankEqualTo(stageOrder.getFund());
            }
            criteria.andTransTypeIn(Arrays.asList(TransType.LEND.name(), TransType.REPAY.name(), TransType.INCOME.name()));
            transLogExample.setOrderByClause("created_at DESC");
            List<TransLog> repayList = transLogMapper.selectByExample(transLogExample);
            TransLog lendTransLog = null;
            for (TransLog transLog : repayList) {
                if (TransType.LEND.name().equals(transLog.getTransType())) {
                    lendTransLog = transLog;
                    break;
                }
            }
            //根据查找出的订单流水号查找业务流(订单状态为unknow时)
            List<BfProcessInfo> bfProcessInfoList = Lists.newArrayList();
            if (lendTransLog != null) {
                repayList.remove(lendTransLog);
                if (OrderStatusExEnum.UNKNOWN.name().equals(lendTransLog.getResult())) {
                    BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
                    bfProcessInfoExample.createCriteria().andBizSerialEqualTo(lendTransLog.getBizSerial());
                    bfProcessInfoExample.setOrderByClause("order_number ASC");
                    bfProcessInfoList = bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
                }
            }
            if (bfProcessInfoList.isEmpty() && OrderStatusExEnum.UNKNOWN.name().equals(stageOrder.getFundStatus())) {
                BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
                bfProcessInfoExample.createCriteria().andBizSerialEqualTo(stageOrder.getBizSerial());
                bfProcessInfoExample.setOrderByClause("order_number ASC");
                bfProcessInfoList = bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
            }


            StagePlanCondition stagePlanCondition = StagePlanCondition.builder()
                    .stageOrderNo(orderNo)
                    .orderBy("created_at DESC")
                    .build();

            List<StagePlan> stagePlanList = stagePlanService.listByCondition(stagePlanCondition);
            JSONObject data = new JSONObject();
            String orderStatus = "正常";
            if (OrderStatusExEnum.PAY_OFF.name().equals(stageOrder.getHbStatus())) {
                orderStatus = "已结清";
            }
            for (StagePlan stagePlan : stagePlanList) {
                if (stagePlan.getIsMargin() == null) {
                    if (StringUtils.isNotEmpty(stagePlan.getFundPreStatus())) {
                        stagePlan.setIsMargin(true);
                    } else {
                        stagePlan.setIsMargin(false);
                    }
                }
                if (OrderStatusExEnum.LENDING.name().equals(stagePlan.getHbStatus())) {
                    if (stagePlan.getRepayDate().compareTo(new Date()) < 0) {
                        orderStatus = "逾期";
                        stagePlan.setHbStatus("逾期");
                    } else {
                        stagePlan.setHbStatus("未还");
                    }
                }
                if (OrderStatusExEnum.PAY_OFF.name().equals(stagePlan.getHbStatus())) {
                    stagePlan.setHbStatus("已结清");
                }
                if (OrderStatusExEnum.LENDING.name().equals(stagePlan.getFundStatus())) {
                    if (stagePlan.getRepayDate().compareTo(new Date()) < 0) {
                        stagePlan.setFundStatus("逾期");
                    } else {
                        stagePlan.setFundStatus("未还");
                    }
                }
                if (OrderStatusExEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
                    stagePlan.setFundStatus("已结清");
                }
            }
            FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(bank, stageOrder.getAssetId());
            FundsPartner fundsPartner = fundWorkshopConfigClient.getFundsPartnerFromWorkshop(bank, stageOrder.getAssetId());

            // 双保费切割点
            BigDecimal doubleGuaranteeFeePointcut = Optional.ofNullable(lendConfig)
                    .map(FundConfigLendConfig::getFundBasicConfigModule)
                    .map(FundBasicConfigModule::getDoubleGuaranteeFeePointcut)
                    .orElse(null);
            JSONObject jsonObject = (JSONObject) JSONObject.toJSON(stageOrder);
            jsonObject.put("finalTransactionTime", stageOrder.getUpdatedAt());
            // 交易终态时间
            if (StringUtils.isNotEmpty(stageOrder.getRespInfo())) {
                JSONObject respInfo = JSON.parseObject(stageOrder.getRespInfo());
                if (respInfo.containsKey(LEND_SUCCESS_TIME)) {
                    jsonObject.put("finalTransactionTime", respInfo.getDate(LEND_SUCCESS_TIME));
                }
            }
            if (fundsPartner != null) {
                jsonObject.put("assetsAttribute", fundsPartner.getAssetsAttribute());
            }
            jsonObject.put("orderStatus", orderStatus);
            jsonObject.put("bankCH", BankEnum.valueOf(bank).getBankName());
            jsonObject.put("doubleGuaranteeFeePointcut", doubleGuaranteeFeePointcut);
            jsonObject.put("amcFee", getAmcFee(stageOrder));
            try {
                List<LoanTermNewItemFeignV2> termList = resourceMappingTool.getTermList(stageOrder.getUid(), stageOrder.getStageOrderNo());
                if (CollectionUtils.isNotEmpty(termList)) {

                    Integer warrantyFee = Optional.ofNullable(termList.stream().mapToInt(term -> resourceMappingTool.getBnpOriSchAmt(BnpTypeEnum.GUARANTEE_FEE, term)).sum()).orElse(0);
                    Integer guaranteeFeeIn = Optional.ofNullable(termList.stream().mapToInt(term -> resourceMappingTool.getBnpOriSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_IN, term)).sum()).orElse(0);
                    Integer guaranteeFeeOut = Optional.ofNullable(termList.stream().mapToInt(term -> resourceMappingTool.getBnpOriSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_OUT, term)).sum()).orElse(0);
                    jsonObject.put("guaranteeFeeIn", Optional.ofNullable(guaranteeFeeIn).orElse(0) > 0 ? guaranteeFeeIn : warrantyFee);
                    jsonObject.put("guaranteeFeeOut", guaranteeFeeOut);
                }
            } catch (Exception e) {
                log.warn("获取保费异常", e);
            }
            if (lendTransLog != null) {
                jsonObject.put("message", lendTransLog.getMessage());
                jsonObject.put("respCode", lendTransLog.getRespCode());
            }
            data.fluentPut("orderStatus", orderStatus).fluentPut("stageOrder", jsonObject).fluentPut("repayList", repayList).fluentPut("stagePlanList", stagePlanList).fluentPut("bfProcessInfoList", bfProcessInfoList);
            return SetResultResp.builder().code(200).message("查询成功").data(data).build();
        } catch (Exception e) {
            log.warn(e.toString());
            return SetResultResp.builder().code(ErrorResponse.SQL_ERROR_CODE).message(ErrorResponse.SQL_ERROR_MSG).build();
        }
    }

    public SetResultResp setResult(SetResultReq req) {
        //需要置结果流水号列表、原因、操作人
        List<String> bizSerialList = req.getBizSerialList();
        //再次校验置结果状态
        if (!StageOrderStatus.FAILED.name().equals(req.getStatus())) {
            return SetResultResp.builder().code(ErrorResponse.STATUS_ILLEGAL_CODE).message(ErrorResponse.STATUS_ILLEGAL_MSG).build();
        }
        //失败流水号列表
        List<String> failedBizSerial = Lists.newArrayList();
        SetResultResp resp = SetResultResp.builder().code(200).message("订单状态修改成功").build();
        for (String bizSerial : bizSerialList) {
            try {
                TransLog transLog = transLogService.getTransLogNoBlobByBizSerial(bizSerial);

                String checkMsg = checkTransLog(transLog);
                if (StringUtils.isNotBlank(checkMsg)) {
                    failedBizSerial.add(checkMsg);
                    continue;
                }
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
                checkMsg = checkStageOrder(stageOrder, bizSerial);
                if (StringUtils.isNotBlank(checkMsg)) {
                    failedBizSerial.add(checkMsg);
                    continue;
                }
                BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(bizSerial, null);
                if (bfFlowInfo == null) {
                    failedBizSerial.add("不存在对应的业务流:" + bizSerial);
                    continue;
                }

                runBizFlow(bfFlowInfo, req);

            } catch (Exception exception) {
                log.error("流水号{}置结果失败异常", bizSerial, exception);
                failedBizSerial.add(bizSerial + ": 状态修改失败");
            }
        }
        if (failedBizSerial.size() == bizSerialList.size()) {
            resp.setCode(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_MSG);
        } else if (!failedBizSerial.isEmpty()) {
            resp.setCode(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_MSG);
        }
        JSONObject data = new JSONObject();
        data.put("successNum", bizSerialList.size() - failedBizSerial.size());
        data.put("failedNum", failedBizSerial.size());
        data.put("failedBizSerial", failedBizSerial);
        resp.setData(data);
        return resp;
    }

    /**
     * 放款卡单卡单置失败
     * 强制模式：不校验状态，直接对订单表、授信表、流程表非终态的数据修为终态
     *
     * @param req
     * @return
     * @author bazhandao
     * @date 2023-11-23
     */
    public SetResultResp forceFixOrderFailed(SetResultReq req) {
        List<String> failedBizSerial = Lists.newArrayList();
        SetResultResp resp = SetResultResp.builder().code(200).message("订单状态修改成功").build();
        for (String bizSerial : req.getBizSerialList()) {
            if (StringUtils.isBlank(bizSerial)) {
                continue;
            }
            // 0.查下trans_log表
            TransLog transLog = transLogService.getTransLogNoBlobByBizSerial(bizSerial);
            if (transLog == null || !Objects.equals(TransType.LEND.name(), transLog.getTransType())) {
                log.warn("放款卡单置失败,force模式,trans_log记录不存在或不是放款交易,bank={},bizSerial={}", req.getBank(), bizSerial);
                failedBizSerial.add(bizSerial);
                continue;
            }
            String lockKey = String.format(BizFlowConstant.FLOW_LOCK_PREFIX, bizSerial);
            boolean isLocked = distributedLock.tryLock(lockKey);
            if (!isLocked) {
                log.warn("卡单置失败,分布式锁获取失败，执行出错,lockKey={}", lockKey);
                failedBizSerial.add(bizSerial);
                continue;
            }
            try {
                // 1. stage_order表
                // update stage_order set hb_status = 'FAILED', fund_status = 'FAILED' where biz_serial = '' and fund = '' and hb_status = 'UNKNOWN';
                stageOrderService.updateOrder2Failed(bizSerial, transLog.getBank());
                equityOrderService.setEquityOderFailed(transLog.getStageOrderNo());
                // 2. trans_log表
                // update trans_log set result = 'FAILED' where biz_serial = '' and bank = '' and trans_type = 'LEND' and result = 'UNKNOWN';
                transLogService.updateTransLog2Failed(bizSerial, transLog.getBank(), TransType.LEND.name(), req.getMessage());
                // 3. credit_info表
                // update credit_info set credit_status = 'DENIED' where uid = '' and channel = '' and credit_status not in ('DENIED', 'SUCCESS');
                LendForm lendForm = new LendForm();
                lendForm.setUid(transLog.getUid());
                lendForm.setBank(transLog.getBank());
                lendForm.setAssetId(transLog.getAssetId());
                creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                        .fund(transLog.getBank()).uid(transLog.getUid()).lendTransBo(LendTransBo.builder()
                                .insideReject(true).lendForm(lendForm)
                                .lendProcess(LendProcessParam.builder().creditResult(CreditApplyResult.builder()
                                        .reason("授信卡单超时失败")
                                        .build()).build()).build()).build());
                // 4. 业务流：bf_flow_info/bf_process_info/bf_execution表
                // update bf_flow_info set exec_status = 'SUCCESS' where biz_serial = '' and exec_status != 'SUCCESS';
                // update bf_execution set status = 'SUCCESS' where biz_serial = '' and status != 'SUCCESS';
                // update bf_process_info SET exec_status = 'SUCCESS' where biz_serial = '' and exec_status != 'SUCCESS';
                bfFlowService.updateFlowStatusToSuc(Collections.singletonList(bizSerial));
            } catch (Exception e) {
                log.error("放款卡单置失败,force模式,执行出错,bank={},bizSerial={}", req.getBank(), bizSerial, e);
                failedBizSerial.add(bizSerial);
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
        if (failedBizSerial.size() == req.getBizSerialList().size()) {
            resp.setCode(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_MSG);
        } else if (!failedBizSerial.isEmpty()) {
            resp.setCode(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_MSG);
        }
        JSONObject data = new JSONObject();
        data.put("successNum", req.getBizSerialList().size() - failedBizSerial.size());
        data.put("failedNum", failedBizSerial.size());
        data.put("failedBizSerial", failedBizSerial);
        resp.setData(data);
        return resp;
    }

    /**
     * 还款卡单卡单置失败
     * 强制模式：不校验状态，直接对订单表、授信表、流程表非终态的数据修为终态
     *
     * @param req
     * @return
     * @author bazhandao
     * @date 2023-11-23
     */
    public SetResultResp forceFixRepayOrderFailed(SetResultReq req) {
        List<String> failedBizSerial = Lists.newArrayList();
        SetResultResp resp = SetResultResp.builder().code(200).message("订单状态修改成功").build();
        for (String bizSerial : req.getBizSerialList()) {
            if (StringUtils.isBlank(bizSerial)) {
                continue;
            }
            // 0.查下trans_log表
            TransLog transLog = transLogService.getTransLogNoBlobByBizSerial(bizSerial);
            if (transLog == null || !REPAY_TRANS_TYPE.contains(transLog.getTransType())) {
                log.warn("还款卡单置失败,force模式,trans_log记录不存在或不是还款交易,bank={},bizSerial={}", req.getBank(), bizSerial);
                failedBizSerial.add(bizSerial);
                continue;
            }
            String lockKey = String.format(BizFlowConstant.FLOW_LOCK_PREFIX, bizSerial);
            boolean isLocked = distributedLock.tryLock(lockKey);
            if (!isLocked) {
                log.warn("卡单置失败,分布式锁获取失败，执行出错,lockKey={}", lockKey);
                failedBizSerial.add(bizSerial);
                continue;
            }
            try {
                // 1. trans_log表
                // update trans_log set result = 'FAILED' where biz_serial = '' and bank = '' and trans_type = 'LEND' and result = 'UNKNOWN';
                transLogService.updateTransLog2Failed(bizSerial, transLog.getBank(), transLog.getTransType(), req.getMessage());
                // 2. 业务流：bf_flow_info/bf_process_info/bf_execution表
                // update bf_flow_info set exec_status = 'SUCCESS' where biz_serial = '' and exec_status != 'SUCCESS';
                // update bf_execution set status = 'SUCCESS' where biz_serial = '' and status != 'SUCCESS';
                // update bf_process_info SET exec_status = 'SUCCESS' where biz_serial = '' and exec_status != 'SUCCESS';
                bfFlowService.updateFlowStatusToSuc(Collections.singletonList(bizSerial));
            } catch (Exception e) {
                log.error("还款卡单置失败,force模式,执行出错,bank={},bizSerial={}", req.getBank(), bizSerial, e);
                failedBizSerial.add(bizSerial);
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
        if (failedBizSerial.size() == req.getBizSerialList().size()) {
            resp.setCode(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.ALL_ORDER_PROCESSING_FAILED_MSG);
        } else if (!failedBizSerial.isEmpty()) {
            resp.setCode(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_CODE);
            resp.setMessage(ErrorResponse.SOME_ORDER_PROCESSING_FAILED_MSG);
        }
        JSONObject data = new JSONObject();
        data.put("successNum", req.getBizSerialList().size() - failedBizSerial.size());
        data.put("failedNum", failedBizSerial.size());
        data.put("failedBizSerial", failedBizSerial);
        resp.setData(data);
        return resp;
    }


    /**
     * 轻资产卡单置失败
     *
     * @param uid
     * @param bank
     * @param force
     * @return
     * @author bazhandao
     * @date 2023-11-23
     */
    public boolean fixLightCreditFailed(String uid, String bank, boolean force, String assetId) {
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(bank)) {
            return false;
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder().uid(uid).bank(bank).assetId(assetId)
                .build());
        if (creditInfo != null) {
            String bizSerial = creditInfo.getRsv3();
            String lockKey = String.format(BizFlowConstant.FLOW_LOCK_PREFIX, bizSerial);
            boolean isLocked = distributedLock.tryLock(lockKey);
            if (!isLocked) {
                log.warn("卡单置失败,分布式锁获取失败，执行出错,lockKey={}", lockKey);
                return false;
            }
            try {
                // 1. credit_info表
                // update credit_info set credit_status = 'DENIED' where uid = '' and channel = '' and credit_status not in ('DENIED', 'SUCCESS');
                LendForm lendForm = new LendForm();
                lendForm.setUid(uid);
                lendForm.setBank(bank);
                lendForm.setAssetId(assetId);
                creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                        .fund(bank).uid(uid).lendTransBo(LendTransBo.builder()
                                .insideReject(true).lendForm(lendForm)
                                .lendProcess(LendProcessParam.builder().creditResult(CreditApplyResult.builder()
                                        .reason("轻资产授信超时置失败")
                                        .build()).build()).build()).build());
                if (!force) {
                    return false;
                }
                // 2. 业务流：bf_flow_info/bf_process_info/bf_execution表
                // update bf_flow_info set exec_status = 'SUCCESS' where biz_serial = '' and exec_status != 'SUCCESS';
                // update bf_execution set status = 'SUCCESS' where biz_serial = '' and status != 'SUCCESS';
                // update bf_process_info SET exec_status = 'SUCCESS' where biz_serial = '' and exec_status != 'SUCCESS';
                bfFlowService.updateFlowStatusToSuc(Collections.singletonList(creditInfo.getRsv3()));
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
        return true;
    }

    private void runBizFlow(BfFlowInfo bfFlowInfo, SetResultReq req) {
        // 资方业务流输入项
        Map<String, Object> facts = JSON.parseObject(bfFlowInfo.getFacts(), Map.class);
        // 请求参数及处理过程中获取的参数
        LendTransBo lendTransBo = JSONObject.parseObject(JSONObject.parseObject(bfFlowInfo.getRequestParam()).getString("value"), LendTransBo.class);

        String bsKey = Optional.ofNullable(configs.getLendBsKey().get("lend_fail")).orElse("fundcore_stand_set_lend_fail");

        String bizSerial = String.join(lendTransBo.getStageOrderNo(), DateUtils.dateToString(new Date(), DateStyle.YYYYMMDDHHMMSS), lendTransBo.getBank());
        bizFlowFactory.runBizFlow(req.getBank(), bsKey, bizSerial, facts, lendTransBo);

    }

    private String checkStageOrder(StageOrder stageOrder, String bizSerial) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(bizSerial);
        stringBuilder.append(":");
        //判断transLog的状态是不是unknown
        if (!StageOrderStatus.UNKNOWN.name().equals(stageOrder.getHbStatus())) {
            stringBuilder.append("StageOrder状态不为UNKNOWN");
            return stringBuilder.toString();
        }
        return null;
    }

    private String checkTransLog(TransLog transLog) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(transLog.getBizSerial());
        stringBuilder.append(":");
        //判断transLog的状态是不是unknown
        if (!OrderStatusExEnum.UNKNOWN.name().equals(transLog.getResult()) && TransType.LEND.name().equals(transLog.getTransType())) {
            stringBuilder.append("TransLog状态不为UNKNOWN");
            return stringBuilder.toString();
        }

        return null;
    }

    /**
     * 获取amc费用
     *
     * @param stageOrder stageOrder
     * @return int
     */
    private int getAmcFee(StageOrder stageOrder) {
        int amcFee = 0;
        try {
            amcFee = resourceMappingTool.getAmcFee(stageOrder.getUid(), stageOrder.getStageOrderNo());
        } catch (Exception e) {
            log.warn("获取amc费用失败,stageOrderNo={}", stageOrder.getStageOrderNo());
        }
        return amcFee;
    }

}
