package cn.caijiajia.fundcore.proxy;

import cn.caijiajia.bankgateway.common.bo.*;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.proxy.BankAppInterface;
import cn.caijiajia.bankgateway.common.req.*;
import cn.caijiajia.bankgateway.common.resp.BankDeductLogResp;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.bo.common.SubAccountBo;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.CodeEnum;
import cn.caijiajia.fundcore.enums.DicTypeCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.IPreLendService;
import cn.caijiajia.fundcore.service.fundcore.reexChange.impl.OrderReexChangeService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.util.BankDockingCryptoUtils;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.DockingPaymentDelegator;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * copy原AbstractBankApp类{@see cn.caijiajia.bankgateway.spi.proxy.AbstractBankApp}
 * 以覆盖其中数据库操作类
 */
@Slf4j
public abstract class AbstractBankApp extends BankAppInterface {

    public final static String DATE_FORMAT_A = "yyyy-MM-dd";

    public final static String DATE_FORMAT_B = "yyyyMMdd";

    public final static String PART_REPAY = "partRepay";

    @Autowired
    private BankDockingCryptoUtils bankDockingCryptoUtils;
    @Autowired
    protected BankDockingProducer bankDockingProducer;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    protected TransLogMapper transLogMapper;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private UserFeignClient userRpc;
    @Autowired
    private DockingPaymentDelegator dockingPaymentDelegator;
    @Autowired
    private IPreLendService preLendService;
    @Autowired
    private IRepayService repayService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BfTaskThreadFactory bfTaskThreadFactory;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private OrderReexChangeService orderReexChangeService;

    @Resource
    private RepayTrialCustomFactory repayTrialCustomFactory;
    @Autowired
    private FundCoreService fundCoreService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private DictClient dictClient;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private Configs configs;

    /**
     * 放款业务-解密&业务
     *
     * @param cipherRequest
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> lend(CipherRequest cipherRequest) throws Exception {
        JSONObject joRequest = bankDockingCryptoUtils.decodeBody(cipherRequest);
        LendForm lendForm = JSONObject.parseObject(joRequest.toJSONString(), LendForm.class);
        checkBank(cipherRequest.getBank());
        lendForm.setBank(cipherRequest.getBank());
        return preLendService.lend(lendForm);
    }

    @Override
    public QuerySupportBankResp querySupportBank(QuerySupportBankReq querySupportBankReq) {
        return commonService.querySupportBank(querySupportBankReq);
    }

    /**
     * 判断是否支持银行的方法
     *
     * @param bank 银行名称
     */
    protected void checkBank(String bank) {
    }

    @Override
    public Map<String, Object> queryTradeStatus(QueryTradeReq req) throws Exception {
        return null;
    }

    @Override
    public RepayResp repay(CipherRequest cipherRequest) {
        JSONObject joRequest;
        try {
            joRequest = this.bankDockingCryptoUtils.decodeBody(cipherRequest);
        } catch (Exception var4) {
            throw new CjjServerException(var4);
        }
        log.info("还款参数：{}", joRequest);
        RepayReq repayReq = JSONObject.parseObject(joRequest.toJSONString(), RepayReq.class);
        return repayService.repay(repayReq);
    }

    /**
     * 多订单还款
     * @param req
     * @return
     */
    public RepayResp repayLists(RepayListsReq req) {
        log.info("多订单还款参数：{}", JSON.toJSONString(req));
        return repayService.repayLists(req);
    }

    /**
     * 查询还款状态
     *
     * @param req
     * @return
     * @throws Exception
     */
    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.REPAY_FUND_DEDUCT_RESULT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public RepayResp queryRepayStatus(@FlowNodeBizData(type = ContextBizDataType.PROXY) QueryTradeReq req) {
        TransResultStatus resultStatus = TransResultStatus.UNKNOWN;
        RepayResp repayResp = RepayResp.builder().transResult(resultStatus.toString()).build();
        BfFlowInfoExample flowInfoExample = new BfFlowInfoExample();
        flowInfoExample.createCriteria().andBizSerialEqualTo(req.getBizSerial());
        List<BfFlowInfo> tasks = bfFlowInfoMapper.selectByExample(flowInfoExample);
        if (CollectionUtils.isEmpty(tasks)) {
            repayResp = this.searchPaymentResult(req);
            if (repayResp != null &&
                    (TransResultStatus.FAILED.toString().equals(repayResp.getTransResult()) ||
                            TransResultStatus.SUCCESS.toString().equals(repayResp.getTransResult()))) {
                TransLog updateLog = new TransLog();
                updateLog.setResult(repayResp.getTransResult());
                updateLog.setDeductChannel(repayResp.getChannel());
                updateLog.setMessage(StringUtils.isNotBlank(repayResp.getMessage()) && repayResp.getMessage().length() > 45 ?
                        repayResp.getMessage().substring(0, 44) : repayResp.getMessage());
                transLogService.updateTransLogByBizSerial(updateLog, req.getBizSerial());
            }
        } else {
            BfFlowInfo task = tasks.get(0);
            if (BizFlowStatus.SUCCESS.toString().equals(task.getExecStatus())) {
                TransLog transLog = transLogService.selectTransLogByBizSerial(req.getBizSerial());
                // 百信dcp、小贷dcp有多条记录
                if ("PF-fundaccountfundcore_standard_repayLists_migrate".equals(task.getBizKey())) {
                    transLog = transLogService.aiBankDcpQueryLogByParentSerial(req.getBizSerial(), req.getBank());
                }
                repayResp.setTransResult(transLog.getResult());
                repayResp.setMessage(transLog.getMessage());
                repayResp.setMerchSerial(transLog.getSerialNo());
                repayResp.setChannel(transLog.getDeductChannel());
                OrderExtendBo orderExtendBo = stageOrderService.queryOrderExtendBo(transLog.getStageOrderNo());
                // 小贷联合贷扣款渠道为小贷，这边需要返回给上游bank
                if (orderExtendBo != null && BooleanUtils.isTrue(orderExtendBo.getJointLoan())) {
                    repayResp.setChannel(transLog.getBank());
                }
                //查询实际还款金额
                boolean isPartRepayBank = configs.getBankAssetidList().containsKey(PART_REPAY) && configs.getBankAssetidList().get(PART_REPAY).contains(transLog.getBank());
                if (isPartRepayBank) {
                    repayResp.setRepayAmount(transLog.getAmount());
                }
                Map<String, Object> ext = new HashMap<String, Object>();
                //组装还款失败话术给上游
                if (ifLightAsset(transLog.getBank(), transLog.getAssetId())) {
                    String vaule = null;
                    LinkedHashMap<String, DictItem> dictItems = dictClient.listDictByTypeCode(DicTypeCodeEnum.REPAY_ERROR_MSG_LIGHT.name());
                    Iterator it = dictItems.entrySet().iterator();
                    while (it.hasNext()) {
                        Map.Entry entry = (Map.Entry) it.next();
                        DictItem dict1 = (cn.caijiajia.dict.starter.entity.DictItem) entry.getValue();
                        for (DictItem dic2 : dict1.getChildren()) {
                            for (DictItem dic3 : dic2.getChildren()) {
                                for (DictItem dic4 : dic3.getChildren()) {
                                    if (dic4.getDictItemName().equals(transLog.getMessage())) {
                                        vaule = dic2.getDictItemCode();
                                    }
                                }
                            }
                        }
                    }
                    ext.put(CodeEnum.REPAY_FAIL_CODE.name(), vaule);
                }
                // 解析还款时间
                String respInfo = transLog.getRespInfo();
                if (!Strings.isNullOrEmpty(respInfo)) {
                    try {
                        RepayResult repayResult = JSONObject.parseObject(respInfo, RepayResult.class);
                        repayResp.setRepayTime(repayResult.getRepayTime());
                        repayResp.setRepayCard(repayResult.getRepayCardNo());
                    } catch (Exception e) {
                        log.warn("获取还款时间失败", e);
                    }
                }
                //查询实际还款成功时间
                try {
                    if (transLog.getMerchDate() != null) {
                        ext.put("dockingIncomeDate", DateUtils.dateToString(transLog.getMerchDate(), "yyyy-MM-dd HH:mm:ss"));
                    } else {
                        ext.put("dockingIncomeDate", DateUtils.dateToString(new Date(), "yyyy-MM-dd HH:mm:ss"));
                    }
                } catch (Exception e) {
                    log.warn("获取资方实际入账时间失败", e);
                }


                //求同存异
                if (req.getBank().equals(BankEnum.CCICBANK.toString()) || req.getBank().equals(BankEnum.NJBANK.toString()) || req.getBank().equals(BankEnum.FMBANK.toString())) {
                    // 返回本次还款入账明细 和 还款计划 及 还款计划成份
                    repayResp.setBankStageOrderBo(fundCoreService.getStageOrder(GetStageOrderReq.builder().orderNo(transLog.getStageOrderNo())
                            .bank(req.getBank()).build()));
                    RepayTransBo repayTransBo = JSONObject.parseObject(JSONObject.parseObject(task.getRequestParam()).getString("value"), RepayTransBo.class);
                    if (req.getBank().equals(BankEnum.CCICBANK.toString()) && repayTransBo != null) {
                        repayResp.setAmountDetailList(repayTransBo.getRepayResult().getAmountDetails());
                    }

                    if (req.getBank().equals(BankEnum.NJBANK.toString()) || req.getBank().equals(BankEnum.FMBANK.toString())) {
                        try {
                            RepayResult repayResult = Optional.ofNullable(transLog.getRespInfo()).map(transLogRspInfo -> JSON.parseObject(transLogRspInfo, RepayResult.class)).orElse(null);
                            if (repayResult != null) {
                                repayResp.setAmountDetailList(repayResult.getAmountDetails());
                            }
                        } catch (Exception e) {
                            log.warn("query repay status parse response error.", transLog);
                        }
                    }
                    // 南京银行 逾期还款，RE可以直接忽略本次还款结果，会调用incomeNotify
                    if (req.getBank().equals(BankEnum.NJBANK.toString()) || req.getBank().equals(BankEnum.FMBANK.toString())) {
                        String noSendRepayRequestFlag = Optional.ofNullable(task.getFacts()).map(facts -> JSON.parseObject(facts)).map(json -> json.getString("fundStandardNoSendRepayRequestFlag")).orElse(null);
                        ext.put("ignoreRepayResult", RepaymentTypeEnum.OVERDUE_REPAY.name().equals(transLog.getSubTransType()) || YesNoEnum.YES.name().equals(noSendRepayRequestFlag));
                    }
                }
                repayResp.setExt(ext);
            } else {
                if (synchronousRepay()) {
                    bfTaskThreadFactory.restoreTask(task.getBizSerial(), task.getBizKey(), req.getBank());
                }
            }

        }
        return repayResp;
    }

    protected boolean ifLightAsset(String bank, String assetId) {
        FundsPartner fundsPartner = configurationService.getFundsPartner(bank, assetId);
        if (fundsPartner == null) {
            return false;
        }
        AssetAttributeEnum code = AssetAttributeEnum.getAssetAttributeEnumByCode(fundsPartner.getAssetsAttribute());
        if (AssetAttributeEnum.LIGNT_ASSET.equals(code)) {
            return true;
        }
        return false;

    }

    private String getRepayBsKey(String bank, String assetId) {
        if (Strings.isNullOrEmpty(assetId)) {
            return repayConfigs.getRepayBizkey().get(bank);
        }

        String bsKey = getRepayBsKey(bank + "." + assetId, null);
        if (Strings.isNullOrEmpty(bsKey)) {
            return getRepayBsKey(bank, null);
        }
        return bsKey;
    }

    protected boolean synchronousRepay() {
        Map<String, BankInfoConfig> configs = bankInfoConfigs.getBankInfoConfig();
        if (configs == null) {
            return true;
        }
        BankInfoConfig bankInfoConfig = configs.get(DbKeyThreadlocalStore.getBankThreadLocal());
        if (bankInfoConfig == null || bankInfoConfig.getSynchronousRepay() == null) {
            return true;
        }
        return bankInfoConfig.getSynchronousRepay();
    }

    /**
     * 查询payment结果
     *
     * @param queryTradeReq
     * @return
     */
    private RepayResp searchPaymentResult(QueryTradeReq queryTradeReq) {
        PaymentResultBo paymentResultBo;
        try {
            paymentResultBo = this.dockingPaymentDelegator.searchLog(queryTradeReq.getBizSerial(), queryTradeReq.isForceQuery());
        } catch (Exception var4) {
            log.warn("调用payment异常", var4);
            return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).code(1001).message("超时").build();
        }

        return RepayResp.builder().transResult(paymentResultBo.getResult())
                .code(paymentResultBo.getCode())
                .message(paymentResultBo.getMessage())
                .channel(CollectionUtils.isNotEmpty(paymentResultBo.getChannels()) ? (String) paymentResultBo.getChannels().get(0) : "")
                .merchSerial(paymentResultBo.getMerchSerial())
                .build();
    }

    @Override
    public BankStageOrderBo getStageOrder(GetStageOrderReq getStageOrderReq) {
        return null;
    }

    /**
     * 根据借据号查询订单信息
     *
     * @param req
     * @return
     */
    @Override
    public BankStageOrderBo getStageOrder(GetLoanReceiptReq req) {
        return null;
    }

    protected String getBankDeductTransType() {
        return "REPAY";
    }

    @Override
    public BankDeductLogResp getBankDeductLogs(BankDeductLogReq req) {
        //TODO:如果mobile为空或者req为空，下面会抛NPE
        if (req == null || StringUtils.isEmpty(req.getMobile())) {
            log.warn("传参不正确，req={}", JSONObject.toJSONString(req));
        }
        ParameterThreadLocal.setUid(null);
        UserVo userVo = userRpc.getUserInfoByMobile(req.getMobile());

        TransLogExample example = new TransLogExample();
        TransLogExample.Criteria criteria = example.createCriteria();
        criteria.andUidEqualTo(userVo.getUid()).andTransTypeEqualTo(getBankDeductTransType());

        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(req.getBank());
        }

        if (StringUtils.isNotBlank(req.getCardNo())) {
            criteria.andCardNoEqualTo(req.getCardNo());
        }
        if (StringUtils.isNotBlank(req.getResult())) {
            criteria.andResultEqualTo(req.getResult());
        }
        if (StringUtils.isNotBlank(req.getStartDate())) {
            try {
                if (null != DateUtils.stringToDate(req.getStartDate(), DATE_FORMAT_A)) {
                    criteria.andUpdatedAtGreaterThanOrEqualTo(DateUtils.stringToDate(req.getStartDate(), DATE_FORMAT_A));
                } else if (null != DateUtils.stringToDate(req.getStartDate(), DATE_FORMAT_B)) {
                    criteria.andUpdatedAtGreaterThanOrEqualTo(DateUtils.stringToDate(req.getStartDate(), DATE_FORMAT_B));
                }
            } catch (Exception e) {
                throw new CjjClientException(e);
            }
        }
        if (StringUtils.isNotEmpty(req.getEndDate())) {
            try {
                if (null != DateUtils.stringToDate(req.getEndDate(), DATE_FORMAT_A)) {
                    criteria.andUpdatedAtLessThanOrEqualTo(DateUtils.stringToDate(req.getEndDate(), DATE_FORMAT_A));
                } else if (null != DateUtils.stringToDate(req.getEndDate(), DATE_FORMAT_B)) {
                    criteria.andUpdatedAtLessThanOrEqualTo(DateUtils.stringToDate(req.getEndDate(), DATE_FORMAT_B));
                }
            } catch (Exception e) {
                throw new CjjClientException(e);
            }
        }
        if (null != req.getCurrent() && null != req.getPageSize()) {
            example.setOrderByClause("updated_at desc limit " + String.valueOf(req.getCurrent() - 1) + "," + req.getPageSize());
        } else {
            example.setOrderByClause("updated_at desc");
        }

        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        log.info("银行扣款页面transLogs：" + JSONObject.toJSONString(transLogs));
        List<BankTransLogBo> bankTransLogBos = Lists.newArrayList();
        for (TransLog transLog : transLogs) {
            BankTransLogBo bankTransLogBo = new BankTransLogBo();
            BeanUtils.copyProperties(transLog, bankTransLogBo);
            bankTransLogBo.setSerialNo(getBankDeductSerialNo(transLog));
            bankTransLogBos.add(bankTransLogBo);
        }

        BankDeductLogResp resp = new BankDeductLogResp();
        resp.setLogs(bankTransLogBos);
        resp.setTotal(transLogMapper.countByExample(example));

        return resp;
    }

    protected String getBankDeductSerialNo(TransLog transLog) {
        return transLog.getBizSerial();
    }

    public Integer getRepayTrial(String stageOrderNo, String bank) {
        return repayTrialCustomFactory.execute(stageOrderNo, bank);
    }

    @Override
    @Transactional
    public PlanDetail getPlanDetail(String stageOrderNo, List<String> stages) {
        List<Integer> stageList = Lists.newArrayList();
        for (String stage : stages) {
            stageList.add(Integer.valueOf(stage));
        }
        List<StagePlan> stagePlans = stagePlanService.getStagePlansWithBlobs(stageOrderNo, stageList);
        List<PlanDetail.PlanInfo> planInfos = Lists.newArrayList();
        for (StagePlan stagePlan : stagePlans) {
            if (!Strings.isNullOrEmpty(stagePlan.getExtraParam())) {
                SubAccountBo subAccountBo = JSON.parseObject(stagePlan.getExtraParam(), SubAccountBo.class);
                if (BankEnum.FUQIHXB.toString().equals(DbKeyThreadlocalStore.getBankThreadLocal())) {
                    Boolean nedFix = false;
                    JSONObject jsonObject = JSONObject.parseObject(stagePlan.getExtraParam());
                    Integer bankAmount = MoneyUtil.yuan2Fen(jsonObject.getBigDecimal("bankAmount"));
                    //兼容历史bug
                    if (bankAmount >= (stagePlan.getPrincipal() * 2)) {
                        bankAmount -= stagePlan.getPrincipal();
                        nedFix = true;
                    }
                    subAccountBo.setBankAmount(bankAmount);
                    subAccountBo.setShuheAmount(MoneyUtil.yuan2Fen(jsonObject.getBigDecimal("shuheAmount")));
                    if (nedFix) {
                        jsonObject.put("bankAmount", MoneyUtil.fen2Yuan(bankAmount));
                        StagePlan updateStagePlan = new StagePlan();
                        updateStagePlan.setExtraParam(jsonObject.toJSONString());
                        updateStagePlan.setId(stagePlan.getId());
                        stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
                    }

                }
                planInfos.add(PlanDetail.PlanInfo.builder()
                        .bankAmount(subAccountBo.getBankAmount())
                        .shuheAmount(subAccountBo.getShuheAmount())
                        .stageNo(stagePlan.getStageNo())
                        .build());
            }
        }
        return PlanDetail.builder()
                .planInfos(planInfos)
                .stageOrderNo(stageOrderNo)
                .build();
    }


    /**
     * 退汇订单申请
     *
     * @param reexChangeReq
     */
    @Override
    public OrderReexChangeBo orderReexChangeApply(OrderReexChangeReq reexChangeReq) {
        List<String> orderNos = reexChangeReq.getOrderNos();
        //优先判断该资方是否支持退汇
//        if (!bankInfoConfigs.getSupportReexChangeBank().contains(reexChangeReq.getBank())) {
//            return OrderReexChangeBo.builder()
//                    .bank(reexChangeReq.getBank())
//                    .orderNoList(orderNos)
//                    .msg("退汇处理失败，该资方不支持退汇")
//                    .batchNo(reexChangeReq.getBatchNo())
//                    .reexChangeStatus(TransResultStatus.FAILED.name())
//                    .build();
//        }

        //判断传入的订单号数量和资金查到的数量是否一致，防止订单号错误。一条不一致就直接返回失败。
        if (stageOrderService.getOrderCountByOrderNosAndFundStatus(orderNos, BankPlanStatusEnum.LENDING.name()) != orderNos.size()) {
            return OrderReexChangeBo.builder()
                    .bank(reexChangeReq.getBank())
                    .orderNoList(orderNos)
                    .msg("退汇处理失败，订单数量与资金查到的不匹配")
                    .batchNo(reexChangeReq.getBatchNo())
                    .reexChangeStatus(TransResultStatus.FAILED.name())
                    .build();
        }
        return orderReexChangeService.orderReexChangeApply(reexChangeReq);
    }


    /**
     * 查询退汇结果接口
     *
     * @param reexChangeReq
     * @return
     */
    @Override
    public List<OrderReexChangeBo> orderReexChangeQuery(OrderReexChangeReq reexChangeReq) {
        return orderReexChangeService.orderReexChangeQuery(reexChangeReq);
    }

    /**
     * 查询订单相关信息
     *
     * @param getOrderInfoBo
     * @return
     */
    @Override
    public QueryOrderStatusResp getOrderInfos(GetOrderInfoBo getOrderInfoBo) {
        return null;
    }

}
