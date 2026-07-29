package cn.caijiajia.accountingoperation.service.manualdeduct.enjoy;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.common.constants.AmtTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.BizFlowKeyEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyQueryReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoyTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionSubmitResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryAllResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyQueryResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyTrailResp;
import cn.caijiajia.accountingoperation.constant.BusinessTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BatchDeductSubmitRespCodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OverDueStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.BizflowGrayService;
import cn.caijiajia.accountingoperation.service.CardCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;

/**
 * @description: 还享花-人工扣款server
 * @author: xiajiyun
 * @createDate: 2021-12-06 5:47 下午
 */
@Service
@Slf4j
public class EnjoyService {

    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private EnjoyCommonService enjoyCommonService;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private CardCommonService cardCommonService;
    @Autowired
    private BizflowGrayService bizflowGrayService;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    /**
     * 根据客户号查询账单信息
     *
     * @param uid uid
     * @param deductTagEnum 扣款类型
     * @return 账单信息
     */
    public EnjoyQueryAllResp enjoyQueryBillInfo(String uid, DeductTagEnum deductTagEnum) {
        try {
            EnjoyQueryReq enjoyQueryReq = new EnjoyQueryReq();
            enjoyQueryReq.setUid(uid);
            EnjoyQueryAllResp enjoyQueryAllResp = enjoyQuery(enjoyQueryReq);

            if (CollectionUtils.isNotEmpty(enjoyQueryAllResp.getList()) && DeductTagEnum.O == deductTagEnum){
                List<EnjoyQueryResp> overDueList = enjoyQueryAllResp.getList().stream().filter(it -> OverDueStatusEnum.O.name().equals(it.getIsOverDue())).collect(Collectors.toList());
                enjoyQueryAllResp.setList(overDueList);
            }
            return enjoyQueryAllResp;
        }catch (CjjClientException ex){
            log.warn("manualDeductAresTrail enjoyQueryAllResp", ex);
        }
        return null;
    }

    /**
     * 还享花人工扣款-查询
     *
     * @param enjoyQueryReq
     * @return
     */
    public EnjoyQueryAllResp enjoyQuery(EnjoyQueryReq enjoyQueryReq) {
        // 获取查询类型
        TradeTypeEnum tradeType = StringUtils.isBlank(enjoyQueryReq.getTradeType()) ? TradeTypeEnum.STMT : TradeTypeEnum.valueOf(enjoyQueryReq.getTradeType());
        // 入参校验
        checkEnjoyQueryParam(enjoyQueryReq, tradeType);
        // 获取用户uid
        String uid = getAndCheckUid(enjoyQueryReq, tradeType);
        enjoyQueryReq.setUid(uid);
        // 根据查询类型获取查询明细
        List<EnjoyQueryResp> enjoyQueryRespList = getEnjoyQueryRespList(enjoyQueryReq, tradeType);
        // 根据还款日排序
        enjoyQueryRespList.sort(Comparator.comparing(EnjoyQueryResp::getPmtDueDate));
        EnjoyQueryAllResp enjoyQueryAllResp = new EnjoyQueryAllResp();
        enjoyQueryAllResp.setUid(uid);
        enjoyQueryAllResp.setList(enjoyQueryRespList);
        return enjoyQueryAllResp;
    }

    /**
     * 根据查询类型获取查询明细
     * @param enjoyQueryReq
     * @param tradeType
     * @return
     */
    private List<EnjoyQueryResp> getEnjoyQueryRespList(EnjoyQueryReq enjoyQueryReq, TradeTypeEnum tradeType) {
        if (TradeTypeEnum.STMT.equals(tradeType)) {
            // 获取账期信息
            TNTStmtQueryRespFeign tntStmtQueryRespFeign = enjoyCommonService.getTntStmtQueryGroup(enjoyQueryReq.getUid(), null);
            return convertToStmtEnjoyQueryResp(tntStmtQueryRespFeign);
        }else if (TradeTypeEnum.ORDER.equals(tradeType)) {
             return convertToOrderEnjoyQueryResp(enjoyQueryReq);
        }
        return Lists.newArrayList();
    }

    /**
     * 组装返回订单信息
     * @param enjoyQueryReq
     * @return
     */
    private List<EnjoyQueryResp> convertToOrderEnjoyQueryResp(EnjoyQueryReq enjoyQueryReq) {
        // 获取账期信息
        TNTStmtQueryRespFeign tntStmtQueryRespFeign = enjoyCommonService.getTntStmtQueryGroup(enjoyQueryReq.getUid(), null);
        // 根据账期信息获取订单信息
        List<LoanInfoNewItemFeign> stmtInfoTnqBill = enjoyCommonService.getStmtInfoTnqBill(tntStmtQueryRespFeign);
        if (StringUtils.isNotBlank(enjoyQueryReq.getOrderNo())) {
            stmtInfoTnqBill.removeIf(e -> !enjoyQueryReq.getOrderNo().equals(e.getBillNo()));
        }
        log.info("stmtInfoTnqBill:{}", JSON.toJSONString(stmtInfoTnqBill));
        Checker.checkAndThrowException(CollectionUtils.isEmpty(stmtInfoTnqBill), "未找到待还的订单分期");
        // 将订单信息转换为查询返回信息
        return stmtInfoTnqBill.stream().map(this::convertToEnjoyQueryRespByOrder).collect(Collectors.toList());

    }

    /**
     * 根据订单信息组装查询返回信息
     * @param loanInfoNewItemFeign
     * @return
     */
    private EnjoyQueryResp convertToEnjoyQueryRespByOrder(LoanInfoNewItemFeign loanInfoNewItemFeign) {
        // 获取订单未还金额
        Map<BnpTypeEnum, Integer> amtBnpTypeEnumIntegerMapByOrder = tnqBillClientProxy.getAmtBnpTypeEnumIntegerMapByOrder(loanInfoNewItemFeign, AmtTypeEnum.UNPAID_AMT);
        // 订单的最近到期日期
        LoanTermNewItemFeign minimumLoanTermByPmtDueDate = loanInfoNewItemFeign.getTermList().stream().min(comparing(LoanTermNewItemFeign::getPmtDueDate)).orElse(null);
        EnjoyQueryResp enjoyQueryResp = new EnjoyQueryResp();
        enjoyQueryResp.setOrderNo(loanInfoNewItemFeign.getBillNo());
        // 成分
        enjoyQueryResp.setOrderLeftPrin(AccountingOperationUtil.getComponentAmount(amtBnpTypeEnumIntegerMapByOrder, BnpTypeEnum.PRINCIPAL));
        enjoyQueryResp.setOrderLeftInt(AccountingOperationUtil.getComponentAmount(amtBnpTypeEnumIntegerMapByOrder, BnpTypeEnum.INTEREST));
        enjoyQueryResp.setOrderLeftGuaranteeFee(AccountingOperationUtil.getComponentAmount(amtBnpTypeEnumIntegerMapByOrder, BnpTypeEnum.GUARANTEE_FEE));
        enjoyQueryResp.setOrderLeftPreFee(AccountingOperationUtil.getComponentAmount(amtBnpTypeEnumIntegerMapByOrder, BnpTypeEnum.ADV_SETTLE_FEE));
        enjoyQueryResp.setOrderLeftLateFee(AccountingOperationUtil.getComponentAmount(amtBnpTypeEnumIntegerMapByOrder, BnpTypeEnum.LATE_FEE));
        enjoyQueryResp.setOrderLeftPen(AccountingOperationUtil.getComponentAmount(amtBnpTypeEnumIntegerMapByOrder, BnpTypeEnum.PENALTY));
        enjoyQueryResp.setOrderLeftComp(AccountingOperationUtil.getComponentAmount(amtBnpTypeEnumIntegerMapByOrder, BnpTypeEnum.COMPOUND));
        int totalLeftAmount = enjoyQueryResp.getOrderLeftPrin() + enjoyQueryResp.getOrderLeftInt() + enjoyQueryResp.getOrderLeftGuaranteeFee() + enjoyQueryResp.getOrderLeftPreFee() + enjoyQueryResp.getOrderLeftLateFee() + enjoyQueryResp.getOrderLeftPen() + enjoyQueryResp.getOrderLeftComp();
        enjoyQueryResp.setLeftAmount(totalLeftAmount);
        enjoyQueryResp.setPmtDueDate(minimumLoanTermByPmtDueDate.getPmtDueDate());
        enjoyQueryResp.setOverdueDays(DateUtil.differenceDay(minimumLoanTermByPmtDueDate.getPmtDueDate().getTime()));
        enjoyQueryResp.setIsOverDue(ManualDeductCommonService.conversionIsOverDue(minimumLoanTermByPmtDueDate.getPmtDueDate()));
        return enjoyQueryResp;
    }

    /**
     * 检查用户信息
     *
     * @param enjoyQueryReq
     * @param tradeType
     * @return
     */
    private String getAndCheckUid(EnjoyQueryReq enjoyQueryReq, TradeTypeEnum tradeType) {
        String uid = enjoyQueryReq.getUid();
        String customerNo = enjoyQueryReq.getCustomerNo();
        String mobileNo = enjoyQueryReq.getMobileNo();
        if (TradeTypeEnum.ORDER.equals(tradeType) && StringUtils.isNotBlank(enjoyQueryReq.getOrderNo())) {
            // 1.检验uid和订单号匹配 2. 获取订单号对应的uid
            uid = tnqBillClientProxy.findByUidBill(uid, enjoyQueryReq.getOrderNo(), RangeType.L).getUid();
        }
        // 获取客户信息
        CustomerInfoRes customerResp = enjoyCommonService.getCustomerInfo(uid, customerNo, mobileNo);
        // 检查客户信息
        checkEnjoyCustomerInfo(enjoyQueryReq, customerResp);
        // 返回uid
        return customerResp.getUid();
    }

    /**
     * 还享花试算
     * @param uid
     * @param stmtNos
     * @return
     */
    public EnjoyTrailReq buildEnjoyTrailReq(String uid, List<String> stmtNos){
        EnjoyTrailReq req = new EnjoyTrailReq();
        req.setUid(uid);
        req.setStmtNo(stmtNos);
        return req;
    }

    /**
     * 还享花-试算
     *
     * @param enjoyTrailReq
     * @return
     */
    public EnjoyTrailResp enjoyTrail(EnjoyTrailReq enjoyTrailReq) {
        // 获取查询类型
        TradeTypeEnum tradeType = StringUtils.isBlank(enjoyTrailReq.getTradeType()) ? TradeTypeEnum.STMT : TradeTypeEnum.valueOf(enjoyTrailReq.getTradeType());
        // 入参校验
        checkEnjoyTrailParam(enjoyTrailReq, tradeType);
        String uid = enjoyTrailReq.getUid();
        String bizSerial = UUID.randomUUID().toString();
        log.info("还享花-试算 enjoyTrail() bizSerial = {}, enjoyTrailReq = {}", bizSerial, JSON.toJSONString(enjoyTrailReq));
        List<String> stmtNoList = null;
        List<String> orderNoList = null;
        if (TradeTypeEnum.STMT.equals(tradeType)) {
            // 格式处理
            stmtNoList = enjoyTrailReq.getStmtNo().stream().map(s -> s.replace("-", "")).collect(Collectors.toList());
            // 获取订单列表
            orderNoList = enjoyCommonService.getOrderNoList(uid, stmtNoList);

        }else if (TradeTypeEnum.ORDER.equals(tradeType)) {
            orderNoList = enjoyTrailReq.getOrderInfoList().stream().map(EnjoyTrailReq.OrderInfo::getOrderNo).collect(Collectors.toList());
            stmtNoList = enjoyCommonService.getStmtNoListFromOrderNo(orderNoList);
        }


        EnjoyManualDeductContext enjoyManualDeductContext = EnjoyManualDeductContext.builder()
                .trailReq(enjoyTrailReq)
                .stmtNoList(stmtNoList)
                .orderNoList(orderNoList)
                .uid(uid)
                .tradeType(tradeType)
                .deductTag(enjoyTrailReq.getDeductTag())
                .operator(enjoyTrailReq.getOperator())
                .build();

        //执行bizflow
        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.ENJOY_MANUAL_DEDUCTION_TRAIL;
        BizflowResp bizflowResp;
        if(bizflowGrayService.isGrayUid(uid, bizFlowKeyEnum)) {
            bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, ()->enjoyManualDeductContext);
        } else {
            BizFlowReq<EnjoyManualDeductContext> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bizFlowKeyEnum.getV14());
            executeReq.setBizSerial(bizSerial);
            executeReq.setRequestParam(enjoyManualDeductContext);
            bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);
        }

        //提交还款申请提交状态进行进一步处理
        if (BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
            return enjoyManualDeductContext.getTrailResp();
        } else {
            log.warn("还享花-人工扣款试算错误信息 = {}", bizflowResp.getMessage());
            // 优化抛出异常描述
            String errorInfo = ManualDeductCommonService.standardErrorMsg(bizflowResp.getMessage());
            throw new CjjClientException(9999, errorInfo);
        }
    }


    /**
     * 还享花-扣款提交
     *
     * @param enjoySubmitReq
     */
    public ManualDeductionSubmitResp enjoySubmit(EnjoySubmitReq enjoySubmitReq) {
        // 获取查询类型
        TradeTypeEnum tradeType = StringUtils.isBlank(enjoySubmitReq.getTradeType()) ? TradeTypeEnum.STMT : TradeTypeEnum.valueOf(enjoySubmitReq.getTradeType());
        // 人工扣款时间段校验
        manualDeductCommonService.checkManualDeductTime(null);
        //前置校验
        checkEnjoySubmit(enjoySubmitReq, tradeType);
        String uid = enjoySubmitReq.getUid();
        String bizSerial =  UUID.randomUUID().toString();
        String deductNo = StringUtils.isNotBlank(enjoySubmitReq.getDeductNo()) ? enjoySubmitReq.getDeductNo() : bizSerial;
        log.info("还享花-扣款提交 enjoySubmit() bizSerial = {}", bizSerial);
        List<String> stmtNoList = null;
        List<String> orderNoList = null;
        if (TradeTypeEnum.STMT.equals(tradeType)) {
            // 格式处理
            stmtNoList = enjoySubmitReq.getStmtNoList().stream().map(s -> s.replace("-", "")).collect(Collectors.toList());
            // 获取订单列表
            orderNoList = enjoyCommonService.getOrderNoList(uid, stmtNoList);

        }else if (TradeTypeEnum.ORDER.equals(tradeType)) {
            orderNoList = enjoySubmitReq.getOrderInfoList().stream().map(EnjoySubmitReq.OrderInfo::getOrderNo).collect(Collectors.toList());
            stmtNoList = enjoyCommonService.getStmtNoListFromOrderNo(orderNoList);
        }
        String operator = StringUtils.isNotBlank(enjoySubmitReq.getOperator()) ? enjoySubmitReq.getOperator() : innerssoVoFeignClientProxy.showUser(ParameterThreadLocal.getUid()).getUsername();
        log.info("enjoySubmit operator:{}", operator);
        // 前置赋值
        EnjoyManualDeductContext enjoyManualDeductContext = EnjoyManualDeductContext.builder()
                .submitReq(enjoySubmitReq)
                .orderNoList(orderNoList)
                .stmtNoList(stmtNoList)
                .uid(uid)
                .deductNo(deductNo)
                .bizserial(enjoySubmitReq.getBizserial())
                .operator(operator)
                .sceneCode(ManualDeductCommonService.convertSceneCode(enjoySubmitReq.getIsRequired()))
                .partRepay(false)
                .tradeType(tradeType)
                .deductTag(enjoySubmitReq.getDeductTag())
                .build();

        if (StringUtils.isNotBlank(enjoySubmitReq.getEntrance())){
            enjoyManualDeductContext.setEntrance(enjoySubmitReq.getEntrance());
        }

        //执行bizflow
        BizflowResp bizflowResp;
        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.ENJOY_MANUAL_DEDUCT_SUBMIT;
        if(bizflowGrayService.isGrayUid(uid, bizFlowKeyEnum)) {
            bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, ()->enjoyManualDeductContext);
        } else {
            BizFlowReq<EnjoyManualDeductContext> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bizFlowKeyEnum.getV14());
            executeReq.setBizSerial(bizSerial);
            executeReq.setRequestParam(enjoyManualDeductContext);
            bizflowResp = bizFlowClient.runBizFlow(executeReq);
        }

        if (BizFlowStatus.SUCCESS.equals(bizflowResp.getResult()) || BizFlowStatus.PAUSED.equals(bizflowResp.getResult())) {
            return ManualDeductionSubmitResp.builder().code(BatchDeductSubmitRespCodeEnum.S.getCode()).msg(BatchDeductSubmitRespCodeEnum.S.getDesc()).success(true).deductNo(bizSerial).build();
        } else {
            log.warn("还享花-人工扣款，提交 = {}", bizflowResp.getMessage());
            // 优化抛出异常描述
            String errorInfo = ManualDeductCommonService.standardErrorMsg(bizflowResp.getMessage());
            String shortMessage = manualDeductCommonService.getShortMessage(errorInfo);
            // 落记录
            manualDeductCommonService.saveFailManualDeductDataRecord(enjoyManualDeductContext, shortMessage);
            throw new CjjClientException(9999, errorInfo);
        }
    }

    private void checkEnjoySubmit(EnjoySubmitReq submitReq, TradeTypeEnum tradeType){
        Checker.checkAndThrowException(Objects.isNull(tradeType), "交易类型错误");
        if (TradeTypeEnum.ORDER.equals(tradeType)) {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(submitReq.getOrderInfoList()), "订单号不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(submitReq.getDeductTag()), "查询标签不能为空");
            DeductTagEnum deductTagEnum = EnumUtils.getEnum(DeductTagEnum.class, submitReq.getDeductTag());
            Checker.checkAndThrowException(Objects.isNull(deductTagEnum), "查询标签类型错误");
        } else if (TradeTypeEnum.STMT.equals(tradeType)) {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(submitReq.getStmtNoList()), "账单号不能为空");
        }
        List<CardBriefsResp.CardBrief> cardBriefList = cardCommonService.getUserCardByUid(submitReq.getUid());
        Checker.checkArgument(CollectionUtils.isNotEmpty(cardBriefList), "未查询到用户卡");
        Optional<CardBriefsResp.CardBrief> optional = cardBriefList.stream().filter(it -> submitReq.getDeductCardId().equals(it.getCardId())).findFirst();
        Checker.checkArgument(optional.isPresent(), "未匹配到用户卡");

    }

    /**
     * 参数校验
     *
     * @param enjoyQueryReq
     * @param tradeType
     */
    private void checkEnjoyQueryParam(EnjoyQueryReq enjoyQueryReq, TradeTypeEnum tradeType) {
        Checker.checkAndThrowException(Objects.isNull(tradeType), "交易类型错误");
        if (TradeTypeEnum.ORDER.equals(tradeType)) {
            if (!ObjectUtils.anyNotNull(enjoyQueryReq.getCustomerNo(), enjoyQueryReq.getUid(), enjoyQueryReq.getOrderNo())) {
                throw new CjjClientException(9999, "客户号、UID、订单号必须选填一项");
            }
            if (StringUtils.isNotBlank(enjoyQueryReq.getOrderNo())) {
                enjoyCommonService.checkBusinessType(BusinessTypeEnum.ENJOY_PAY, enjoyQueryReq.getOrderNo(), "当前页面仅支持还享花订单查询");
            }
        } else if (TradeTypeEnum.STMT.equals(tradeType)) {
            // 客户号、UID必须选填一项
            if (!ObjectUtils.anyNotNull(enjoyQueryReq.getCustomerNo(), enjoyQueryReq.getUid())) {
                throw new CjjClientException(9999, "客户号、UID必须选填一项");
            }
        }
    }

    /**
     * 参数校验
     * @param enjoyTrailReq
     * @param tradeType
     */
    private void checkEnjoyTrailParam(EnjoyTrailReq enjoyTrailReq, TradeTypeEnum tradeType) {
        Checker.checkAndThrowException(Objects.isNull(tradeType), "交易类型错误");
        if (TradeTypeEnum.ORDER.equals(tradeType)) {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(enjoyTrailReq.getOrderInfoList()), "订单号不能为空");
            Checker.checkAndThrowException(StringUtils.isBlank(enjoyTrailReq.getDeductTag()), "查询标签不能为空");
            DeductTagEnum deductTagEnum = EnumUtils.getEnum(DeductTagEnum.class, enjoyTrailReq.getDeductTag());
            Checker.checkAndThrowException(Objects.isNull(deductTagEnum), "查询标签类型错误");
        } else if (TradeTypeEnum.STMT.equals(tradeType)) {
            Checker.checkAndThrowException(CollectionUtils.isEmpty(enjoyTrailReq.getStmtNo()), "账单号不能为空");
        }
    }





        /**
         * 检查客户信息
         *
         * @param enjoyQueryReq
         * @param customerResp
         */
    private void checkEnjoyCustomerInfo(EnjoyQueryReq enjoyQueryReq, CustomerInfoRes customerResp) {
        String userName = enjoyQueryReq.getUserName();
        String name = customerResp.getName();
        if (StringUtils.isNotBlank(userName)) {
            Checker.checkAndThrowException(!userName.equals(name), String.format("未找到姓名【%s】的用户", userName));
        }
    }


    /**
     * 组装账单信息返回结果
     *
     * @param tntStmtQueryRespFeign 账单信息
     * @return enjoyQueryRespList
     */
    public List<EnjoyQueryResp> convertToStmtEnjoyQueryResp(TNTStmtQueryRespFeign tntStmtQueryRespFeign) {
        List<EnjoyQueryResp> resultList = new ArrayList<>();
        List<StmtListFeign> stmtList = tntStmtQueryRespFeign.getStmtList();
        for (StmtListFeign stmtListFeign : stmtList) {
            EnjoyQueryResp enjoyQueryResp = new EnjoyQueryResp();
            enjoyQueryResp.setStmtNo(EnjoyCommonService.convertStmtNo(stmtListFeign.getStmtNo()));
            enjoyQueryResp.setPmtDueDate(stmtListFeign.getPmtDueDate());
            enjoyQueryResp.setLeftAmount(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftAmt()));
            enjoyQueryResp.setOverdueDays(DateUtil.differenceDay(stmtListFeign.getPmtDueDate().getTime()));
            enjoyQueryResp.setIsOverDue(ManualDeductCommonService.conversionIsOverDue(stmtListFeign.getPmtDueDate()));
            // 成分
            enjoyQueryResp.setStmtLeftPrin(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftPrin()));
            enjoyQueryResp.setStmtLeftInt(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftInt()));
            enjoyQueryResp.setStmtLeftGuaranteeFee(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftGuaranteeFee()));
            enjoyQueryResp.setStmtLeftPreFee(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftPreFee()));
            enjoyQueryResp.setStmtLeftLateFee(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftLateFee()));
            enjoyQueryResp.setStmtLeftPen(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftPen()));
            enjoyQueryResp.setStmtLeftComp(IntegerUtil.nullToZeroInt(stmtListFeign.getStmtLeftComp()));

            resultList.add(enjoyQueryResp);
        }
        return resultList;
    }



}
