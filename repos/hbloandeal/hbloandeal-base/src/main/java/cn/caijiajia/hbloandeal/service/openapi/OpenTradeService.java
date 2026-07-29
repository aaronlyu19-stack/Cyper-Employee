package cn.caijiajia.hbloandeal.service.openapi;

import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.User;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayInfoResp;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayPrePayReq;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayPrePayResp;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.AuditStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.resp.LendOperationRecordBank;
import cn.caijiajia.hbloandeal.common.resp.LendOperationRecordReq;
import cn.caijiajia.hbloandeal.common.resp.LendOperationRecordResp;
import cn.caijiajia.hbloandeal.common.resp.PreLoanInfoResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.RaisecreditFeignClient;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import cn.caijiajia.hbloandeal.delegator.VcodeFeignClient;
import cn.caijiajia.hbloandeal.domain.LendOperationRecord;
import cn.caijiajia.hbloandeal.domain.PendingLendRequest;
import cn.caijiajia.hbloandeal.openapi.TradeSubmitInfo;
import cn.caijiajia.hbloandeal.service.PendingLendRequestService;
import cn.caijiajia.hbloandeal.service.lendv4.LendOperationRecordService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.service.tradepwd.TradePasswordService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.req.QueryLendRecordReq;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.common.resp.LendRecordResp;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import cn.caijiajia.loan.common.req.loantrial.LoanTrialReq;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.resp.LendTrialResp;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.tradeorder.common.req.refund.RefundResultReq;
import cn.caijiajia.tradeorder.common.req.refund.RefundSubmitReq;
import cn.caijiajia.tradeorder.common.req.trade.TradeResultReq;
import cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq;
import cn.caijiajia.tradeorder.common.resp.refund.RefundResultResp;
import cn.caijiajia.tradeorder.common.resp.refund.RefundSubmitResp;
import cn.caijiajia.tradeorder.common.resp.trade.TradeResultResp;
import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import cn.caijiajia.userauth.common.constants.SceneEnum;
import cn.caijiajia.userauth.common.constants.UsageSubScene;
import cn.caijiajia.userauth.common.req.VerifyOtpReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.*;

/**
 * Created by Terry on 2019/8/29.
 */
@Slf4j
@Service
public class OpenTradeService {

    @Autowired
    private RaisecreditFeignClient raisecreditFeignClient;

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private VcodeFeignClient vcodeFeignClient;

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Autowired
    private UserDelegator userDelegator;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private AccountService accountService;

    @Autowired
    private EnjoyPayInfoService enjoyPayInfoService;

    @Autowired
    private Configs configs;

    @Autowired
    private TradePasswordService tradePasswordService;

    @Autowired
    protected PendingLendRequestService pendingLendRequestService;
    
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LendViewFeignClient lendViewFeignClient;

    @Autowired
    private LendOperationRecordService lendOperationRecordService;

    @Autowired
    private LendFeignClient lendFeignClient;

    @Autowired
    private LendUpgradeConfigs upgradeConfigs;

    @Autowired
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;


    private static final Integer LOAN_TRIALREQ_TOTAL_STAGE = 1;

    private static final String LOAN_BUSINESS_TYPE = "ENJOY_PAY";

    private static final String AMOUNT_PARAM = "amount";

    public EnjoyPayInfoResp getEnjoyPayInfo(String uid) {
        User userInfo = userDelegator.getUserInfo(uid);
        if (userInfo == null) {
            throw new CjjClientException(ErrorResponseConstants.USER_NOT_EXIST_ERROR_CODE, ErrorResponseConstants.USER_NOT_EXIST_ERROR_MSG);
        }
        EnjoyPayInfoResp enjoyPayInfo = EnjoyPayInfoResp.builder().build();

        //判断用户是否在还享花灰度内
        boolean showEnjoyPay = configs.getOpenApiShowEnjoyPaySwitch() == 1;
        enjoyPayInfo.setShowEnjoyPay(showEnjoyPay);

        if(!showEnjoyPay){
            return enjoyPayInfo;
        }

        //获取审核状态
        AuditStatusResp auditStatus = raisecreditFeignClient.selectAuditStatus(uid);
        String userAuditStatus = auditStatus != null ? auditStatus.getAuditStatus().name() : AuditStatus.CREATED.name();
        enjoyPayInfo.setAuditStatus(userAuditStatus);

        boolean auditAccepted = AuditStatusEnum.ACCEPTED.name().equals(userAuditStatus);
        enjoyPayInfo.setAuditAccepted(auditAccepted);

        //判断是否有还享花额度
        AccountResp account = accountService.getAccountLimit(uid, BizTypeCode.ENJOY_PAY.name());

        boolean hasEnjoyPayAccount = account != null && account.getLimit()>0;
        Integer availableEnjoyPayLimit = hasEnjoyPayAccount ? Math.max(account.getAvailableLimit(),0) : 0;
        enjoyPayInfo.setHasEnjoyPayAccount(hasEnjoyPayAccount);
        enjoyPayInfo.setAvailableEnjoyPayLimit(availableEnjoyPayLimit);

        //还享花申请流程是否开放
        boolean canInitiateApply = configs.getEnjoyPayApplySwitch() == 1;
        enjoyPayInfo.setCanInitiateApply(canInitiateApply);

        //设置提示话术
        enjoyPayInfoService.updatePromptMessage(enjoyPayInfo,uid,userAuditStatus);

        //是否有默认还款卡
        enjoyPayInfo.setHasDefaultRepayCard(enjoyPayInfoService.hasEnjoyPayDefaultRepayCard(uid));

        //设置出账日、还款日
        enjoyPayInfoService.updateEnjoyPayBillDate(enjoyPayInfo,uid);

        // 判断是否需要身份证认证ocr
        boolean needIdentificationOCR = applyCollectorFeignClient.lendProcessNeedIdentificationOCR();
        if (needIdentificationOCR) {
            enjoyPayInfo.setNeedDsIdCardOcr(true);
            enjoyPayInfo.setDsIdCardOcrUrl("");
        }

        return enjoyPayInfo;
    }

    //计算还享花利息
    public EnjoyPayPrePayResp calculateFee(EnjoyPayPrePayReq enjoyPayPrePayReq) {
        if (enjoyPayPrePayReq.getAmount() == null || enjoyPayPrePayReq.getAmount() == 0) {
            throw new CjjClientException(ErrorResponseConstants.PARAM_ERROR_CODE,String.format(ErrorResponseConstants.PARAM_ERROR_MSG,AMOUNT_PARAM));
        }
        EnjoyPayPrePayResp prePayResp = new EnjoyPayPrePayResp();
        LoanTrialReq loanTrialReq = new LoanTrialReq();
        loanTrialReq.setUid(enjoyPayPrePayReq.getUid());
        loanTrialReq.setTotalStage(LOAN_TRIALREQ_TOTAL_STAGE);
        loanTrialReq.setBusinessType(BusinessTypeEnum.ENJOY_PAY);
        loanTrialReq.setPrincipal(enjoyPayPrePayReq.getAmount());
        loanTrialReq.setProduct(ProductEnum.STORE_PAY);
        loanTrialReq.setBank(configs.getLoanAssetConfig().get(LOAN_BUSINESS_TYPE));
        LoanTrialResp loanTrialResp = loanFeignClient.loanTrial(loanTrialReq);
        List<LendTrialResp> trialPlans = loanTrialResp.getTrialPlans();
        LendTrialResp lendTrialResp = trialPlans.get(0);
        //利息
        prePayResp.setInterest(lendTrialResp.getFee());
        return prePayResp;
    }



    public TradeSubmitResp submitTrade(TradeSubmitInfo tradeSubmitInfo) {
        TradeSubmitReq req = tradeSubmitInfo.getTradeSubmitInfo();
        String uid = req.getUid();

        if (StringUtils.isNotEmpty(tradeSubmitInfo.getOtp())) {
            tradePasswordService.verifyOtp(VerifyOtpReq.builder()
                    .uid(uid)
                    .subScene(UsageSubScene.MALL_ENJOY_PAY)
                    .scene(SceneEnum.USAGE_DEAL_PASSWORD)
                    .otp(tradeSubmitInfo.getOtp()).build());
        } else {
            TradeSubmitInfo.VCodeInfo vCodeInfo = tradeSubmitInfo.getVCodeInfo();
            User userVo = userDelegator.getUserInfo(uid);
            String mobile = userVo.getMobile();

            Map<String, String> params = Maps.newHashMap();
            params.put("mobile", mobile);
            params.put("seqNo", vCodeInfo.getSeqNo());
            params.put("vcode", vCodeInfo.getVcode());

            vcodeFeignClient.verifyCode(params);
        }

        return tradeOrderFeignClient.tradeSubmit(tradeSubmitInfo.getTradeSubmitInfo());
    }

    public TradeResultResp tradeResult(TradeResultReq req) {
        return tradeOrderFeignClient.tradeResult(req);
    }

    public RefundSubmitResp refundSubmit(RefundSubmitReq req) {
        List<String> uidList = configs.getEnjoyPayStoreRefundUidList();
        if (uidList.contains(req.getUid())){
            req.setBizSerial(UUID.randomUUID().toString());
        }
        return tradeOrderFeignClient.refundSubmit(req);
    }

    public RefundResultResp refundResult(RefundResultReq req) {
        return tradeOrderFeignClient.refundResult(req);
    }

    public PreLoanInfoResp queryPreLoanInfo(String uid){
        return JSON.parseObject(JSON.toJSONString(lendEngineRouteFeignClient.queryPreLoanInfo(uid)), PreLoanInfoResp.class);
    }

    /**
     * 获取借款操作日志记录列表
     *
     * @param req 请求参数
     * @return 借款操作日志记录列表
     */
    public List<LendOperationRecordResp> loanOperationQuery(LendOperationRecordReq req) {
        String uid = req.getUid();
        String loanLifeToken = req.getLoanLifeToken();
        String orderNo = req.getOrderNo();
        Long startTime = req.getStartTime();
        Long endTime = req.getEndTime();
        boolean uidNotEmpty = StringUtil.isNotEmpty(uid);
        boolean loanLifeTokenNotEmpty = StringUtil.isNotEmpty(loanLifeToken);
        boolean orderNoEmpty = StringUtil.isNotEmpty(orderNo);
        boolean dayNotEmpty = null != startTime && null != endTime;
        // 参数校验
        checkParam(uidNotEmpty,loanLifeTokenNotEmpty,orderNoEmpty,dayNotEmpty);
        //时间范围为15天以内
        checkDiffDay(startTime,endTime,dayNotEmpty);
        // 初始化返回
        List<LendOperationRecordResp> result = Lists.newArrayList();

        //有订单号+UID
        if (BooleanUtils.isTrue(uidNotEmpty) && BooleanUtils.isTrue(orderNoEmpty)){
            return dealUidAndOrderNoScene(result,uid,orderNo);
        }
        // 获取借款操作日志记录列表
        List<LendOperationRecord> operationRecordList = lendOperationRecordService.queryLendOperation(uid,loanLifeToken,startTime,endTime);
       return buildLendOperationRecordResp(operationRecordList,result);
    }


    /**
     * 参数校验
     *
     * @param uidNotEmpty           uid是否为空
     * @param loanLifeTokenNotEmpty 借款生命周期是否为空
     * @param orderNoEmpty       订单号是否为空
     * @param dayNotEmpty           日期限制是否为空
     */
    private void checkParam(boolean uidNotEmpty, boolean loanLifeTokenNotEmpty, boolean orderNoEmpty, boolean dayNotEmpty) {
        // 只传uid
        if (BooleanUtils.isTrue(uidNotEmpty)
                && BooleanUtils.isNotTrue(loanLifeTokenNotEmpty)
                && BooleanUtils.isNotTrue(orderNoEmpty)
                && BooleanUtils.isNotTrue(dayNotEmpty)) {
            throw new CjjClientException(LEND_OPERATION_PARAM_CHECK_ONLY_UID_ERROR_CODE,LEND_OPERATION_PARAM_CHECK_ONLY_UID_ERROR_MSG);
        }
        // 只传时间差
        if (BooleanUtils.isNotTrue(uidNotEmpty)
                && BooleanUtils.isNotTrue(loanLifeTokenNotEmpty)
                && BooleanUtils.isNotTrue(orderNoEmpty)
                && BooleanUtils.isTrue(dayNotEmpty)) {
            throw new CjjClientException(LEND_OPERATION_PARAM_CHECK_ONLY_DAY_ERROR_CODE,LEND_OPERATION_PARAM_CHECK_ONLY_DAY_ERROR_MSG);
        }
        // 只传订单号
        if (BooleanUtils.isNotTrue(uidNotEmpty)
                && BooleanUtils.isNotTrue(loanLifeTokenNotEmpty)
                && BooleanUtils.isTrue(orderNoEmpty)
                && BooleanUtils.isNotTrue(dayNotEmpty)) {
            throw new CjjClientException(LEND_OPERATION_PARAM_CHECK_ONLY_ORDER_NO_ERROR_CODE,LEND_OPERATION_PARAM_CHECK_ONLY_ORDER_NO_ERROR_MSG);
        }
        // 订单号 + 时间差
        if (BooleanUtils.isNotTrue(uidNotEmpty)
                && BooleanUtils.isNotTrue(loanLifeTokenNotEmpty)
                && BooleanUtils.isTrue(orderNoEmpty)
                && BooleanUtils.isTrue(dayNotEmpty)){
            throw new CjjClientException(LEND_OPERATION_PARAM_CHECK_ONLY_ORDER_NO_TIME_ERROR_CODE,LEND_OPERATION_PARAM_CHECK_ONLY_ORDER_NO_TIME_ERROR_MSG);
        }
    }

    /**
     * 校验时间范围 15天
     *
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @param dayNotEmpty 日期限制是否为空
     */
    private void checkDiffDay(Long startTime, Long endTime, boolean dayNotEmpty) {
        if (BooleanUtils.isNotTrue(dayNotEmpty)) {
            return;
        }
        if (endTime < startTime){
            throw new CjjClientException(LEND_OPERATION_PARAM_CHECK_TIME_SEQUENCE_ERROR_CODE,LEND_OPERATION_PARAM_CHECK_TIME_SEQUENCE_ERROR_MSG);
        }
        int getDiffDays =  (int) ((endTime - startTime) / (1000 * 60 * 60 * 24));
        if (getDiffDays > 15){
            throw new CjjClientException(LEND_OPERATION_PARAM_CHECK_TIME_DIFF_ERROR_CODE,LEND_OPERATION_PARAM_CHECK_TIME_DIFF_ERROR_MSG);
        }
    }




    /**
     * 处理UID + 订单号组合查询场景
     *
     * @param result 返回
     * @param uid    用户编码
     * @param orderNo    订单号
     * @return 借款操作日志记录列表
     */
    private List<LendOperationRecordResp> dealUidAndOrderNoScene(List<LendOperationRecordResp> result,String uid,String orderNo){
        QueryOrderInfoReq orderInfoReq = QueryOrderInfoReq.builder().uid(uid).orderNos(Lists.newArrayList(orderNo)).build();
        QueryOrderInfoResp orderInfoResp = lendViewFeignClient.orderInfoQuery(orderInfoReq);
        if (null!= orderInfoResp && CollectionUtils.isNotEmpty(orderInfoResp.getOrderInfoBos())){
            //轮询资方构建
            List<LendOperationRecordBank> lendOperationRecordBankList = buildLendRecordList(orderNo);
            OrderInfoBo orderInfoBo = orderInfoResp.getOrderInfoBos().get(0);
            LendOperationRecordResp.OrderNoInfo orderNoInfo = new LendOperationRecordResp.OrderNoInfo();
            orderNoInfo.setOrderNo(orderInfoBo.getOrderNo());
            orderNoInfo.setLoanAssetBank(orderInfoBo.getAssetBank());
            orderNoInfo.setLoanAssetProductId(orderInfoBo.getAssetProductId());
            orderNoInfo.setApplyLendAmount(orderInfoBo.getLendAmount());
            orderNoInfo.setRealLendStatus(orderInfoBo.getLendStatus());
            orderNoInfo.setOperationRecordBankList(lendOperationRecordBankList);
            // 预借款判断
            if (LendTypeEnum.isHeavyPreLoan(orderInfoBo.getLendType())){
                throw new CjjClientException(LEND_OPERATION_PROCESS_CHECK_PRE_LOAN_ERROR_CODE,END_OPERATION_PROCESS_CHECK_PRE_LOAN_ERROR_MSG);
            }
            List<LendOperationRecord> operationRecordList = lendOperationRecordService.queryLendOperation(uid,orderInfoBo.getParentBizSerial(),null,null);
            if (CollectionUtils.isNotEmpty(operationRecordList)){
                LendOperationRecordResp resp = modelMapper.map(operationRecordList.get(0),LendOperationRecordResp.class);
                resp.setCreatedAtStr(DateUtil.convert2Str(operationRecordList.get(0).getCreatedAt(),DateUtil.ALL_2));
                resp.setUpdatedAtStr(DateUtil.convert2Str(operationRecordList.get(0).getUpdatedAt(),DateUtil.ALL_2));
                resp.setOrderNoInfo(orderNoInfo);
                result.add(resp);
                return result;
            }
            result.add(LendOperationRecordResp.builder().orderNoInfo(orderNoInfo).build());
            return result;
        }
        return result;
    }

    /**
     * 构建借款操作日志返回
     *
     * @param operationRecordList 借款操作日志列表
     * @param result              返回
     * @return 借款操作日志记录列表
     */
    private List<LendOperationRecordResp> buildLendOperationRecordResp(List<LendOperationRecord> operationRecordList,List<LendOperationRecordResp> result){
        if (CollectionUtils.isEmpty(operationRecordList)){
            return null;
        }
        //组装借款操作日志
        for (LendOperationRecord record : operationRecordList){
            LendOperationRecordResp resp = modelMapper.map(record,LendOperationRecordResp.class);
            buildDateStr(resp, record);
            result.add(resp);
        }
        //获取走到第四步的loanLifeToken集合
        List<String> loanLifeTokenList = result.stream().filter(x-> null != x.getSureStepFrequency()).map(LendOperationRecordResp::getLoanLifeToken).collect(Collectors.toList());
        String lendResultParam;
        List<GetLendResultResp> getLendResultRespList = null;
        if (CollectionUtils.isNotEmpty(loanLifeTokenList)){
            lendResultParam = String.join(",",loanLifeTokenList);
            Map<String,String> param = Maps.newHashMap();
            param.put("bizSerialList", lendResultParam);
            getLendResultRespList = lendFeignClient.getLendResultList(param);
        }
        //组装订单信息
        buildOrderInfo(result, getLendResultRespList);
        return result;
    }

    /**
     * 获取轮询资方信息
     *
     * @param orderNo       订单号
     * @return 轮询资方信息列表
     */
    private List<LendOperationRecordBank> buildLendRecordList(String orderNo){
        QueryLendRecordReq recordReq = QueryLendRecordReq.builder().orderNo(orderNo).build();
        List<LendRecordResp> lendRecordRespList = lendViewFeignClient.lendRecordQuery(recordReq);
        List<LendOperationRecordBank> recordBankList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(lendRecordRespList)){
            lendRecordRespList.forEach(x->{
                LendOperationRecordBank recordBank = LendOperationRecordBank.builder()
                        .assetBank(x.getAssetBank())
                        .assetProductId(x.getAssetProductId())
                        .lendStatus(x.getLendStatus())
                        .createdAtStr(DateUtil.convert2Str(x.getCreatedAt(),DateUtil.ALL_2))
                        .updatedAtStr(DateUtil.convert2Str(x.getUpdatedAt(),DateUtil.ALL_2))
                        .bizType(x.getBizType())
                        .bizSerial(x.getBizSerial())
                        .orderNo(x.getOrderNo())
                        .build();
                recordBankList.add(recordBank);
            });
        }
        return recordBankList;
    }

    /**
     * 构建时间相关信息
     *
     * @param resp 对外返回
     * @param record 数据集
     */
    private void buildDateStr(LendOperationRecordResp resp,LendOperationRecord record){
        resp.setCreatedAtStr(DateUtil.convert2Str(record.getCreatedAt(),DateUtil.ALL_2));
        resp.setUpdatedAtStr(DateUtil.convert2Str(record.getUpdatedAt(),DateUtil.ALL_2));
        resp.setTryStepCurrentDateStr(DateUtil.convert2StrNotCheckNull(record.getTryStepCurrentDate(),DateUtil.ALL_2));
        resp.setSchemeStepCurrentDateStr(DateUtil.convert2StrNotCheckNull(record.getSchemeStepCurrentDate(),DateUtil.ALL_2));
        resp.setSubmitStepCurrentDateStr(DateUtil.convert2StrNotCheckNull(record.getSubmitStepCurrentDate(),DateUtil.ALL_2));
        resp.setVcodeStepCurrentDateStr(DateUtil.convert2StrNotCheckNull(record.getVcodeStepCurrentDate(),DateUtil.ALL_2));
        resp.setSecurityStepCurrentDateStr(DateUtil.convert2StrNotCheckNull(record.getSecurityStepCurrentDate(),DateUtil.ALL_2));
        resp.setSureStepCurrentDateStr(DateUtil.convert2StrNotCheckNull(record.getSureStepCurrentDate(),DateUtil.ALL_2));
    }

    /**
     * 构建订单信息
     *
     * @param result 数据集
     * @param getLendResultRespList LE订单相关信息
     */
    public void buildOrderInfo(List<LendOperationRecordResp> result, List<GetLendResultResp> getLendResultRespList){
        for (LendOperationRecordResp resp : result){
            //存在第四步数据
            if (null != resp.getSureStepFrequency()){
                GetLendResultResp lendResultResp = null;
                if(CollectionUtils.isNotEmpty(getLendResultRespList)){
                    lendResultResp = getLendResultRespList.stream().filter(x -> resp.getLoanLifeToken().equals(x.getBizSerial())).findFirst().orElse(null);
                }
                if (null == lendResultResp){
                    continue;
                }
                //获取轮询资方信息
                List<LendOperationRecordBank> lendOperationRecordBankList = buildLendRecordList(lendResultResp.getOrderNo());
                LendOperationRecordResp.OrderNoInfo orderNoInfo = new LendOperationRecordResp.OrderNoInfo();
                orderNoInfo.setOrderNo(lendResultResp.getOrderNo());
                orderNoInfo.setLoanAssetBank(lendResultResp.getAssetBank());
                orderNoInfo.setLoanAssetProductId(lendResultResp.getAssetProductId());
                orderNoInfo.setApplyLendAmount(lendResultResp.getApplyLendAmount());
                orderNoInfo.setRealLendStatus(lendResultResp.getRealLendStatus());
                orderNoInfo.setStatusDesc(lendResultResp.getStatusDesc());
                orderNoInfo.setOperationRecordBankList(lendOperationRecordBankList);
                resp.setOrderNoInfo(orderNoInfo);
            }
        }
    }
}
