package cn.caijiajia.accountingoperation.service.manualdeduct.suning;

import cn.caijiajia.accountingoperation.bo.trail.TrailCommonResp;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning.*;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.PaymentTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BatchDeductSubmitRespCodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.suning.RepayResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.suning.SettleTypeEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.accountingoperation.mapper.ManualDeductDataRecordMapper;
import cn.caijiajia.accountingoperation.mapper.ManualDeductionFlowMapper;
import cn.caijiajia.accountingoperation.service.NewTrialService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.loan.feignclient.constant.LoanStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.FundOfflinePayParams;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.standingbook.common.req.assetlabel.QueryAssetLabelListReq;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.caijiajia.standingbook.feignclient.AssetLabelFeignClient;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 苏宁线下还款
 * </pre>
 * Created by maxinyu on 2022-03-25.
 */
@Service
public class SuningService {

    @Autowired
    private EnjoyCommonService enjoyCommonService;

    @Autowired
    private ManualDeductDataRecordMapper manualDeductDataRecordMapper;

    @Autowired
    private ManualDeductionFlowMapper manualDeductionFlowMapper;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    @Autowired
    private AssetLabelFeignClient assetLabelFeignClient;

    @Autowired
    private NewTrialService newTrialService;

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;

    /** 非结清订单状态 */
    private static final List<String> LOAN_STATUS = Lists.newArrayList(LoanStatusEnum.N.name(),LoanStatusEnum.O.name(),LoanStatusEnum.T.name());
    /** 苏宁银行bank */
    private static final String SUNING_BANK = "SNBANK";
    /** 分期已结清状态 */
    private static final List<String> TERM_PAID_STATUS = Lists.newArrayList(TermStatus.S.name(), TermStatus.A.name());
    /** 分期未结清状态 */
    private static final List<TermStatus> TERM_UNPAID_STATUS = Lists.newArrayList(TermStatus.C, TermStatus.U, TermStatus.O, TermStatus.X);
    /** 场景码*/
    private static final String SENCE_CODE = Constants.OFF_AUT_REP;
    private static final String DATE_FORMAT_WITH_HYPHEN = "yyyy-MM-dd";

    /**
     * 苏宁银行线下还款订单查询
     * @param suningQueryAllReq
     */
    public SuningQueryAllResp suningQuery(SuningQueryAllReq suningQueryAllReq) {
        SuningQueryAllResp resp = new SuningQueryAllResp();
        List<SuningQueryResp> suningQueryResps = new ArrayList<>();
        String uid = suningQueryAllReq.getUid();
        String orderNo = suningQueryAllReq.getOrderNo();
        String status = suningQueryAllReq.getRepayResult();
        String customerNo = suningQueryAllReq.getCustomerNo();

        // 获取客户信息
        CustomerInfoRes customerResp = new CustomerInfoRes();
        if(!StringUtils.isAllBlank(uid, customerNo)) {
            customerResp = enjoyCommonService.getCustomerInfo(uid, customerNo);
        }
        String custUid = customerResp.getUid();
        String custName = customerResp.getName();

        //获取主表数据
        List<ManualDeductDataRecord> dataRecords = this.queryManualDeductDataRecord(suningQueryAllReq, custUid);
        if(CollectionUtils.isNotEmpty(dataRecords)) {
            //获取从表数据
            List<String> deductNos = dataRecords.stream().map(ManualDeductDataRecord::getDeductNo).distinct().collect(Collectors.toList());
            ManualDeductionFlowExample example = new ManualDeductionFlowExample();
            example.createCriteria().andDeductNoIn(deductNos);
            List<ManualDeductionFlow> deductionFlows = manualDeductionFlowMapper.selectByExample(example);

            //根据订单号和处理状态筛选数据
            Map<String, List<ManualDeductionFlow>> flowByDeductNos = deductionFlows.stream()
                    .filter(f->filterOrderNo(f.getOrderNo(), orderNo) && filterStatus(f.getStatus(), status))
                    .collect(Collectors.groupingBy(ManualDeductionFlow::getDeductNo));

            Map<String, String> uidMapCustName = new HashMap<>();
            uidMapCustName.put(custUid, custName);
            deductionFlows.stream().filter(f->filterOrderNo(f.getOrderNo(), orderNo) && filterStatus(f.getStatus(), status))
                    .map(ManualDeductionFlow::getUid).distinct().forEach(p->{
                        if(StringUtils.isAllBlank(uid, customerNo)) {
                            CustomerInfoRes temp = enjoyCommonService.getCustomerInfo(p, null);
                            uidMapCustName.put(p, temp.getName());
                        }
                    });

            //主从表数据组装
            Map<String, ManualDeductDataRecord> recordDeductNos = dataRecords.stream().collect(Collectors.toMap(ManualDeductDataRecord::getDeductNo, Function.identity()));
            for(Map.Entry<String, List<ManualDeductionFlow>> entry : flowByDeductNos.entrySet()) {
                entry.getValue().forEach(order->{
                    SuningQueryResp suningQuery = new SuningQueryResp();
                    suningQuery.setUid(order.getUid());
                    suningQuery.setCustName(uidMapCustName.get(order.getUid()));
                    suningQuery.setOrderNo(order.getOrderNo());
                    suningQuery.setRepayResult(this.convertStatus(order.getStatus()));
                    suningQuery.setResultDesc(order.getStatusDesc());
                    ManualDeductDataRecord dataRecord = recordDeductNos.get(entry.getKey());
                    suningQuery.setTransferName(dataRecord.getTransferName());
                    suningQuery.setTransferCardNo(dataRecord.getTransferCardNo());
                    suningQuery.setTransferAmount(BigDecimal.valueOf(dataRecord.getDeductAmount()).divide(new BigDecimal(100)).doubleValue());
                    suningQuery.setSubmitDate(dataRecord.getCreatedAt());
                    suningQuery.setIncomeDate(dataRecord.getIncomeDate());
                    suningQuery.setOperator(dataRecord.getCreatedBy());
                    suningQuery.setSettleType(dataRecord.getDeductQueryType());
                    suningQueryResps.add(suningQuery);
                });
            }
        }
        //按照创建时间倒序
        Collections.sort(suningQueryResps, new Comparator<SuningQueryResp>() {
            @Override
            public int compare(SuningQueryResp o1, SuningQueryResp o2) {
                return o2.getSubmitDate().compareTo(o1.getSubmitDate());
            }
        });
        resp.setSuningQueryResps(suningQueryResps);
        return resp;

    }

    /**
     * 根据条件查询主动还款明细
     * @param suningQueryAllReq
     * @param uid
     * @return
     */
    private List<ManualDeductDataRecord> queryManualDeductDataRecord(SuningQueryAllReq suningQueryAllReq, String uid) {
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        ManualDeductDataRecordExample.Criteria criteria = example.createCriteria();
        if(StringUtils.isNotEmpty(uid)) {
            criteria.andUidEqualTo(uid);
        }
        if(StringUtils.isNotEmpty(suningQueryAllReq.getTransferName())) {
            criteria.andTransferNameEqualTo(suningQueryAllReq.getTransferName());
        }
        if(StringUtils.isNotEmpty(suningQueryAllReq.getTransferCardNo())) {
            criteria.andTransferCardNoEqualTo(suningQueryAllReq.getTransferCardNo());
        }
        if(StringUtils.isNotEmpty(suningQueryAllReq.getOperator())) {
            criteria.andCreatedByEqualTo(suningQueryAllReq.getOperator());
        }

        //提交时间如果为空，默认当日
        Date startDate = DateUtil.getStartOfToday();
        Date endDate = DateUtil.addHours(startDate, 24);
        if(StringUtils.isNotEmpty(suningQueryAllReq.getSubmitStartDate())) {
            startDate = DateUtil.convert2Date(suningQueryAllReq.getSubmitStartDate(), DATE_FORMAT_WITH_HYPHEN);
        }
        if(StringUtils.isNotEmpty(suningQueryAllReq.getSubmitEndDate())) {
            endDate = DateUtil.convert2Date(suningQueryAllReq.getSubmitEndDate(), DATE_FORMAT_WITH_HYPHEN);
            endDate = DateUtil.addHours(endDate, 24);
        }
        criteria.andCreatedAtGreaterThanOrEqualTo(startDate);
        criteria.andCreatedAtLessThan(endDate);

        //只筛选苏宁订单
        criteria.andTransferBankEqualTo(SUNING_BANK);
        return manualDeductDataRecordMapper.selectByExample(example);
    }

    /**
     * 根据订单号过滤
     * @param orderNo
     * @param request
     * @return
     */
    private boolean filterOrderNo(String orderNo, String request) {
        if(StringUtils.isNotEmpty(request)) {
            return Objects.equals(orderNo, request);
        }
        return true;
    }

    /**
     * 根据状态筛选
     * @param status
     * @param request
     * @return
     */
    private boolean filterStatus(String status, String request) {
        if(StringUtils.isNotEmpty(request)) {
            if(RepayResultEnum.valueOf(request) == null) {
                throw new CjjClientException(9999, "不支持的处理状态，请核实");
            }
            return RepayResultEnum.valueOf(request).getMapperStatus().contains(status);
        }
        return true;
    }

    private String convertStatus(String status) {
        if(StringUtils.isNotEmpty(status)) {
            if(RepayResultEnum.SUCCESS.getMapperStatus().contains(status)) {
                return RepayResultEnum.SUCCESS.name();
            } else if(RepayResultEnum.PROCESSING.getMapperStatus().contains(status)) {
                return RepayResultEnum.PROCESSING.name();
            } else if(RepayResultEnum.FAIL.getMapperStatus().contains(status)) {
                return RepayResultEnum.FAIL.name();
            }
        }
        return status;
    }

    /**
     * 苏宁银行线下还款订单查询
     * @param suningOrderQueryReq
     */
    public SuningQueryResp suningOrderQuery(SuningOrderQueryReq suningOrderQueryReq) {
        if(StringUtils.isAllEmpty(suningOrderQueryReq.getUid(),suningOrderQueryReq.getCustomerNo(),suningOrderQueryReq.getMobileNo())) {
            throw new CjjClientException(9999, "检索项不能空");
        }
        SuningQueryResp resp = new SuningQueryResp();
        List<String> orderNos = new ArrayList<>();

        String uid = suningOrderQueryReq.getUid();
        String mobileNo = suningOrderQueryReq.getMobileNo();
        String customerNo = suningOrderQueryReq.getCustomerNo();
        // 获取客户信息
        CustomerInfoRes customerResp = enjoyCommonService.getCustomerInfo(uid, customerNo, mobileNo);
        //获取未结清订单信息
        List<LoanInfoNewItemFeignV2> loanList = this.queryLoanList(customerResp.getUid());
        loanList.forEach(loan->{
            String orderNo = loan.getBillNo();
            PagingResult<AssetLabelDTO> result = this.queryAssetLable(orderNo, loan.getAssetId());
            //没打代偿标或 不是所有未还分期都打代偿标时，展示订单
            if(result != null && result.getRecords().size() > 0) {
                List<Integer> labelList = result.getRecords().stream().filter(f->StringUtils.isNotEmpty(f.getObtainedLabel())).map(AssetLabelDTO::getStageNo).collect(Collectors.toList());
                for(LoanTermNewItemFeignV2 term : loan.getTermList()) {
                    //未结清的分期，只要有一期未打代偿标就展示
                    if(!TERM_PAID_STATUS.contains(term.getTermStatus().name()) && !labelList.contains(Integer.valueOf(term.getTermNo()))) {
                        orderNos.add(orderNo);
                        break;
                    }
                }
            } else {
                orderNos.add(orderNo);
            }
        });
        resp.setOrderNos(orderNos);
        return resp;
    }

    /**
     * 查询还款状态的订单信息
     * @param uid
     * @return
     */
    public List<LoanInfoNewItemFeignV2> queryLoanList(String uid) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange(RangeType.T.name());
        tnqBillReqFeign.setStatuses(LOAN_STATUS);
        tnqBillReqFeign.setBanks(Lists.newArrayList(SUNING_BANK));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        return tnqBillRespFeignV2.getLoanList();
    }

    /**
     * 查询台账是否打过获取标
     * @param orderNo
     * @param assetId
     * @return
     */
    private PagingResult<AssetLabelDTO> queryAssetLable(String orderNo, String assetId) {
        QueryAssetLabelListReq req = new QueryAssetLabelListReq();
        req.setAssetId(assetId);
        req.setOrderNo(orderNo);
        req.setPageSize(Integer.MAX_VALUE);
        return assetLabelFeignClient.queryAssetLabelList(req);
    }

    /**
     * 苏宁银行线下还款提交
     * @param suningSubmitReq
     * @return
     */
    public SuningSubmitResp suningSubmit(SuningSubmitReq suningSubmitReq) {
        List<LoanInfoNewItemFeignV2> loanList = this.queryLoanListByOrderNo(suningSubmitReq.getOrderNo());
        Integer applyAmount = this.getDeductAmount(suningSubmitReq.getTransferAmount());
        String orderNo = suningSubmitReq.getOrderNo();
        String settleType = suningSubmitReq.getSettleType();

        PagingResult<AssetLabelDTO> result = this.queryAssetLable(orderNo, null);
        //提交校验
        List<TrailPlanInfoBo> trialPlanList = this.validSubmitAndReturnTrialList(loanList, result, orderNo, settleType, applyAmount);
        Integer repayAmount = trialPlanList.stream().map(TrailPlanInfoBo::getTrailLeftAmount).reduce(Integer::sum).orElse(0);

        String uid = loanList.get(0).getUid();
        String bizSerial = UUID.randomUUID().toString();
        String deductNo = UUID.randomUUID().toString();

        //调RE提交还款
        RepayApplySubmitReq repayApplySubmitReq = buildRepayApplySubmitReq(trialPlanList, suningSubmitReq, uid, orderNo, repayAmount, bizSerial);
        RepayApplySubmitResp repayApplySubmitResp = repayFeignClientProxy.repayApply(repayApplySubmitReq);

        //还款成功，保存提交信息
        if(repayApplySubmitResp != null && !repayApplySubmitResp.getStatus().isInitAbort()){
            String orderInfo = JSON.toJSONString(this.getRepayOrderInfo(trialPlanList));
            ManualDeductDataRecord record = this.buildManualDeductDataRecord(suningSubmitReq, repayApplySubmitResp, orderInfo, bizSerial, deductNo, uid, repayAmount);
            List<ManualDeductionFlow> manualDeductionFlows = this.buildManualDeductionFlow(suningSubmitReq, repayApplySubmitReq, repayApplySubmitResp.getStatus(), uid, deductNo, bizSerial );
            manualDeductCommonService.saveManualDeductSubmitInfo(record, manualDeductionFlows);
            return SuningSubmitResp.builder().code(BatchDeductSubmitRespCodeEnum.S.getCode()).message(BatchDeductSubmitRespCodeEnum.S.getDesc()).build();
        } else {
            return SuningSubmitResp.builder().code(BatchDeductSubmitRespCodeEnum.F.getCode()).message(repayApplySubmitResp.getDesc()).build();
        }
    }

    /**
     * 订单提交之前校验并返回还款金额
     * @param loanList
     * @param orderNo
     * @param settleType 结清方式
     * @param applyAmount 转账金额
     */
    private List<TrailPlanInfoBo> validSubmitAndReturnTrialList(List<LoanInfoNewItemFeignV2> loanList, PagingResult<AssetLabelDTO> result, String orderNo, String settleType, Integer applyAmount) {
        //校验订单是否为苏宁订单
        if(CollectionUtils.isEmpty(loanList)) {
            throw new CjjClientException(9999, "非苏宁银行订单，请确认后重新提交");
        }

        Date nowDate = new Date();
        LoanInfoNewItemFeignV2 suningOrder = loanList.get(0);

        //订单已存在还款中记录，不允许再次提交
        ManualDeductionFlowExample example = new ManualDeductionFlowExample();
        example.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andStatusIn(RepayResultEnum.PROCESSING.getMapperStatus());
        List<ManualDeductionFlow> deductionFlows = manualDeductionFlowMapper.selectByExample(example);
        if(CollectionUtils.isNotEmpty(deductionFlows)) {
            throw new CjjClientException(9999, "当前订单在还款中，请处理完成后重新提交");
        }

        //提交验证
        if(SettleTypeEnum.EARLY_SETTLE.name().equals(settleType)) {
            //提前结清不能包含逾期分期
            long overDueCount = suningOrder.getTermList().stream().filter(f->TermStatus.O.equals(f.getTermStatus())).count();
            if(overDueCount > 0) {
                throw new CjjClientException(9999, "请将逾期计划结清后重新提交");
            }

            //获取试算结果（byOrder）
            String uid = suningOrder.getUid();
            List<TrailOrderInfo> requestOrderInfoList = this.getTrailOrderInfo(loanList, orderNo);
            TrailCommonResp trailCommonResp = newTrialService.callTrailCommonMethod(requestOrderInfoList, uid, nowDate, null);

            //判断申请金额是否可以提前结清
            List<TrailPlanInfoBo> trailPlanInfoBos = trailCommonResp.getTrailPlanInfoBos();
            Integer trialAmount = trailPlanInfoBos.stream().map(TrailPlanInfoBo::getTrailLeftAmount).reduce(Integer::sum).orElse(0);
            if(applyAmount.compareTo(trialAmount) < 0) {
                throw new CjjClientException(9999, "还款金额不足，请确认后重新提交");
            }
            return trailPlanInfoBos;
        } else if(SettleTypeEnum.CURRENT_SETTLE.name().equals(settleType)) {
            //例：4.9日还款日的那期在4.9-4.12号之间可以发起当期结清 (苏宁3天代偿)
            List<LoanTermNewItemFeignV2> stagePlans = suningOrder.getTermList().stream()
                    .filter(f->TERM_UNPAID_STATUS.contains(f.getTermStatus()) && getDayInt(f.getPmtDueDate()).compareTo(getDayInt(nowDate)) <= 0).collect(Collectors.toList());
            //防止跳期还款
            if(stagePlans.size() > 1) {
                throw new CjjClientException(9999, "存在多期未结清分期计划，请确认后重试");
            }
            //当期结清仅支持当期到期至代偿前的计划还款
            if(CollectionUtils.isEmpty(stagePlans) || !filterPlan(result, stagePlans)) {
                throw new CjjClientException(9999, "不存在可当期结清的计划，请确认后重试");
            }

            LoanTermNewItemFeignV2 stagePlan = stagePlans.get(0);
            Integer currentLeftAmount = stagePlan.getBnpList().stream().map(LoanBnpNewItemFeignV2::getUnpaidAmt).reduce(Integer::sum).orElse(0);
            if(currentLeftAmount.compareTo(applyAmount) > 0) {
                throw new CjjClientException(9999, "还款金额不足，请确认后重新提交");
            }
            TrailPlanInfoBo trailPlanInfoBo = TrailPlanInfoBo.builder().orderNo(suningOrder.getBillNo()).stagePlanNo(stagePlan.getTermId()).termNo(stagePlan.getTermNo()).trailLeftAmount(currentLeftAmount).build();
            return Lists.newArrayList(trailPlanInfoBo);
        } else {
            throw new CjjClientException(9999, "不支持的结清类型，请确认后重新提交");
        }
    }


    /**
     * 4.9日还款日的那期在4.9-4.12号之间可以发起当期结清 (苏宁3天代偿)
     * @param result
     * @param plans
     * @return
     */
    private boolean filterPlan(PagingResult<AssetLabelDTO> result, List<LoanTermNewItemFeignV2> plans) {
        if(CollectionUtils.isNotEmpty(plans)) {
            LoanTermNewItemFeignV2 plan = plans.get(0);
            //打标分期不能还款
            if(result != null && result.getRecords().size() > 0) {
                AssetLabelDTO assetLabel = result.getRecords().stream()
                        .filter(f->f.getStageNo().toString().equals(plan.getTermNo()))
                        .findFirst().orElse(null);
                if(assetLabel != null && TagTypeEnum.COMPENSATE.name().equals(assetLabel.getObtainedLabel())) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    /**
     * date转换成数值(20220303)
     * @param date
     * @return
     */
    private Integer getDayInt(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return Integer.valueOf(sdf.format(date));
    }

    /**
     * 查询还款状态的订单信息
     * @param orderNo
     * @return
     */
    public List<LoanInfoNewItemFeignV2> queryLoanListByOrderNo(String orderNo) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(Lists.newArrayList(orderNo));
        tnqBillReqFeign.setRange(RangeType.T.name());
        tnqBillReqFeign.setBanks(Lists.newArrayList(SUNING_BANK));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        return tnqBillRespFeignV2.getLoanList();
    }

    /**
     * 获取还款订单，分期信息
     * @param loanList
     * @param orderNo
     * @return
     */
    public List<TrailOrderInfo> getTrailOrderInfo(List<LoanInfoNewItemFeignV2> loanList, String orderNo) {
        List<TrailOrderInfo> requestOrderInfoList = new ArrayList<>();
        loanList.get(0).getTermList().forEach(term->{
            TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
            trailOrderInfo.setOrderNo(orderNo);
            trailOrderInfo.setStagePlanNo(term.getTermId());
            requestOrderInfoList.add(trailOrderInfo);
        });
        return requestOrderInfoList;
    }

    /**
     * 获取还款订单，分期信息
     * @param trialPlanList
     * @return
     */
    public List<TrailOrderInfo> getRepayOrderInfo(List<TrailPlanInfoBo> trialPlanList) {
        List<TrailOrderInfo> requestOrderInfoList = new ArrayList<>();
        trialPlanList.forEach(term->{
            TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
            trailOrderInfo.setOrderNo(term.getOrderNo());
            trailOrderInfo.setStagePlanNo(term.getStagePlanNo());
            requestOrderInfoList.add(trailOrderInfo);
        });
        return requestOrderInfoList;
    }

    /**
     * 构建repayengine还款请求
     * @param trialPlanList
     * @param orderNo
     * @param repayAmount 试算金额（非页面提交的还款金额）
     * @param bizSerial 执行业务流水号
     * @return
     */
    private RepayApplySubmitReq buildRepayApplySubmitReq(List<TrailPlanInfoBo> trialPlanList, SuningSubmitReq suningSubmitReq,
                                                         String uid, String orderNo, Integer repayAmount, String bizSerial) {

        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = Lists.newArrayList();
        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayListWithExpectedSize(1);

        trialPlanList.forEach(v -> {
            RepayApplySubmitReq.StagePlanItem stagePlanItem = RepayApplySubmitReq.StagePlanItem.builder()
                    .orderNo(orderNo)
                    .stagePlanNo(v.getStagePlanNo())
                    .stageNo(Integer.valueOf(v.getTermNo()))
                    .stageOrderNo(orderNo)
                    .payType(PayType.FUND_OFFLINE_PAY)
                    .amount(v.getTrailLeftAmount()).build();
            stagePlanItemList.add(stagePlanItem);
        });

        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayInstrumentNo(bizSerial);
        payItem.setPayAmount(repayAmount);
        payItem.setPayType(PayType.FUND_OFFLINE_PAY);
        payItemList.add(payItem);

        //额外参数透传转账名称和转账卡号，通过RE透传给资金
        Map<String, String> extentMap = new HashMap<>();
        FundOfflinePayParams params = new FundOfflinePayParams();
        params.setRepayAccountName(suningSubmitReq.getTransferName());
        params.setRepayAccount(suningSubmitReq.getTransferCardNo());
        params.setDockingSubmitAmt(this.getDeductAmount(suningSubmitReq.getTransferAmount()).toString());
        extentMap.put("fundOfflinePayParams", JSON.toJSONString(params));

        extentMap.put("extRepayType", PaymentTypeEnum.OFFLINE.getBizName());
        // 线下还款短信场景码
        extentMap.put("sceneCode", SENCE_CODE);


        RepayApplySubmitReq repayApplySubmitReq = new RepayApplySubmitReq();
        repayApplySubmitReq.setExtInfoMap(extentMap);
        repayApplySubmitReq.setUid(uid);
        repayApplySubmitReq.setRequestSource(cn.caijiajia.accountingoperation.constant.Constants.SYSTEMNAME);
        repayApplySubmitReq.setBizSerial(bizSerial);
        repayApplySubmitReq.setRepayAmount(repayAmount);
        repayApplySubmitReq.setRepayType(RepayType.BY_STAGE_PLAN);
        repayApplySubmitReq.setRepayWay(RepayWay.AO_OFFLINE);
        repayApplySubmitReq.setSceneCode(SENCE_CODE);
        repayApplySubmitReq.setStagePlanItemList(stagePlanItemList);
        repayApplySubmitReq.setPayItemList(payItemList);
        return repayApplySubmitReq;
    }

    /**
     * 构建主表信息
     * @param suningSubmitReq
     * @param repayApplySubmitResp
     * @param orderInfo
     * @param bizSerial
     * @param deductNo
     * @param uid
     * @param deductAmount
     * @return
     */
    private ManualDeductDataRecord buildManualDeductDataRecord(SuningSubmitReq suningSubmitReq, RepayApplySubmitResp repayApplySubmitResp,
                                                               String orderInfo, String bizSerial, String deductNo, String uid, Integer deductAmount){

        String operator = suningSubmitReq.getOperator();
        // 发起人id
        String createdId = innerssoVoFeignClientProxy.getUserIdByUsername(operator);

        ManualDeductDataRecord dataRecord = new ManualDeductDataRecord();
        dataRecord.setDeductNo(deductNo);
        dataRecord.setDeductExecNo(bizSerial);
        dataRecord.setUid(uid);
        dataRecord.setCusDeductAmount(this.getDeductAmount(suningSubmitReq.getTransferAmount()));
        dataRecord.setDeductAmount(deductAmount);
        dataRecord.setDeductSucessAmt(0);
        dataRecord.setSceneCode(SENCE_CODE);
        dataRecord.setDeductQueryType(suningSubmitReq.getSettleType());
        dataRecord.setDeductCardId(suningSubmitReq.getTransferCardNo());
        ManualDeductResultEnum manualDeductResultEnum = manualDeductCommonService.convertDeductResult(repayApplySubmitResp.getStatus());
        dataRecord.setHandleStatus(manualDeductResultEnum.name());
        if(ManualDeductResultEnum.FAILURE.equals(manualDeductResultEnum)){
            dataRecord.setStatusDesc(StringUtils.left(repayApplySubmitResp.getDesc(),120));
        } else {
            dataRecord.setStatusDesc(manualDeductResultEnum.getDesc());
        }
        dataRecord.setDeductChanel("");
        dataRecord.setBatchNo(deductNo);
        dataRecord.setCreatedBy(operator);
        dataRecord.setOrderInfo(orderInfo);
        dataRecord.setTransferName(suningSubmitReq.getTransferName());
        dataRecord.setTransferCardNo(suningSubmitReq.getTransferCardNo());
        dataRecord.setTransferBank(SUNING_BANK);
        dataRecord.setTradeType(TradeTypeEnum.ORDER.name());
        dataRecord.setCreatedId(createdId);
        return dataRecord;
    }

    private Integer getDeductAmount(Double transferAmount) {
        BigDecimal amount = BigDecimal.valueOf(transferAmount).multiply(new BigDecimal(100));
        return amount.intValue();
    }

    /**
     * 构建从表信息
     * @param suningSubmitReq
     * @param repayApplySubmitReq
     * @param status re还款状态
     * @param uid
     * @param deductNo
     * @param deductExecNo
     * @return
     */
    private List<ManualDeductionFlow> buildManualDeductionFlow(SuningSubmitReq suningSubmitReq, RepayApplySubmitReq repayApplySubmitReq, RepayStatus status,
                                                               String uid, String deductNo, String deductExecNo){

        Map<String, List<RepayApplySubmitReq.StagePlanItem>> submitOrderMap =  repayApplySubmitReq.getStagePlanItemList().stream().collect(Collectors.groupingBy(RepayApplySubmitReq.StagePlanItem::getStageOrderNo));
        List<ManualDeductionFlow> manualDeductionFlows = new ArrayList<>();
        submitOrderMap.forEach((k,v) ->{
            Integer deductAmount = v.stream().mapToInt(RepayApplySubmitReq.StagePlanItem::getAmount).sum();
            ManualDeductionFlow manualDeductionFlow = new ManualDeductionFlow();
            manualDeductionFlow.setBizSerial(UUID.randomUUID().toString());
            manualDeductionFlow.setUid(uid);
            manualDeductionFlow.setOrderNo(k);
            manualDeductionFlow.setDeductAmount(deductAmount);
            manualDeductionFlow.setDeductCard(suningSubmitReq.getTransferCardNo());
            manualDeductionFlow.setStatus(status.name());
            manualDeductionFlow.setStatusDesc(status.getCaption());
            manualDeductionFlow.setDeductDetail(StringUtils.left(JSON.toJSONString(repayApplySubmitReq), AccountingoperationConstants.MANUAL_DEDUCT_DETAIL_MAX_SIZE));
            manualDeductionFlow.setCreatedBy(suningSubmitReq.getOperator());

            manualDeductionFlow.setDeductItemType("normal");
            manualDeductionFlow.setBank(SUNING_BANK);
            manualDeductionFlow.setDeductNo(deductNo);
            manualDeductionFlow.setBatchNo(deductNo);
            manualDeductionFlow.setDeductExecNo(deductExecNo);
            manualDeductionFlows.add(manualDeductionFlow);

        });
        return manualDeductionFlows;
    }
}
