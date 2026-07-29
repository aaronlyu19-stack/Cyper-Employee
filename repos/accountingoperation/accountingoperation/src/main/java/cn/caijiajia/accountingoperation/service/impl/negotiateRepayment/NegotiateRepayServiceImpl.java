package cn.caijiajia.accountingoperation.service.impl.negotiateRepayment;

import cn.caijiajia.accountingoperation.bo.AccountAdjustTransLogExtend;
import cn.caijiajia.accountingoperation.bo.NegotiateAdjustBo;
import cn.caijiajia.accountingoperation.bo.NegotiateRepayInfoBo;
import cn.caijiajia.accountingoperation.bo.adjust.AccountAdjustWorkOrderExtBO;
import cn.caijiajia.accountingoperation.bo.adjust.QueryCustomerOrderInfoBo;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.bo.OrderComponentsInfo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AjustOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayBatchCancelDto;
import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayQueryDto;
import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayTrialAmountDto;
import cn.caijiajia.accountingoperation.common.dto.NegotiateRepayTrialDto;
import cn.caijiajia.accountingoperation.common.exception.BizException;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.QueryCustomerOrderInfoReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.StartWorkOrderReq;
import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryCustomerOrderInfoResp;
import cn.caijiajia.accountingoperation.common.resp.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayPageQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.adjust.AdjustSourceEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.domain.AccountAdjustHandleInfo;
import cn.caijiajia.accountingoperation.domain.AccountAdjustTransLog;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.domain.AccountNegotiateFlow;
import cn.caijiajia.accountingoperation.integration.*;
import cn.caijiajia.accountingoperation.repository.RemittanceOrderInfoRepository;
import cn.caijiajia.accountingoperation.repository.negotiateRepayRepository.NegotiateRepayRepository;
import cn.caijiajia.accountingoperation.service.AccountBillWorkShopService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.LoanCoreAdjustService;
import cn.caijiajia.accountingoperation.service.accountadjust.customer.CustomerAccountAdjustService;
import cn.caijiajia.accountingoperation.service.negotiateRepayment.NegotiateRepayService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateIntegrationService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.WorkOrderNoProduceUtil;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.feecalculator.common.constant.AdjustDimensionEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.v2.bo.NegotiateStagePlan;
import cn.caijiajia.feecalculator.common.v2.resp.negotiate.NegotiateTrialResp;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.TagTypeEnum;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.own.service.api.tfm.proto.*;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.feignclient.NegotiateRepaymentClient;
import cn.sunline.feignclient.OfflineReserveRepayClient;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.constant.NegotiateConstants.GuaranteeCompanyInfo;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 17:59
 */
@Service
@Slf4j
public class NegotiateRepayServiceImpl implements NegotiateRepayService {

    @Resource
    private TnqBillClientProxy  billClientProxy;
    @Resource
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Resource
    private RecreateIntegrationService recreateIntegrationService;

    @Resource
    private NegotiateRepayRepository negotiateRepayRepository;
    @Resource
    private NegotiateRepayFeignClientProxy negotiateRepayFeignClientProxy;
    @Resource
    private CustomerAccountAdjustService customerAccountAdjustService;

    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;

    @Autowired
    private NegotiateRepaymentClient loancoreNegotiateClient;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;

    @Autowired
    private AccountAdjustService accountAdjustService;

    @Autowired
    private LoanCoreAdjustService loanCoreAdjustService;

    @Autowired
    private AccountBillWorkShopService accountBillWorkShopService;

    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;

    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;

    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Autowired
    private RemittanceOrderInfoRepository remittanceOrderInfoRepository;


    @Override
    public NegotiateRepayTrialAmountResp negotiateRepayTrialAmount(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq) {
        try {
            negotiateRepaymentTrialReq.setType(NegotiateRepayTrialTypeEnum.AMOUNT);
            // 参数非空校验
            checkParamNegotiateRepaymentTrialReq(negotiateRepaymentTrialReq);
            // 查找订单
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = billClientProxy.findByUidBill(negotiateRepaymentTrialReq.getUid(), negotiateRepaymentTrialReq.getOrderNo(), RangeType.L);
            // 订单状态校验（阻断账单制订单、结清、还款中、待出让、诉讼中、出让、协商还款锁单中）
            validOrder(loanInfoNewItemFeignV2);
            //校验资方或者担保方
            validBankGua(loanInfoNewItemFeignV2);
            //获取最大可调减金额
            Integer maxAdjustAmount = getMaxAdjustAmount(negotiateRepaymentTrialReq);
            Integer unpaidAmt = loanInfoNewItemFeignV2.getUnpaidAmt();
            Integer minNegotiateAmount = unpaidAmt - maxAdjustAmount;
            Integer maxNegotiateAmount = unpaidAmt;
            //获取可协商还款期数
            List<Integer> negotiateStages = getNegotiateStage(loanInfoNewItemFeignV2);
            //获取首期还款日期
            Date firstRepaymentDate = getFirstRepaymentDate();
            NegotiateRepayTrialAmountDto trialAmountDto = NegotiateRepayTrialAmountDto.builder()
                    .leftAmount(unpaidAmt)
                    .minNegotiateAmount(minNegotiateAmount)
                    .maxNegotiateAmount(maxNegotiateAmount)
                    .negotiateStages(negotiateStages)
                    .firstRepaymentDate(firstRepaymentDate)
                    .build();
            NegotiateRepayTrialAmountResp resp = NegotiateRepayTrialAmountResp.builder().data(trialAmountDto).build();
            resp.setStatus(NegotiateRepaymentResultEnum.SUCCESS);
            return resp;
        } catch (BizException ex) {
            log.info("negotiateRepayTrialAmount error", ex);
            NegotiateRepayTrialAmountResp resp = new NegotiateRepayTrialAmountResp();
            resp.setCodeAndMsg(ex.getErrorCode(), ex.getErrorMessage());
            return resp;
        }
    }

    /**
     * 获取可协商还款期数
     * @param loanInfoNewItemFeignV2
     * @return
     */
    private List<Integer> getNegotiateStage(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        Integer loanTerm = loanInfoNewItemFeignV2.getLoanTerm();
        List<Integer> negotiateStages = getLoanTerms(loanInfoNewItemFeignV2.getProductCd());
        negotiateStages.removeIf(e -> e.compareTo(loanTerm) > 0);
        return negotiateStages;
    }

    @Override
    public NegotiateRepayTrialResp negotiateRepayTrial(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq) {
        try{
            negotiateRepaymentTrialReq.setType(NegotiateRepayTrialTypeEnum.PLAN);
            // 参数校验
            checkParamNegotiateRepaymentTrial(negotiateRepaymentTrialReq);
            // 调用算费系统进行算费
            NegotiateRepayTrialResp resp = handleNegotiateRepayTrial(negotiateRepaymentTrialReq);
            resp.setStatus(NegotiateRepaymentResultEnum.SUCCESS);
            return resp;
        }catch (BizException ex) {
            log.info("negotiateRepayTrial error", ex);
            NegotiateRepayTrialResp resp = new NegotiateRepayTrialResp();
            resp.setCodeAndMsg(ex.getErrorCode(), ex.getErrorMessage());
            return resp;
        }
    }


    @Override
    public NegotiateRepayApplyResp negotiateRepayApply(NegotiateRepayApplyReq negotiateRepayApplyReq) {
        try {
            // 参数非空校验
            checkParamNegotiateRepayApplyReq(negotiateRepayApplyReq);
            // 幂等校验
            checkIdempotency(negotiateRepayApplyReq.getBizSerial(), NegotiateRepayProcess.APPLY);
            // 校验申请信息
            NegotiateRepayInfoBo negotiateRepayInfoBo = new NegotiateRepayInfoBo();
            BeanUtils.copyProperties(negotiateRepayApplyReq, negotiateRepayInfoBo);
            checkNegotiateRepayInfo(negotiateRepayInfoBo);
            // 调用loancore提交申请
            NegotiateRepaymentResp negotiateRepaymentResp = loancoreNegotiateApply(negotiateRepayInfoBo);
            // 处理申请结果
            return handleNegotiateRepayApplyResult(negotiateRepayInfoBo, negotiateRepaymentResp);
        }catch (BizException ex) {
            log.info("negotiateRepayApply error", ex);
            NegotiateRepayApplyResp resp = new NegotiateRepayApplyResp();
            resp.setBizSerial(negotiateRepayApplyReq.getBizSerial());
            resp.setCodeAndMsg(ex.getErrorCode(), ex.getErrorMessage());
            return resp;
        }


    }

    /**
     * 参数校验
     * 幂等校验
     * 协议校验
     * 试算状态校验
     * 调账金额计算
     * 调账试算
     * 组装调账记录
     * 组装确认信息
     * 调用loan
     * 处理调账结果
     * 更改协商还款状态
     * @param negotiateRepayConfirmReq
     * @return
     */
    @Override
    public NegotiateRepayConfirmResp negotiateRepayConfirm(NegotiateRepayConfirmReq negotiateRepayConfirmReq) {
        try {
            // 参数非空校验
            checkParamNegotiateRepayConfirmReq(negotiateRepayConfirmReq);
            // 幂等校验
            checkIdempotency(negotiateRepayConfirmReq.getBizSerial(), NegotiateRepayProcess.CONFIRM);
            AccountNegotiateFlow accountNegotiateFlow = negotiateRepayRepository.queryByBizSerial(negotiateRepayConfirmReq.getBizSerial());
            NegotiateRepayInfoBo negotiateRepayInfoBo = buildNegotiateRepayInfoBo(accountNegotiateFlow);
            // 协议校验
            negotiateRepayFeignClientProxy.checkNegotiateContract(negotiateRepayInfoBo);
            return handleNegotiateRepayConfirm(negotiateRepayInfoBo);
        }catch (BizException ex) {
            log.warn("negotiateRepayConfirm error", ex);
            negotiateRepayRepository.updateStatusByBizSerial(negotiateRepayConfirmReq.getBizSerial(), null, null, ex.getErrorMessage());
            NegotiateRepayConfirmResp resp = new NegotiateRepayConfirmResp();
            resp.setCodeAndMsg(ex.getErrorCode(), ex.getErrorMessage());
            return resp;
        }

    }

    /**
     * 协商还款批量取消
     * @param negotiateRepayBatchCancelReq
     * @return
     */
    @Override
    public NegotiateRepayBatchCancelResp negotiateRepayBatchCancel(NegotiateRepayBatchCancelReq negotiateRepayBatchCancelReq) {
        List<String> bizSerials = negotiateRepayBatchCancelReq.getBizSerials();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(bizSerials), "协商还款批量取消请求流水号不能为空");
        Checker.checkAndThrowException(bizSerials.size() > NegotiateConstants.MAX_BATCH_CANCEL_SIZE, "协商还款批量取消请求数量不能超过20");
        List<String> successBizSerials = Lists.newArrayList();
        List<String> failBizSerials = Lists.newArrayList();
        for (String bizSerial : bizSerials) {
            if (negotiateCancel(bizSerial)) {
                successBizSerials.add(bizSerial);
            }else {
                failBizSerials.add(bizSerial);
            }
        }
        NegotiateRepayBatchCancelDto data = NegotiateRepayBatchCancelDto.builder()
                .successBizSerials(successBizSerials)
                .failBizSerials(failBizSerials).build();
        NegotiateRepayBatchCancelResp resp = NegotiateRepayBatchCancelResp.builder()
                .data(data).build();
        resp.setStatus(NegotiateRepaymentResultEnum.SUCCESS);
        return resp;
    }

    // private void handleConfirmException(BizException ex, NegotiateRepayConfirmReq negotiateRepayConfirmReq) {
    //     String errorCode = ex.getErrorCode();
    //     if (StringUtils.isBlank(errorCode))
    //         return;
    //     if (NegotiateRepaymentResultEnum.NEGOTIATE_CONFIRM_LIST.contains(errorCode)){
    //         log.info("协商还款确认失败，结束协商还款工单，bizSerial:{}, 原因：{}", negotiateRepayConfirmReq.getBizSerial(), ex.getErrorMessage());
    //         // 将工单置为失败
    //         negotiateRepayRepository.updateStatusByBizSerial(negotiateRepayConfirmReq.getBizSerial(), null, NegotiateFlowStatusEnum.FAIL, ex.getErrorMessage());
    //     }
    //
    // }

    private NegotiateRepayInfoBo buildNegotiateRepayInfoBo(AccountNegotiateFlow accountNegotiateFlow) {
        NegotiateRepayInfoBo negotiateRepayInfoBo = new NegotiateRepayInfoBo();
        BeanUtils.copyProperties(accountNegotiateFlow, negotiateRepayInfoBo);
        negotiateRepayInfoBo.setOrderNo(accountNegotiateFlow.getBillNo());
        String negotiatePlanInfoStr = accountNegotiateFlow.getNegotiatePlanInfo();
        List<NegotiateRepayTrialDto.NegotiateStagePlanInfo> negotiateStagePlans = JSON.parseArray(negotiatePlanInfoStr, NegotiateRepayTrialDto.NegotiateStagePlanInfo.class);
        negotiateRepayInfoBo.setNegotiateStagePlan(negotiateStagePlans);
        return negotiateRepayInfoBo;
    }

    /**
     *  处理协商还款确认
     *  调账金额计算
     *  调账试算
     *  组装调账记录
     *  组装确认信息
     *  调用loan
     *  处理调账结果
     *  更改协商还款状态
     *
     * @param negotiateRepayInfoBo
     * @return
     */
    private NegotiateRepayConfirmResp handleNegotiateRepayConfirm(NegotiateRepayInfoBo negotiateRepayInfoBo) {
        Integer leftAmount = negotiateRepayInfoBo.getLeftAmount();
        Integer negotiateAmount = negotiateRepayInfoBo.getNegotiateAmount();
        Integer adjustTotalAmount = leftAmount - negotiateAmount;
        boolean needAdjust = adjustTotalAmount.compareTo(0) > 0;
        NegotiateAdjustBo negotiateAdjustBo = null;
        if (needAdjust) {
            log.info("协商还款确认需要调账,bizSerial:{},调账金额：{}", negotiateRepayInfoBo.getBizSerial(), adjustTotalAmount);
            // 获取调账信息并保存
            negotiateAdjustBo = buildNegotiateAdjustBo(negotiateRepayInfoBo, adjustTotalAmount);
        }
        // 组装确认信息
        NegotiateRepaymentConfirmReq negotiateRepaymentConfirmReq = buildNegotiateRepaymentConfirmReq(negotiateRepayInfoBo, negotiateAdjustBo, needAdjust);
        // 调用loan
        NegotiateRepaymentResp negotiateRepaymentLoanResp = negotiateRepayFeignClientProxy.negotiateRepayConfirm(negotiateRepaymentConfirmReq);
        // 处理确认结果
        return handleConfirmResult(negotiateRepaymentLoanResp, negotiateAdjustBo, negotiateRepayInfoBo, needAdjust);
    }

    /**
     * 组装调账信息并保存
     * @param negotiateRepayInfoBo
     * @param adjustTotalAmount
     * @return
     */
    private NegotiateAdjustBo buildNegotiateAdjustBo(NegotiateRepayInfoBo negotiateRepayInfoBo, Integer adjustTotalAmount) {
        if (StringUtils.isNotBlank(negotiateRepayInfoBo.getAdjustWorkOrderNo())) {
            log.info("bizSerial{}协商还款调账信息存在，adjustWorkOrderNo{}", negotiateRepayInfoBo.getBizSerial(), negotiateRepayInfoBo.getAdjustWorkOrderNo());
            // 调账信息已经落表，直接返回调账信息
            AccountAdjustWorkOrder accountAdjustWorkOrder = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(negotiateRepayInfoBo.getAdjustWorkOrderNo());
            List<AccountAdjustTransLog> accountAdjustTransLogs = accountAdjustTransLogRepository.queryTransLogRecoredByWorkOrderNo(negotiateRepayInfoBo.getAdjustWorkOrderNo());
            Checker.checkAndThrowException(Objects.isNull(accountAdjustWorkOrder) || Objects.isNull(accountAdjustTransLogs), "调账明细为空");
            // 组装
            AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = new AccountAdjustBo.AccountAdjustWorkOrderInfo();
            BeanUtils.copyProperties(accountAdjustWorkOrder, accountAdjustWorkOrderInfo);
            List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = accountAdjustTransLogs.stream().map(accountAdjustTransLog -> {
                AccountAdjustBo.AccountAdjustTransLogInfo accountAdjustTransLogInfo = new AccountAdjustBo.AccountAdjustTransLogInfo();
                BeanUtils.copyProperties(accountAdjustTransLog, accountAdjustTransLogInfo);
                return accountAdjustTransLogInfo;
            }).collect(Collectors.toList());
            AccountAdjustBo adjustBo = AccountAdjustBo.builder()
                    .accountAdjustWorkOrderInfo(accountAdjustWorkOrderInfo)
                    .accountAdjustTransLogInfos(accountAdjustTransLogInfos)
                    .orderNo(negotiateRepayInfoBo.getOrderNo()).build();
            log.info("bizSerial{}协商还款调账信息存在，adjustBo{}", negotiateRepayInfoBo.getBizSerial(), JSON.toJSONString(adjustBo));
            return NegotiateAdjustBo.builder().accountAdjustBo(adjustBo).build();
        }
        // 查询可调账订单信息
        QueryCustomerOrderInfoReq customerOrderInfoReq = QueryCustomerOrderInfoReq.builder()
                .uid(negotiateRepayInfoBo.getUid())
                .orderNo(negotiateRepayInfoBo.getOrderNo()).build();
        TnqBillRespFeignV2 byUidBillsV2= customerAccountAdjustService.getOrderList(customerOrderInfoReq);
        QueryCustomerOrderInfoBo queryCustomerOrderInfoBo = QueryCustomerOrderInfoBo.builder().riskAmountRate(Constants.ADJUST_AMOUNT_RATE)
                .requestType(RequestTypeEnum.N)
                .adjustDirection(DirectionEnum.DOWN)
                .adjustExceed(AdjustExceedEnum.A)
                .orderType(AjustOrderTypeEnum.ORDER)
                .adjustType(negotiateRepayInfoBo.getAdjustType())
                .internalHandleId(negotiateRepayInfoBo.getInternalHandleId())
                .adjustTotalAmount(adjustTotalAmount)
                .query(false)
                .checkNegotiate(false)
                .build();
        // 调账试算
        QueryCustomerOrderInfoResp customerOrderInfoResp = customerAccountAdjustService.handleOrderAndAdjustTrial(byUidBillsV2, queryCustomerOrderInfoBo);
        StartWorkOrderReq startWorkOrderReq = buildStartWorkOrderReq(negotiateRepayInfoBo, customerOrderInfoResp);
        // 组装调账记录
        NegotiateAdjustBo negotiateAdjustBo = buildAccountAdjustBo(startWorkOrderReq);
       // 保存调账工单和明细并且更新协商还款订单
        saveNegotiateAdjustInfo(negotiateAdjustBo, negotiateRepayInfoBo);
        return negotiateAdjustBo;
    }

    /**
     * 保存调账工单和明细并且更新协商还款订单
     * @param negotiateAdjustBo
     * @param negotiateRepayInfoBo
     */
    public void saveNegotiateAdjustInfo(NegotiateAdjustBo negotiateAdjustBo, NegotiateRepayInfoBo negotiateRepayInfoBo) {
        String adjustWorkOrder = createWorkNo();
        AccountAdjustBo accountAdjustBo = negotiateAdjustBo.getAccountAdjustBo();
        List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = accountAdjustBo.getAccountAdjustTransLogInfos();
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        accountAdjustWorkOrderInfo.setWorkOrderNo(adjustWorkOrder);
        accountAdjustWorkOrderInfo.setWorkOrderStatusEnum(WorkOrderStatusEnum.FAIL);
        AccountAdjustWorkOrder accountAdjustWorkOrder = buildAccountAdjustWorkOrder(accountAdjustWorkOrderInfo);
        List<AccountAdjustTransLog> transLogs = accountAdjustTransLogInfos.stream().map(transLog->{
            transLog.setWorkOrderNo(adjustWorkOrder);
            AccountAdjustTransLog accountAdjustTransLog = JSON.parseObject(JSON.toJSONString(transLog), AccountAdjustTransLog.class);
            accountAdjustTransLog.setStatus(WorkOrderLockEnum.FAIL.getBizName());
            return accountAdjustTransLog;
        }).collect(Collectors.toList());
        // 保存调账工单和明细并且更新协商还款订单
        negotiateRepayRepository.insertNegotiateAdjustWorkOrderInfo(accountAdjustWorkOrder, transLogs, negotiateRepayInfoBo.getBizSerial());
    }

    /**
     * 处理协商还款确认结果
     * @param negotiateRepaymentLoanResp
     * @param negotiateAdjustBo
     * @param negotiateRepayInfoBo
     * @param needAdjust
     * @return
     */
    private NegotiateRepayConfirmResp handleConfirmResult(NegotiateRepaymentResp negotiateRepaymentLoanResp, NegotiateAdjustBo negotiateAdjustBo, NegotiateRepayInfoBo negotiateRepayInfoBo, boolean needAdjust) {
        // 如果成功
        // 是否调账
        // 调账处理
        // 修改调账记录状态
        // 更改协商还款记录状态
        // 如果失败
        // 记录异常
        NegotiateRepayConfirmResp negotiateRepayConfirmResp = new NegotiateRepayConfirmResp();
        if (negotiateRepaymentLoanResp.getCode().equals(NegotiateRepayLoanStatus.S_000.name())) {
            // 修改表状态
            negotiateRepayRepository.updateStatusByBizSerial(negotiateRepayInfoBo.getBizSerial(), NegotiateFlowStatusEnum.APPLIED,NegotiateFlowStatusEnum.CONFIRMED, null);
            String adjustWorkOrderNo = null;
            if (needAdjust) {
                AccountAdjustBo accountAdjustBo = negotiateAdjustBo.getAccountAdjustBo();
                List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = accountAdjustBo.getAccountAdjustTransLogInfos();
                AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
                adjustWorkOrderNo = accountAdjustWorkOrderInfo.getWorkOrderNo();
                accountAdjustWorkOrderInfo.setWorkOrderStatusEnum(WorkOrderStatusEnum.FINISHED);
                AccountAdjustWorkOrder accountAdjustWorkOrder = buildAccountAdjustWorkOrder(accountAdjustWorkOrderInfo);
                List<AccountAdjustTransLog> transLogs = accountAdjustTransLogInfos.stream().map(transLog->{
                    AccountAdjustTransLog accountAdjustTransLog = JSON.parseObject(JSON.toJSONString(transLog), AccountAdjustTransLog.class);
                    accountAdjustTransLog.setStatus(WorkOrderLockEnum.SUCCESS.getBizName());
                    return accountAdjustTransLog;
                }).collect(Collectors.toList());
                // 调账后处理
                String stageOrderNo = transLogs.get(0).getStageOrderNo();
                Set<String> adjustPlanNos = transLogs.stream().map(AccountAdjustTransLog::getStagePlanNo).collect(Collectors.toSet());
                List<String> preAdjUnPaidPlanNos = loanCoreAdjustService.getUnPaidPlan(stageOrderNo, adjustPlanNos);
                //调整结束,处理核心订单状态 发消息
                loanCoreAdjustService.dealAdjustResult(stageOrderNo, preAdjUnPaidPlanNos, negotiateRepayInfoBo.getBizSerial());
                // 调小贷账
                accountAdjustService.callFocusLoanCoreForAdjustAccount(stageOrderNo, negotiateRepayInfoBo.getBizSerial(), transLogs);
                // 如果是调账结清，需要推送资金组
                accountAdjustService.adjustSettleSendBankgateway(stageOrderNo, negotiateRepayInfoBo.getBizSerial(), accountAdjustWorkOrder, transLogs);
            }
            // 修改状态
            negotiateRepayRepository.updateNegotiateConfirmResult(negotiateRepayInfoBo.getBizSerial(), adjustWorkOrderNo, needAdjust);
            negotiateRepayConfirmResp.setStatus(NegotiateRepaymentResultEnum.SUCCESS);
            log.info("协商还款oancore确认成功，bizSerial:{}, 是否调账：{},协商还款信息：{},调账信息：{}", negotiateRepayInfoBo.getBizSerial(),JSON.toJSONString(negotiateRepayInfoBo), needAdjust,JSON.toJSONString(negotiateAdjustBo));
        } else if (negotiateRepaymentLoanResp.getCode().equals(NegotiateRepayLoanStatus.E_001.name())) {
            log.info("协商还款确认失败，流水号[{}], loancore返回:{}", negotiateRepayInfoBo.getBizSerial(),JSON.toJSONString(negotiateRepaymentLoanResp));
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), negotiateRepaymentLoanResp.getMsg());
        } else {
            log.info("协商还款确认失败，流水号[{}], loancore返回:{}", negotiateRepayInfoBo.getBizSerial(),JSON.toJSONString(negotiateRepaymentLoanResp));
            throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR.getCode(), negotiateRepaymentLoanResp.getMsg());
        }
        return negotiateRepayConfirmResp;


    }

    private AccountAdjustWorkOrder buildAccountAdjustWorkOrder(AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        AccountAdjustWorkOrder accountAdjustWorkOrder = AccountAdjustWorkOrderRepository.buildRecord(accountAdjustWorkOrderInfo);
        accountAdjustWorkOrder.setAuditor(NegotiateConstants.SYSTEM);
        accountAdjustWorkOrder.setAuditorDate(new Date());
        accountAdjustWorkOrder.setOperator(NegotiateConstants.SYSTEM);
        return accountAdjustWorkOrder;
    }

    /**
     * 生成工单号
     * @return
     */
    private String createWorkNo(){
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.ACCOUNT_ADJUST_EXTEND);
        log.info("生成新的工单号 = {}", workOrderNo);
        return workOrderNo;
    }

    /**
     * 组装确认信息
     *
     * @param negotiateRepayInfoBo
     * @param negotiateAdjustBo
     * @param needAdjust
     * @return
     */
    private NegotiateRepaymentConfirmReq buildNegotiateRepaymentConfirmReq(NegotiateRepayInfoBo negotiateRepayInfoBo, NegotiateAdjustBo negotiateAdjustBo, boolean needAdjust) {
        NegotiateRepaymentConfirmReq negotiateRepaymentConfirmReq = new NegotiateRepaymentConfirmReq();
        negotiateRepaymentConfirmReq.setBizSerial(negotiateRepayInfoBo.getBizSerial());
        negotiateRepaymentConfirmReq.setNegotiateDate(new Date());
        // 协商还款计划明细
        List<NegotiateRepaymentConfirmReq.NegotiateStagePlan> negotiateStagePlans = negotiateRepayInfoBo.getNegotiateStagePlan().stream().map(e -> {
            NegotiateRepaymentConfirmReq.NegotiateStagePlan negotiateStagePlan = new NegotiateRepaymentConfirmReq.NegotiateStagePlan();
            negotiateStagePlan.setStageNo(e.getStageNo());
            negotiateStagePlan.setAmount(e.getTotalAmount());
            negotiateStagePlan.setLeftAmount(e.getTotalAmount());
            negotiateStagePlan.setPaidAmount(0);
            negotiateStagePlan.setRepaymentDate(e.getRepaymentDate());
            return negotiateStagePlan;
        }).collect(Collectors.toList());
        negotiateRepaymentConfirmReq.setNegotiateStagePlanList(negotiateStagePlans);
        if (needAdjust) {
            // 调账记录明细
            QueryCustomerOrderInfoReq customerOrderInfoReq = QueryCustomerOrderInfoReq.builder()
                    .uid(negotiateRepayInfoBo.getUid())
                    .orderNo(negotiateRepayInfoBo.getOrderNo()).build();
            LoanInfoNewItemFeignV2 byUidBillsV2 = billClientProxy.findByUidBill(negotiateRepayInfoBo.getUid(), negotiateRepayInfoBo.getOrderNo(), RangeType.T);
            Map<String, String> stageId2NoMap = byUidBillsV2.getTermList().stream().collect(Collectors.toMap(LoanTermNewItemFeignV2::getTermId, LoanTermNewItemFeignV2::getTermNo));
            AccountAdjustBo accountAdjustBo = negotiateAdjustBo.getAccountAdjustBo();
            List<NegotiateRepaymentConfirmReq.NegotiateRepaymentAdjustInfo> negotiateRepaymentAdjustInfos = accountAdjustBo.getAccountAdjustTransLogInfos().stream().map(accountAdjustTransLogInfo -> {
                NegotiateRepaymentConfirmReq.NegotiateRepaymentAdjustInfo negotiateRepaymentAdjustInfo = new NegotiateRepaymentConfirmReq.NegotiateRepaymentAdjustInfo();
                negotiateRepaymentAdjustInfo.setStagePlanNo(accountAdjustTransLogInfo.getStagePlanNo());
                negotiateRepaymentAdjustInfo.setStageNo(Integer.valueOf(stageId2NoMap.get(accountAdjustTransLogInfo.getStagePlanNo())));
                negotiateRepaymentAdjustInfo.setPrincipalAdjust(-accountAdjustTransLogInfo.getPrincipal());
                negotiateRepaymentAdjustInfo.setInterestAdjust(-accountAdjustTransLogInfo.getFee());
                negotiateRepaymentAdjustInfo.setPenAdjust(-accountAdjustTransLogInfo.getInterest());
                negotiateRepaymentAdjustInfo.setGuaranteeAdjust(-accountAdjustTransLogInfo.getWarrantyFee());
                AccountAdjustTransLogExtend planExtend = JSONObject.parseObject(accountAdjustTransLogInfo.getExtend(), AccountAdjustTransLogExtend.class);
                if (planExtend.getWarrantyFeeOut() != null && planExtend.getWarrantyFeeOut() > 0) {
                    negotiateRepaymentAdjustInfo.setGuaranteeOutAdjust(-planExtend.getWarrantyFeeOut());
                }
                if (planExtend.getWarrantyFeeIn() != null && planExtend.getWarrantyFeeIn() > 0) {
                    negotiateRepaymentAdjustInfo.setGuaranteeInAdjust(-planExtend.getWarrantyFeeIn());
                }
                return negotiateRepaymentAdjustInfo;

            }).collect(Collectors.toList());
            negotiateRepaymentConfirmReq.setNegotiateRepaymentAdjustInfoList(negotiateRepaymentAdjustInfos);
        }
        log.info("协商还款组装loancore确认信息成功，bizSerial:{}, 协商还款信息：{},调账信息：{}", negotiateRepayInfoBo.getBizSerial(),JSON.toJSONString(negotiateRepayInfoBo), JSON.toJSONString(negotiateAdjustBo));
        return negotiateRepaymentConfirmReq;
    }

    private NegotiateAdjustBo buildAccountAdjustBo(StartWorkOrderReq startWorkOrderReq) {
        // 参数校验
        customerAccountAdjustService.checkParamStartWorkOrderReq(startWorkOrderReq);
        // 过滤请求参数，只保留调账的成分
        customerAccountAdjustService.filterComponent(startWorkOrderReq);
        // 获取提交的订单
        List<String> orderCollect = startWorkOrderReq.getOrderInfoList().stream().map(StartWorkOrderReq.AccountAdjustTrial::getOrderNo).distinct().collect(Collectors.toList());
        TnqBillRespFeignV2 byUidBillsV2 = tnqBillClientProxy.findByUidBillsV2(null, orderCollect, RangeType.T);
        List<String> planNoCollect = startWorkOrderReq.getOrderInfoList().stream().map(StartWorkOrderReq.AccountAdjustTrial::getStagePlanInfoList).flatMap(Collection::stream).map(StartWorkOrderReq.AccountAdjustTrial.PlanInfos::getStagePlanNo).collect(Collectors.toList());
        // 过滤前端提交的分期
        customerAccountAdjustService.filterPlanNo(byUidBillsV2, planNoCollect);
        Checker.checkAndThrowException(org.apache.commons.collections4.CollectionUtils.isEmpty(byUidBillsV2.getLoanList()), Constants.ADJUST_TRAIL_EXCEPTION);

        String uid = byUidBillsV2.getLoanList().get(0).getUid();
        // 客户最大逾期天数
        int maxOverDueDays = billClientProxy.getMaxOverDueDays(uid, RangeType.L);
        boolean isThrowCjjException = true;

        int totalLeftPrincipal = customerAccountAdjustService.validConcurrencyAndBackTotalLeftPrin(byUidBillsV2, startWorkOrderReq, orderCollect, planNoCollect);
        customerAccountAdjustService.checkAdjustOrder(byUidBillsV2, startWorkOrderReq,isThrowCjjException);
        // 组装新增工单的字段参数
        AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO = accountAdjustService.buildAccountAdjustWorkOrderExtBO(maxOverDueDays,
                AdjustDimensionEnum.LONGITUDINAL, AdjustSourceEnum.NEGOTIATE_REPAY, startWorkOrderReq.getExpireDayAutoAdjust(), uid, null);
        //创建工单数据（所有的分期）
        AccountAdjustBo accountAdjustBo = accountAdjustService.buildAccountAdjustBoByCustomer(startWorkOrderReq, byUidBillsV2,
                totalLeftPrincipal, accountAdjustWorkOrderExtBO);
        // 组装经办信息
        AccountAdjustHandleInfo accountAdjustHandleInfo = customerAccountAdjustService.buildAccountAdjustHandleInfo(startWorkOrderReq, accountAdjustBo);
        return NegotiateAdjustBo.builder().accountAdjustBo(accountAdjustBo)
                .accountAdjustHandleInfo(accountAdjustHandleInfo).build();

    }

    /**
     * 将试算结果转换成提交工单结果
     * @param negotiateRepayInfoBo
     * @param customerOrderInfoResp
     * @return
     */
    private StartWorkOrderReq buildStartWorkOrderReq(NegotiateRepayInfoBo negotiateRepayInfoBo, QueryCustomerOrderInfoResp customerOrderInfoResp) {

        Integer adjustTotalAmount = negotiateRepayInfoBo.getLeftAmount() - negotiateRepayInfoBo.getNegotiateAmount();
        // 组装调账记录
        StartWorkOrderReq startWorkOrderReq = StartWorkOrderReq.builder()
                .requestType(RequestTypeEnum.N)
                .orderMaxAdjustAmount(customerOrderInfoResp.getOrderMaxAdjustAmount())
                .uidMaxAdjustAmount(customerOrderInfoResp.getUidMaxAdjustAmount())
                .adjustExceed(AdjustExceedEnum.A)
                .adjustDirection(DirectionEnum.DOWN)
                .adjustType(negotiateRepayInfoBo.getAdjustType())
                .adjustReason(NegotiateConstants.NEGOTIATE_ADJUST_REASON)
                .adjustTotalAmount(adjustTotalAmount)
                .description("协商还款自动调账")
                .operator(NegotiateConstants.SYSTEM)
                .handledId(negotiateRepayInfoBo.getHandleId()).build();

        List<StartWorkOrderReq.AccountAdjustTrial> accountAdjustTrials = customerOrderInfoResp.getOrderInfoList().stream().map(e -> {
            StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial = new StartWorkOrderReq.AccountAdjustTrial();
            BeanUtils.copyProperties(e, accountAdjustTrial);
            accountAdjustTrial.setTotalLeftEarlySettle(e.getTotalLeftPrepaymentFee());
            List<StartWorkOrderReq.AccountAdjustTrial.PlanInfos> planInfosList = e.getStagePlanInfoList().stream().map(stageItem -> {
                StartWorkOrderReq.AccountAdjustTrial.PlanInfos planInfo = new StartWorkOrderReq.AccountAdjustTrial.PlanInfos();
                planInfo.setStagePlanNo(stageItem.getStagePlanNo());
                planInfo.setExceedStatus(stageItem.getExceedStatus());
                planInfo.setObtainedLabel(stageItem.getObtainedLabel());
                Map<ComponentsEnum, QueryCustomerOrderInfoResp.AdjustComponentInfo> adjustComponentInfoMap = stageItem.getAdjustComponentInfos().stream()
                        .collect(Collectors.toMap(QueryCustomerOrderInfoResp.AdjustComponentInfo::getComponents, Function.identity()));
                List<StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> adjustComponentInfos = stageItem.getPreAdjustComponentInfos().stream().filter(cur->!ComponentsEnum.PRINCIPAL.equals(cur.getComponents())).map(preAdjustComponentInfo -> {
                    StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo adjustComponentInfo = new StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo();
                    adjustComponentInfo.setComponents(preAdjustComponentInfo.getComponents());
                    adjustComponentInfo.setLeftAmount(preAdjustComponentInfo.getLeftAmount());
                    QueryCustomerOrderInfoResp.AdjustComponentInfo adjustComponentInfo1 = adjustComponentInfoMap.get(preAdjustComponentInfo.getComponents());
                    Integer adjustComponentAmount = (Objects.nonNull(adjustComponentInfo1) && Objects.nonNull(adjustComponentInfo1.getAmount())) ? adjustComponentInfo1.getAmount() : 0;
                    adjustComponentInfo.setAmount(adjustComponentAmount);
                    return adjustComponentInfo;

                }).collect(Collectors.toList());
                planInfo.setAdjustComponentInfos(adjustComponentInfos);
                return planInfo;

            }).collect(Collectors.toList());
            accountAdjustTrial.setStagePlanInfoList(planInfosList);
            return accountAdjustTrial;

        }).collect(Collectors.toList());
        startWorkOrderReq.setOrderInfoList(accountAdjustTrials);
        return startWorkOrderReq;
    }


    private void checkParamNegotiateRepayConfirmReq(NegotiateRepayConfirmReq negotiateRepayConfirmReq) {
        Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepayConfirmReq.getBizSerial()), "流水号不能为空");
    }

    @Override
    public NegotiateRepayCancelResp negotiateRepayCancel(NegotiateRepayCancelReq negotiateRepayCancelReq) {
        try {
            // 参数非空校验
            checkParamNegotiateRepayCancelReq(negotiateRepayCancelReq);
            // 幂等校验
            checkIdempotency(negotiateRepayCancelReq.getBizSerial(), NegotiateRepayProcess.CANCEL);
            // 调用取消
            NegotiateRepayCancelResp resp = new NegotiateRepayCancelResp();
            if(loancoreNegotiateCancel(negotiateRepayCancelReq.getBizSerial())) {
                // 修改状态
                negotiateRepayRepository.updateStatusByBizSerial(negotiateRepayCancelReq.getBizSerial(), NegotiateFlowStatusEnum.APPLIED, NegotiateFlowStatusEnum.CANCEL, null);
                resp.setStatus(NegotiateRepaymentResultEnum.SUCCESS);
            } else {
                resp.setStatus(NegotiateRepaymentResultEnum.SYSTEM_ERROR);
            }
            return resp;
        } catch (BizException ex) {
            log.info("negotiateRepayCancel error", ex);
            NegotiateRepayCancelResp resp = new NegotiateRepayCancelResp();
            resp.setCodeAndMsg(ex.getErrorCode(), ex.getErrorMessage());
            return resp;
        }

    }

    @Override
    public NegotiateRepayQueryRecordResp negotiateRepayQueryRecord(NegotiateRepayQueryRecordReq queryRecordReq) {
        try {
            // 参数校验
            checkParamNegotiateRepayQueryReq(queryRecordReq);
            return handleNegotiateRepayQuery(queryRecordReq);
        } catch (BizException ex) {
            log.info("negotiateRepayQuery error", ex);
            NegotiateRepayQueryRecordResp resp = new NegotiateRepayQueryRecordResp();
            resp.setCodeAndMsg(ex.getErrorCode(), ex.getErrorMessage());
            return resp;
        }
    }

    public NegotiateRepayQueryRecordResp handleNegotiateRepayQuery(NegotiateRepayQueryRecordReq queryRecordReq) {
        NegotiateRepayQueryRecordResp resp = new NegotiateRepayQueryRecordResp();
        NegotiateRepaymentQueryReq negotiateRepaymentQueryReq = new NegotiateRepaymentQueryReq();
        BeanUtils.copyProperties(queryRecordReq, negotiateRepaymentQueryReq);
        NegotiateRepaymentQueryResp negotiateRepaymentQueryResp = negotiateRepayFeignClientProxy.negotiateRepayQuery(negotiateRepaymentQueryReq);
        if (negotiateRepaymentQueryResp.getCode().equals(NegotiateRepayLoanStatus.S_000.name())) {
            NegotiateRepayQueryDto negotiateRepayQueryDto = NegotiateRepayQueryDto.builder().negotiateRecordList(Lists.newArrayList()).build();
            negotiateRepaymentQueryResp.getNegotiateRecordList().forEach(negotiateRecord -> {
                AccountNegotiateFlow accountNegotiateFlow = negotiateRepayRepository.queryByBizSerial(negotiateRecord.getBizSerial());
                Checker.checkAndThrowException(Objects.isNull(accountNegotiateFlow), "记录不存在bizserial:" + negotiateRecord.getBizSerial());
                negotiateRecord.setFirstRepaymentDate(accountNegotiateFlow.getFirstRepaymentDate());
            });
            negotiateRepayQueryDto.getNegotiateRecordList().addAll(negotiateRepaymentQueryResp.getNegotiateRecordList());
            resp.setStatus(NegotiateRepaymentResultEnum.SUCCESS);
            resp.setData(negotiateRepayQueryDto);
        }else if (negotiateRepaymentQueryResp.getCode().equals(NegotiateRepayLoanStatus.E_001.name())){
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR);
        } else {
            throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR);
        }
        return resp;
    }

    private void checkIdempotency(String bizSerial, NegotiateRepayProcess negotiateRepayProcess) {
        AccountNegotiateFlow accountNegotiateFlow = negotiateRepayRepository.queryByBizSerial(bizSerial);
        if (NegotiateRepayProcess.APPLY.equals(negotiateRepayProcess)) {
            if (Objects.isNull(accountNegotiateFlow))
                return;
            throw new BizException(NegotiateRepaymentResultEnum.SUCCESS.getCode(), "协商还款申请幂等提交成功");

        }else if (NegotiateRepayProcess.CANCEL.equals(negotiateRepayProcess)) {
            if (Objects.isNull(accountNegotiateFlow))
                return;
            NegotiateFlowStatusEnum statusEnum = NegotiateFlowStatusEnum.getEnumByBizName(accountNegotiateFlow.getStatus());
            if (Objects.isNull(statusEnum)) {
                throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR);
            }

            if (statusEnum.equals(NegotiateFlowStatusEnum.APPLIED) || statusEnum.equals(NegotiateFlowStatusEnum.CANCEL)) {
                return;
            }
            log.warn("取消协商还款申请失败，流水号[{}],当前状态[{}]", bizSerial, statusEnum.getName());
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), "当前协商还款状态不可取消,状态为：" + statusEnum.getName());
        } else if (NegotiateRepayProcess.CONFIRM.equals(negotiateRepayProcess)) {
            if (Objects.isNull(accountNegotiateFlow))
                throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR.getCode(), "协商还款申请记录不存在");
            NegotiateFlowStatusEnum statusEnum = NegotiateFlowStatusEnum.getEnumByBizName(accountNegotiateFlow.getStatus());
            if (Objects.isNull(statusEnum))
                throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR);
            if (statusEnum.equals(NegotiateFlowStatusEnum.APPLIED) || statusEnum.equals(NegotiateFlowStatusEnum.CONFIRMED))
                return;
            if (statusEnum.equals(NegotiateFlowStatusEnum.SUCCESS))
                throw new BizException(NegotiateRepaymentResultEnum.SUCCESS.getCode(), "协商还款确认成功");
            log.warn("协商还款确认失败，流水号[{}],当前状态[{}]", bizSerial, statusEnum.getBizName());
            throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR);

        }

    }

    /**
     * 记录申请结果
     * @param negotiateRepayInfoBo
     * @param negotiateRepaymentResp
     */
    private NegotiateRepayApplyResp handleNegotiateRepayApplyResult(NegotiateRepayInfoBo negotiateRepayInfoBo, NegotiateRepaymentResp negotiateRepaymentResp) {
        Checker.checkAndThrowException(Objects.isNull(negotiateRepaymentResp) || StringUtils.isBlank(negotiateRepaymentResp.getCode()), "loancore申请异常");
        NegotiateRepayApplyResp negotiateRepayApplyResp = new NegotiateRepayApplyResp();
        negotiateRepayApplyResp.setBizSerial(negotiateRepayInfoBo.getBizSerial());
        if (negotiateRepaymentResp.getCode().equals(NegotiateRepayLoanStatus.S_000.name())) {
            // 插入成功数据
            negotiateRepayRepository.insertRecord(negotiateRepayInfoBo, NegotiateFlowStatusEnum.APPLIED);
            // 保存调账明细
            NegotiateAdjustBo negotiateAdjustBo = saveNegotiateAdjustWorkOrderInfo(negotiateRepayInfoBo);
            // 获取订单成分信息
            List<OrderComponentsInfo> orderComponentsInfos = getOrderComponentsInfo(negotiateRepayInfoBo, negotiateAdjustBo);
            negotiateRepayApplyResp.setStatus(NegotiateRepaymentResultEnum.SUCCESS);
            negotiateRepayApplyResp.setOrderComponentsInfos(orderComponentsInfos);
        }else if (negotiateRepaymentResp.getCode().equals(NegotiateRepayLoanStatus.E_001.name())) {
            log.info("协商还款确认失败，流水号[{}]", negotiateRepayInfoBo.getBizSerial());
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), negotiateRepaymentResp.getMsg());
        } else {
            throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR.getCode(), negotiateRepaymentResp.getMsg());
        }
        return negotiateRepayApplyResp;
    }

    /**
     * 获取订单成分信息
     * @param negotiateRepayInfoBo
     * @param negotiateAdjustBo
     * @return
     */
    private List<OrderComponentsInfo> getOrderComponentsInfo(NegotiateRepayInfoBo negotiateRepayInfoBo, NegotiateAdjustBo negotiateAdjustBo) {
        List<String> orders = Collections.singletonList(negotiateRepayInfoBo.getOrderNo());
        AccountAdjustBo accountAdjustBo = null;
        if (Objects.nonNull(negotiateAdjustBo) && Objects.nonNull(negotiateAdjustBo.getAccountAdjustBo())) {
            accountAdjustBo = negotiateAdjustBo.getAccountAdjustBo();
        }
        return customerAccountAdjustService.getOrderComponentsInfoList(orders, accountAdjustBo);
    }

    /**
     * 保存调账明细
     * @param negotiateRepayInfoBo
     */
    private NegotiateAdjustBo saveNegotiateAdjustWorkOrderInfo(NegotiateRepayInfoBo negotiateRepayInfoBo) {
        Integer leftAmount = negotiateRepayInfoBo.getLeftAmount();
        Integer negotiateAmount = negotiateRepayInfoBo.getNegotiateAmount();
        Integer adjustTotalAmount = leftAmount - negotiateAmount;
        boolean needAdjust = adjustTotalAmount.compareTo(0) > 0;
        NegotiateAdjustBo negotiateAdjustBo = null;
        if (needAdjust) {
            log.info("协商还款需要调账,bizSerial:{},调账金额：{}", negotiateRepayInfoBo.getBizSerial(), adjustTotalAmount);
            // 获取调账信息并保存
            negotiateAdjustBo = buildNegotiateAdjustBo(negotiateRepayInfoBo, adjustTotalAmount);
        }
        return negotiateAdjustBo;
    }

    /**
     * 调用loancore提交申请
     *
     * @param negotiateRepayApplyReq
     * @return
     */
    private NegotiateRepaymentResp loancoreNegotiateApply(NegotiateRepayInfoBo negotiateRepayApplyReq) {
        NegotiateRepaymentApplyReq negotiateRepaymentApplyReq = new NegotiateRepaymentApplyReq();
        negotiateRepaymentApplyReq.setBizSerial(negotiateRepayApplyReq.getBizSerial());
        negotiateRepaymentApplyReq.setOrderNo(negotiateRepayApplyReq.getOrderNo());
        negotiateRepaymentApplyReq.setNegotiateAmount(negotiateRepayApplyReq.getNegotiateAmount());
        negotiateRepaymentApplyReq.setNegotiateStage(negotiateRepayApplyReq.getNegotiateStage());
        negotiateRepaymentApplyReq.setFirstRepaymentDate(negotiateRepayApplyReq.getFirstRepaymentDate());
        return loancoreNegotiateClient.apply(negotiateRepaymentApplyReq);

    }

    /**
     * 调用loancore取消接口
     * @param bizSerial
     */
    public boolean loancoreNegotiateCancel(String bizSerial) {
        NegotiateRepaymentCancelReq negotiateRepaymentCancelReq = new NegotiateRepaymentCancelReq();
        negotiateRepaymentCancelReq.setBizSerial(bizSerial);
        try {
            NegotiateRepaymentResp resp = negotiateRepayFeignClientProxy.loancoreNegotiateCancel(negotiateRepaymentCancelReq);
            if (Objects.nonNull(resp) && StringUtils.isNotBlank(resp.getCode()) && StringUtils.equals(resp.getCode(), NegotiateRepayLoanStatus.S_000.name()))
                return true;
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    /**
     * 校验申请信息状态
     * 1. 检查协商还款金额、期数、首期还款日是否正确
     * 2. 检查订单状态剩余金额、协商还款试算结果是否一致
     *
     * @param negotiateRepayInfoBo
     */
    private void checkNegotiateRepayInfo(NegotiateRepayInfoBo negotiateRepayInfoBo) {
        NegotiateRepaymentTrialReq repaymentTrialReq = new NegotiateRepaymentTrialReq();
        BeanUtils.copyProperties(negotiateRepayInfoBo, repaymentTrialReq);
        NegotiateRepayTrialResp negotiateRepayTrialResp = negotiateRepayTrial(repaymentTrialReq);
        NegotiateRepayTrialDto respData = negotiateRepayTrialResp.getData();
        if (Objects.isNull(respData)) {
            throw new BizException(negotiateRepayTrialResp.getCode(), negotiateRepayTrialResp.getMsg());
        }
        checkNegotiateStagePlan(negotiateRepayInfoBo, respData);

    }

    /**
     * 校验试算结果是否发生变化
     * @param negotiateRepayInfoBo
     * @param respData
     */
    private void checkNegotiateStagePlan(NegotiateRepayInfoBo negotiateRepayInfoBo, NegotiateRepayTrialDto respData) {
        try {
            //校验订单剩余未还
            Checker.checkAndThrowException(!negotiateRepayInfoBo.getLeftAmount().equals(respData.getLeftAmount()), "订单剩余未还金额不一致");
            int sum = negotiateRepayInfoBo.getNegotiateStagePlan().stream().mapToInt(NegotiateRepayTrialDto.NegotiateStagePlanInfo::getTotalAmount).sum();
            //校验协商还款金额是否发生变化
            Checker.checkAndThrowException(!respData.getNegotiateAmount().equals(sum), "校验协商还款金额不一致");
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.NEGOTIATE_STAGE_PLAN_TRIAL_CHANGE.getCode(), e.getMessage());
        }
    }




    /**
     * 调用算费系统进行算费
     * @param negotiateRepaymentTrialReq
     * @return
     */
    private NegotiateRepayTrialResp handleNegotiateRepayTrial(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq) {
        // 调用算费
        NegotiateTrialResp negotiateTrialResp = negotiateRepayFeignClientProxy.negotiateRepayTrial(negotiateRepaymentTrialReq);
        List<NegotiateRepayTrialDto.NegotiateStagePlanInfo> negotiateStagePlans = negotiateTrialResp.getNegotiateStagePlanList()
                .stream().map(negotiateStagePlan -> NegotiateRepayTrialDto.NegotiateStagePlanInfo.builder()
                        .stageNo(negotiateStagePlan.getStageNo())
                        .totalAmount(negotiateStagePlan.getTotalAmount())
                        .repaymentDate(negotiateStagePlan.getRepaymentDate()).build())
                .collect(Collectors.toList());
        int negotiateAmount = negotiateTrialResp.getNegotiateStagePlanList().stream().mapToInt(NegotiateStagePlan::getTotalAmount).sum();
        Checker.checkAndThrowException(!negotiateRepaymentTrialReq.getNegotiateAmount().equals(negotiateAmount), "协商还款试算金额不一致");
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = billClientProxy.findByUidBill(negotiateRepaymentTrialReq.getUid(), negotiateRepaymentTrialReq.getOrderNo(), RangeType.L);
        NegotiateRepayTrialDto negotiateRepayTrialDto = NegotiateRepayTrialDto.builder()
                .leftAmount(loanInfoNewItemFeignV2.getUnpaidAmt())
                .negotiateAmount(negotiateRepaymentTrialReq.getNegotiateAmount())
                .negotiateStagePlan(negotiateStagePlans).build();
        return NegotiateRepayTrialResp.builder().data(negotiateRepayTrialDto).build();
    }

    /**
     * 协商还款参数校验
     * @param negotiateRepaymentTrialReq
     */
    public void checkParamNegotiateRepaymentTrial(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq) {
        NegotiateRepayTrialTypeEnum trialType = negotiateRepaymentTrialReq.getType();
        // 参数非空校验
        checkParamNegotiateRepaymentTrialReq(negotiateRepaymentTrialReq);
        // 获取当前可协商还款参数
        NegotiateRepayTrialAmountResp negotiateRepayTrialAmountResp = negotiateRepayTrialAmount(negotiateRepaymentTrialReq);
        // 校验可协商还款参数
        checkNegotiateRepayTrialRange(negotiateRepaymentTrialReq,negotiateRepayTrialAmountResp);
        negotiateRepaymentTrialReq.setType(trialType);
    }

    /**
     * 校验可协商还款参数
     *
     * @param negotiateRepaymentTrialReq
     * @param negotiateRepayTrialAmountResp
     */

    private void checkNegotiateRepayTrialRange(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq, NegotiateRepayTrialAmountResp negotiateRepayTrialAmountResp) {
        NegotiateRepayTrialAmountDto respData = negotiateRepayTrialAmountResp.getData();
        if (Objects.isNull(respData)) {
            throw new BizException(negotiateRepayTrialAmountResp.getCode(), negotiateRepayTrialAmountResp.getMsg());
        }
        // 校验还款金额
        checkNegotiateAmount(negotiateRepaymentTrialReq.getNegotiateAmount(), respData.getMinNegotiateAmount(), respData.getMaxNegotiateAmount());
        // 校验还款期数
        checkNegotiateStage(negotiateRepaymentTrialReq.getNegotiateStage(), respData.getNegotiateStages());
        // 校验还款日期
        checkFirstRepaymentDate(negotiateRepaymentTrialReq.getFirstRepaymentDate(), respData.getFirstRepaymentDate());
    }

    /**
     * 校验还款日期
     * @param firstRepaymentDate
     * @param LastFirstRepaymentDate
     */
    private void checkFirstRepaymentDate(Date firstRepaymentDate, Date LastFirstRepaymentDate) {
        try {
            Checker.checkAndThrowException(Objects.isNull(firstRepaymentDate) || Objects.isNull(LastFirstRepaymentDate), "首次还款日期不正确");
            Checker.checkAndThrowException(firstRepaymentDate.after(LastFirstRepaymentDate) || firstRepaymentDate.before(new Date()),"首次还款日期不正确");
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.FIRST_REPAYMENT_DATE_ERROR);
        }
    }

    /**
     * 校验还款期数
     * @param negotiateStage
     * @param negotiateStages
     */
    private void checkNegotiateStage(Integer negotiateStage, List<Integer> negotiateStages) {
        try {
            Checker.checkAndThrowException(Objects.isNull(negotiateStage) || CollectionUtils.isEmpty(negotiateStages), "校验协商还款期数异常");
            Checker.checkAndThrowException(!negotiateStages.contains(negotiateStage),"期数不正确");
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.NEGOTIATE_STAGE_ERROR);
        }
    }

    /**
     * 校验协商还款金额
     * @param negotiateAmount
     * @param minNegotiateAmount
     * @param maxNegotiateAmount
     */
    private void checkNegotiateAmount(Integer negotiateAmount, Integer minNegotiateAmount, Integer maxNegotiateAmount) {
        try {
            Checker.checkAndThrowException(ObjectUtils.anyNull(negotiateAmount, minNegotiateAmount, maxNegotiateAmount), "校验协商还款金额异常");
            Checker.checkAndThrowException(!(negotiateAmount.compareTo(minNegotiateAmount) >= 0 && negotiateAmount.compareTo(maxNegotiateAmount) <= 0),"校验协商还款金额异常");
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.NEGOTIATE_AMOUNT_ERROR);
        }
    }


    /**
     * 协商还款试算参数非空校验
     * @param negotiateRepaymentTrialReq
     */
    public void checkParamNegotiateRepaymentTrialReq(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq) {
        try {
            Checker.checkAndThrowException(Objects.isNull(negotiateRepaymentTrialReq.getType()), "试算类型不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepaymentTrialReq.getUid()), "用户uid不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepaymentTrialReq.getOrderNo()), "订单号不能为空");
            Checker.checkAndThrowException(Objects.isNull(negotiateRepaymentTrialReq.getHandleId()), "经办id不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepaymentTrialReq.getInternalHandleId()), "内部经办id不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepaymentTrialReq.getAdjustType()), "调账类型");
            if (NegotiateRepayTrialTypeEnum.PLAN.equals(negotiateRepaymentTrialReq.getType())) {
                Checker.checkAndThrowException(Objects.isNull(negotiateRepaymentTrialReq.getNegotiateAmount()), "协商还款金额不能为空");
                Checker.checkAndThrowException(Objects.isNull(negotiateRepaymentTrialReq.getNegotiateStage()), "协商还款期数不能为空");
                Checker.checkAndThrowException(Objects.isNull(negotiateRepaymentTrialReq.getFirstRepaymentDate()), "协商还款首次还款日期不能为空");
            }
            // 检查内部经办信息
            checkInternalHandleId(negotiateRepaymentTrialReq.getInternalHandleId());
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), e.getMessage());
        }
    }

    /**
     * 协商还款申请参数非空校验
     * @param negotiateRepayApplyReq
     */
    private void checkParamNegotiateRepayApplyReq(NegotiateRepayApplyReq negotiateRepayApplyReq) {
        try {
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepayApplyReq.getBizSerial()), "申请流水号不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepayApplyReq.getOrderNo()), "订单号不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepayApplyReq.getUid()), "用户uid不能为空");
            Checker.checkAndThrowException(Objects.isNull(negotiateRepayApplyReq.getHandleId()), "经办id不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepayApplyReq.getInternalHandleId()), "内部经办id不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepayApplyReq.getAdjustType()), "调账类型");
            Checker.checkAndThrowException(Objects.isNull(negotiateRepayApplyReq.getNegotiateAmount()), "协商还款金额不能为空");
            Checker.checkAndThrowException(Objects.isNull(negotiateRepayApplyReq.getNegotiateStage()), "协商还款期数不能为空");
            Checker.checkAndThrowException(Objects.isNull(negotiateRepayApplyReq.getFirstRepaymentDate()), "协商还款首次还款日期不能为空");
            Checker.checkAndThrowException(Objects.isNull(negotiateRepayApplyReq.getLeftAmount()), "订单剩余未还总金额不能为空");
            Checker.checkAndThrowException(CollectionUtils.isEmpty(negotiateRepayApplyReq.getNegotiateStagePlan()), "协商还款计划不能为空");
            // 检查内部经办信息
            checkInternalHandleId(negotiateRepayApplyReq.getInternalHandleId());
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), e.getMessage());
        }
    }

    private void checkParamNegotiateRepayCancelReq(NegotiateRepayCancelReq negotiateRepayCancelReq ) {
        try {
            Checker.checkAndThrowException(StringUtils.isBlank(negotiateRepayCancelReq.getBizSerial()), "申请流水号不能为空");
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), e.getMessage());
        }
    }

    private void checkParamNegotiateRepayQueryReq(NegotiateRepayQueryRecordReq negotiateRepayQueryReq ) {
        try {
            Checker.checkAndThrowException(StringUtils.isAllBlank(negotiateRepayQueryReq.getBizSerial(), negotiateRepayQueryReq.getUid(), negotiateRepayQueryReq.getOrderNo()), "uid、bizSerial、orderId必传其中一个");
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), e.getMessage());
        }
    }

    /**
     * 检查内部经办信息
     * @param internalHandleId
     */
    private void checkInternalHandleId(String internalHandleId) {
        try {
            Checker.checkAndThrowException(StringUtils.isBlank(innerssoVoFeignClientProxy.getUserDepartment(internalHandleId).getOrgId()), "错误的内部经办id");
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), "错误的内部经办id");
        }
    }

    /**
     * 检验该订单是否能进行协商还款
     * 1. 资方是小贷
     * 2. 担保方是中禾信，且对资结清
     * @param loanInfoNewItemFeignV2
     */
    public void validBankGua(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        //资方是否是小贷
        String bank = loanInfoNewItemFeignV2.getBank();
        String assetId = loanInfoNewItemFeignV2.getAssetId();
        if (BankEnum.FOCUS_LOAN.name().equals(bank))
            return;
        // 担保方是中禾信，且对资结清
         if(checkGuarantee(bank, assetId, GuaranteeCompanyInfo)) {
             // 判断是否对资结清
            if (checkBankRepayOff(loanInfoNewItemFeignV2.getBillNo(), bank, assetId))
                return;
         }
        Checker.throwClientException(loanInfoNewItemFeignV2.getBillNo() + NegotiateRepaymentResultEnum.BANK_GUARANTEE_ERROR.getMsg());

    }

    /**
     * 检查担保方
     * @param bank
     * @param assetId
     * @param guaranteeCompany
     * @return
     */
    public boolean checkGuarantee(String bank, String assetId, String guaranteeCompany) {
        boolean result = false;
        FundConfigBasicConfig fundConfigBasicConfig = fundWorkshopConfigClient.getBasicConfig(bank, assetId);
        PartnerBasicConfigModule partnerBasicConfigModule = fundConfigBasicConfig.getPartnerBasicConfigModule();
        if (Boolean.TRUE.equals(partnerBasicConfigModule.getGuarantee())) {
            if (CollectionUtils.isEmpty(partnerBasicConfigModule.getGuaranteeModelList()))
                return result;
            List<String> guaranteeModelList = partnerBasicConfigModule.getGuaranteeModelList();
            if (guaranteeModelList.contains(FundGuaranteeModelEnum.INDEPENDENT.name())) {
                if (StringUtils.isNotBlank(partnerBasicConfigModule.getGuaranteeCompany()) && partnerBasicConfigModule.getGuaranteeCompany().contains(guaranteeCompany))
                    return true;
            }
        }
        return result;
    }

    /**
     * 判断是否对资结清
     */
    public Boolean checkBankRepayOff(String orderNo, String bank, String assetId) {
        boolean result = false;
        BankStageOrderBo stageOrder = recreateIntegrationService.getStageOrder(orderNo, bank, assetId);
        if (Objects.nonNull(stageOrder) && StringUtils.isNotBlank(stageOrder.getBankStatus())) {
            if (StageOrderStatusEnum.PAY_OFF.name().equals(stageOrder.getBankStatus()))
                return true;
        }
        return result;
    }

    /**
     * 检验该订单是否能进行协商还款
     * 阻断账单制订单、结清、还款中、待出让、诉讼中、出让、协商还款锁单中
     *
     * @param loanInfoNewItemFeignV2
     */
    public void validOrder(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        try {
            Checker.checkAndThrowException(StringUtils.equals(StageOrderStatus.PAY_OFF.name(), OrderStatusConverter.loanCore2LoanOrderStatusV2(loanInfoNewItemFeignV2)), "订单已结清，不支持协商还款");
            Checker.checkAndThrowException(StringUtils.equals(StageOrderStatus.THIRD_PAYING.name(), OrderStatusConverter.loanCore2LoanOrderStatusV2(loanInfoNewItemFeignV2)), "订单放款中，不支持协商还款");
            Checker.checkAndThrowException(Constants.PRODUCT_GROUP_CD.equals(loanInfoNewItemFeignV2.getProductGroupCd()), "账单制不支持协商还款");
            if (StringUtils.isNotBlank(loanInfoNewItemFeignV2.getHandleTagType())) {
                Checker.checkAndThrowException(
                        StringUtils.equals(loanInfoNewItemFeignV2.getHandleTagType(), TagTypeEnum.SOLD.name()), "当前订单处置标不正确");
            }
            if (StringUtils.isNotBlank(loanInfoNewItemFeignV2.getProcessTagType())) {
                Checker.checkAndThrowException(
                        StringUtils.equals(loanInfoNewItemFeignV2.getProcessTagType(), TagTypeEnum.PRE_SOLD.name()) ||
                        StringUtils.equals(loanInfoNewItemFeignV2.getProcessTagType(), TagTypeEnum.LITIGATION.name()), "当前订单过程标不正确");
            }
            Checker.checkAndThrowException(checkOrderNegotiating(loanInfoNewItemFeignV2), "当前订单在协商还款锁单中");
            // 调账中不允许发起
            // 检查分期和订单是否在调账中
            Checker.checkAndThrowException(accountAdjustTransLogRepository.selectAccountAdjustTransLogByStatus(loanInfoNewItemFeignV2.getBillNo(), WorkOrderLockEnum.DOING.getBizName()) > 0, "当前订单正在调账中");
            // 线下预约还款中（只要生成了预约单）就不让发起
            validateOfflineReserveRepay(loanInfoNewItemFeignV2);
            // 放款冲销中不允许发起
            List<RemittanceOrderStatusEnum> remittanceOrderStatusEnums = Arrays.asList(RemittanceOrderStatusEnum.INIT, RemittanceOrderStatusEnum.SUCCESS, RemittanceOrderStatusEnum.PART_SUCCESS);
            Checker.checkAndThrowException(CollectionUtils.isNotEmpty(remittanceOrderInfoRepository.selectRecordByOrderAndStatus(loanInfoNewItemFeignV2.getBillNo(),remittanceOrderStatusEnums)), "当前订单正在放款冲销中");

        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.VALIDATE_ERROR.getCode(), e.getMessage());
        }
    }


    /**
     * 线下预约还款中（只要生成了预约单）就不让发起
     * @param loanInfoNewItemFeignV2
     */
    public void validateOfflineReserveRepay(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        OfflineReserveRepayPageQueryReq repayPageQueryReq = new OfflineReserveRepayPageQueryReq();
        repayPageQueryReq.setPageSize(Integer.MAX_VALUE);
        repayPageQueryReq.setUid(loanInfoNewItemFeignV2.getUid());
        repayPageQueryReq.setBillNo(loanInfoNewItemFeignV2.getBillNo());
        // 查询loancore预约信息
        OfflineReserveRepayPageQueryResp repayPageQueryResp = offlineReserveRepayClientProxy.reserveRepayPageQuery(repayPageQueryReq);
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> reserveRepayDetails = repayPageQueryResp.getDetails();
        List<String> statusList = Lists.newArrayList();
        statusList.add(ReserveStatus.INIT.name());
        statusList.add(ReserveStatus.SYNC.name());
        statusList.add(ReserveStatus.MATCH.name());
        if (CollectionUtils.isNotEmpty(reserveRepayDetails)) {
            boolean anyMatch = reserveRepayDetails.stream().map(reserveRepayDetail -> reserveRepayDetail.getOfflineRepayReserveInfoItem().getReserveStatus()).anyMatch(statusList::contains);
            Checker.checkAndThrowException(anyMatch, "线下预约还款中");
        }
    }

    /**
     * 获取产品的期数列表
     * @param productCd
     * @return
     */
    public List<Integer> getLoanTerms(String productCd) {
        List<PFProductSubItem> pfProductSubItems = recreateIntegrationService.queryProductSubByProductCd(productCd);
        return pfProductSubItems.stream().map(PFProductSubItem::getCycleCnt).sorted().collect(Collectors.toList());
    }

    /**
     * 获取订单最大可调减金额
     * @param negotiateRepaymentTrialReq
     * @return
     */
    public Integer getMaxAdjustAmount(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq) {
        QueryCustomerOrderInfoReq queryCustomerOrderInfoReq = QueryCustomerOrderInfoReq.builder()
                .requestType(RequestTypeEnum.N)
                .adjustDirection(DirectionEnum.DOWN)
                .adjustExceed(AdjustExceedEnum.A)
                .orderType(AjustOrderTypeEnum.ORDER)
                .uid(negotiateRepaymentTrialReq.getUid())
                .orderNo(negotiateRepaymentTrialReq.getOrderNo())
                .adjustType(negotiateRepaymentTrialReq.getAdjustType())
                .handledId(negotiateRepaymentTrialReq.getHandleId())
                .internalHandleId(negotiateRepaymentTrialReq.getInternalHandleId())
                .build();
        try {
            QueryCustomerOrderInfoResp customerOrderInfoResp = customerAccountAdjustService.queryCustomerOrderInfo(queryCustomerOrderInfoReq);
            Integer maxAdjustAmount = customerOrderInfoResp.getOrderInfoList().get(0).getMaxAdjustAmount();
            return (Objects.isNull(maxAdjustAmount) || maxAdjustAmount < 0) ? 0 : maxAdjustAmount;
        } catch (Exception e) {
            return 0;
        }

    }

    /**
     * 获取可协商还款日期
     * @return
     */
    public Date getFirstRepaymentDate() {
        Integer negotiateLimitDay = ObjectUtils.defaultIfNull(getFirstNegotiateDateRange(), 30);
        return DateUtils.addDays(new Date(), negotiateLimitDay);

    }

    /**
     *
     * 账务车间获取’首期还款日与当前日期最大间隔参数‘
     * @return
     */
    public Integer getFirstNegotiateDateRange() {
        try {
            CommonRuleElementObject commonRuleElementObject = accountBillWorkShopService.queryCommonRule();
            return commonRuleElementObject.getFirstNegotiateDateRange();
        } catch (Exception e) {
            log.warn("账务车间获取’首期还款日与当前日期最大间隔参数‘异常", e);
            return null;
        }

    }

    /**
     * 检查订单是否在协商还款中
     * @param orderNo
     * @return
     */
    public boolean checkOrderNegotiating(String orderNo) {
        if (StringUtils.isNotBlank(orderNo)) {
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = billClientProxy.findByUidBill(null, orderNo, RangeType.L);
            if (Objects.nonNull(loanInfoNewItemFeignV2) && StringUtils.isNotBlank(loanInfoNewItemFeignV2.getNegotiateStatus())) {
                NegotiateStatus negotiateStatus = NegotiateStatus.valueOf(loanInfoNewItemFeignV2.getNegotiateStatus());
                return NegotiateStatus.negotiateNotTerminalStatus().contains(negotiateStatus);
            }
        }
        return false;
    }

    /**
     * 检查订单是否在协商还款中
     * @param loanInfoNewItemFeignV2
     * @return
     */
    public boolean checkOrderNegotiating(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        if (StringUtils.isNotBlank(loanInfoNewItemFeignV2.getNegotiateStatus())) {
            NegotiateStatus negotiateStatus = NegotiateStatus.valueOf(loanInfoNewItemFeignV2.getNegotiateStatus());
            return NegotiateStatus.negotiateNotTerminalStatus().contains(negotiateStatus);
        }
        return false;
    }

    /**
     * 检查订单是否在协商还款中
     * @param loanInfoNewItemFeign
     * @return
     */
    public boolean checkOrderNegotiating(LoanInfoNewItemFeign loanInfoNewItemFeign) {
        if (StringUtils.isNotBlank(loanInfoNewItemFeign.getNegotiateStatus())) {
            NegotiateStatus negotiateStatus = NegotiateStatus.valueOf(loanInfoNewItemFeign.getNegotiateStatus());
            return NegotiateStatus.negotiateNotTerminalStatus().contains(negotiateStatus);
        }
        return false;
    }

    /**
     * 协商还款取消
     * @param bizSerial
     * @return
     */
    public boolean negotiateCancel(String bizSerial) {
        try {
            if (loancoreNegotiateCancel(bizSerial)) {
                // 修改状态
                negotiateRepayRepository.updateStatusByBizSerial(bizSerial, NegotiateFlowStatusEnum.APPLIED, NegotiateFlowStatusEnum.CANCEL, "协商还款解锁");
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }




}
