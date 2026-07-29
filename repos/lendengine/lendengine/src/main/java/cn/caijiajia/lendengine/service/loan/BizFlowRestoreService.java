package cn.caijiajia.lendengine.service.loan;

import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.bo.BizFlowRestoreInfo;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.TransResult;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.constant.BizTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.mq.LendResultMsg;
import cn.caijiajia.lendengine.common.req.ApplyLendReq;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.util.DateUtil;
import cn.caijiajia.lendengine.constant.*;
import cn.caijiajia.lendengine.lendapply.LendApplyProxyCommitService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.BfLendApplyDataAssembleHeavyAssetModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.BfLendApplySuccessCompleteModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base.BfLendApplyBaseDoLendResultModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.terminate.BfLendApplyLendResourceCancelModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.terminate.BfLendApplyRecordMakeFailureModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.adapter.TransLogMsgAdapter;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderConfirmService;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto.StageOrderBfAdaptInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.StageOrderAdaptInfoGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lend.bo.LendInput;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.LeBizTypeTagUtils;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Slf4j
@Service
public class BizFlowRestoreService {

    private final static String FAIL_REASON = "bizFlow异常修复";
    private final static String DEAL_TYPE_FLASH_PAY_LOAN_AUDIT = "flashPayLoanAudit";
    private final static String DEAL_TYPE_HEAVY_NO_FUND_NO_RECORD_TO_FAIL = "heavyNoFundNoRecordToFail";
    private final static String DEAL_TYPE_HEAVY_NO_FUND_HAVE_RECORD_TO_FAIL = "heavyNoFundHaveRecordToFail";
    @Autowired
    protected BizFlowBizPojoGetter bizFlowBizPojoGetter;
    @Autowired
    protected LendApplyProxyRepository lendApplyProxyRepository;
    @Autowired
    private CreditAccountClient creditAccountClient;
    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;
    @Autowired
    private LoanCoreStageOrderConfirmService orderConfirmService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private BfLendApplyBaseDoLendResultModule baseDoLendResultModule;
    @Autowired
    private LoanCoreService loanCoreService;
    @Autowired
    private LendApplyProxyCommitService lendApplyProxyCommitService;
    @Autowired
    private LoanCoreStageOrderConfirmService loanCoreStageOrderConfirmService;
    @Autowired
    private BfLendApplyDataAssembleHeavyAssetModule bfLendApplyDataAssembleHeavyAssetModule;
    @Autowired
    private BfLendApplySuccessCompleteModule bfLendApplySuccessCompleteModule;
    @Autowired
    private FacadeLendApplyRepository facadeLendApplyRepository;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private LendengineProducer lendengineProducer;
    @Autowired
    private TransLogMsgAdapter transLogMsgAdapter;
    @Autowired
    private LoanMapService loanMapService;
    @Autowired
    private IEsignService esignService;
    @Autowired
    private BfLendApplyLendResourceCancelModule bfLendApplyLendResourceCancelModule;
    @Autowired
    private ILendRecordService lendRecordService;
    @Autowired
    private BfLendApplyRecordMakeFailureModule bfLendApplyRecordMakeFailureModule;
    @Autowired
    private LoanService loanService;

    public void loanAuditRestore(BizFlowRestoreInfo restoreInfo) {
        // 闪付流程卡在贷中审核的，交易必定失败，直接按失败处理， 且t_lend_record 无 applyBo 记录
        if (DEAL_TYPE_FLASH_PAY_LOAN_AUDIT.equals(restoreInfo.getDealType())) {
            ApplyLendReq req = restoreInfo.getApplyLendReq();
            LendInput input = LendInput.builder()
                    .bizSerial(req.getBizSerial())
                    .assetBank(null)
                    .assetProductId(null)
                    .lendAmount(req.getLendAmount())
                    .uid(req.getUid())
                    .bizType(BizTypeCode.valueOf(req.getBizType()))
                    .lendSource(LendSourceService.transferToAlias(LendSourceService.forName(req.getLendSource())))
                    .repayCardId(req.getRepayCardId())
                    .product(req.getProduct())
                    .stage(req.getStage())
                    .merchantNo(req.getMerchantNo())
                    .extField(req.getExtField())
                    .requestSource(req.getRequestSource())
                    .couponId(req.getCouponId())
                    .productCd(req.getProductCd())
                    .build();
            //flash_pay场景
            if (input.getStage() == null) {
                input.setStage(loanService.queryEnjoyPayCanUseStage(input));
            }
            input.setBizTypeTag(LeBizTypeTagUtils.fixBizTypeTag(input.getBizTypeTag()));
            LendApplyCommitInput lendApplyCommitInput = lendApplyProxyCommitService.buildLendApplyCommitInput(input);
            flashPayRestoreLoanAudit(lendApplyCommitInput);
            return;
        }
        LendConfirmReq req = restoreInfo.getReq();
        LendInput lendInput = lendApplyProxyCommitService.buildLendConfirmInput(req);
        LendApplyCommitInput input = lendApplyProxyCommitService.buildLendApplyCommitInput(lendInput);


        // 重资产借款申请，资金未入账，无record表记录，需要置为失败
        if (DEAL_TYPE_HEAVY_NO_FUND_NO_RECORD_TO_FAIL.equals(restoreInfo.getDealType())) {
            heavyRestoreAgreement(restoreInfo);
            return;
        }

        // 重资产借款申请，资金未入账，有record表记录，需要置为失败
        if (DEAL_TYPE_HEAVY_NO_FUND_HAVE_RECORD_TO_FAIL.equals(restoreInfo.getDealType())) {
            heavyNoFundToFail(restoreInfo);
            return;
        }
    }

    // 重资产借款申请，资金未入账，无record表记录，需要置为失败
    private void heavyRestoreAgreement(BizFlowRestoreInfo restoreInfo) {
        LendConfirmReq req = restoreInfo.getReq();
        LendInput lendInput = lendApplyProxyCommitService.buildLendConfirmInput(req);
        LendApplyCommitInput input = lendApplyProxyCommitService.buildLendApplyCommitInput(lendInput);

        LendApply lendApply = facadeLendApplyRepository.getLendApply(input.getBizSerial(), true);
        lendApply.setApplyStatus(LendApplyStatus.lendFailed);
        // 构建applyBo
        LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setLendApplyNo(lendApply.getLendApplyNo());
        lendApplyBo.fetchAccount().setDeductLimitSerial(input.getBizSerial());
        lendApplyBo.setParentBizSerial(lendApply.getParentBizSerial());
        lendApplyBo.setStageOrderNo(lendApply.getOrderNo());
        lendApplyBo.setLendSource(lendApply.getSource());
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        lendRecordDataBo.setBank(lendApply.getAssetBank());
        lendRecordDataBo.setAssetId(lendApply.getAssetProductId());
        lendRecordDataBo.setBizSerial(lendApply.getBizSerial());
        lendApplyBo.fetchAccount().setBizType(lendApply.getBizType());
        lendApplyBo.fetchTime().setApplyTime(lendApply.getApplyTime());

        // 借款资源 cancel（额度,优惠券）
        bfLendApplyLendResourceCancelModule.cancelAccountLimit(lendApplyBo, input);
        bfLendApplyLendResourceCancelModule.cancelCoupon(input, lendApplyBo);
        // 第二步：借款订单cancel
        loanCoreService.simpleCancelOrderV2(input.getBizSerial(), false,
                BizFlowFieldGetter.lendAmount(input, lendApplyBo), null);
        // 借款记录置为失败
        LendRecord lendRecord = lendApplyProxyRepository.fetchLendRecordByLendApply(lendApply).orElse(null);
        if (lendRecord != null) {
            lendRecord.setLendStatus(LendStatus.lendFailed);
            lendRecord.setLendSnapshot(LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        }
        facadeLendApplyRepository.updateLendApply(lendApply.getBizSerial(), lendApply.getApplyStatus(), FAIL_REASON);
        if (lendRecord != null) {
            facadeLendApplyRepository.updateLendRecord(lendRecord.getBizSerial(), lendRecord.getLendStatus(), FAIL_REASON, lendRecord.getLendSnapshot());
        }

        /*lendApplyBo.fetchAccount().setPreAvailableLimit();
        lendApplyBo.fetchTime().setLendAuditOvertime();
        lendApplyBo.fetchTime().setDoLendTime();
        lendApplyBo.fetchAmount().setApplyPrincipal();
        lendApplyBo.fetchAmount().setReducePrincipal();
        lendApplyBo.fetchLoanAudit().setLoanAuditStatus()*/
        // 发送失败消息
        LendResultMsg lendResultMsg = bfLendApplyRecordMakeFailureModule.buildFailLendResultMsg(input, lendApplyBo, false, "bizFlow异常修复");
        CardBo lendCard = null;
        try {
            lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("获取放款卡信息失败", input));
        }
        lendengineProducer.sendLendResultMsg(lendResultMsg);
        lendApplyBo.fetchAccount().setBizType(lendApply.getBizType());
        transLogMsgAdapter.sendTransLogMsg(input, lendApplyBo, lendCard, TransStatusType.LEND_FAILED);
    }


    // 重资产借款申请，资金未入账，有record表记录，需要置为失败 CH202410281139304
    private void heavyNoFundToFail(BizFlowRestoreInfo restoreInfo) {
        LendConfirmReq req = restoreInfo.getReq();
        LendRecord record = lendRecordService.getByBizSerial(req.getBizSerial(), true);
        // 初始化 lendApplyBo 仅支持单笔正常放款，轮询不支持
        LendApplyBo lendApplyBo = JSON.parseObject(record.getLendSnapshot(), LendApplyBo.class);
        // 参数转换
        LendInput lendInput = lendApplyProxyCommitService.buildLendConfirmInput(req);
        LendApplyCommitInput input = lendApplyProxyCommitService.buildLendApplyCommitInput(lendInput);
        // 借款资源 cancel（额度,优惠券）
        bfLendApplyLendResourceCancelModule.cancelAccountLimit(lendApplyBo, input);
        bfLendApplyLendResourceCancelModule.cancelCoupon(input, lendApplyBo);
        // 第二步：借款订单cancel
        loanCoreService.simpleCancelOrderV2(input.getBizSerial(), false,
                BizFlowFieldGetter.lendAmount(input, lendApplyBo), null);
        // 借款记录置为失败
        LendApply lendApply = facadeLendApplyRepository.getLendApply(input.getBizSerial(), true);
        lendApply.setApplyStatus(LendApplyStatus.lendFailed);
        LendRecord lendRecord = lendApplyProxyRepository.fetchLendRecordByLendApply(lendApply).orElse(null);
        if (lendRecord != null) {
            lendRecord.setLendStatus(LendStatus.lendFailed);
            lendRecord.setLendSnapshot(LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        }
        facadeLendApplyRepository.updateLendApply(lendApply.getBizSerial(), lendApply.getApplyStatus(), FAIL_REASON);
        if (lendRecord != null) {
            facadeLendApplyRepository.updateLendRecord(lendRecord.getBizSerial(), lendRecord.getLendStatus(), FAIL_REASON, lendRecord.getLendSnapshot());
        }
        // 发送失败消息
        bfLendApplyRecordMakeFailureModule.sendMsg(input, lendApplyBo, false);
    }


    private void flashPayRestoreLoanAudit(LendApplyCommitInput input) {
        // 第一步：借款资源cancel
        LendApplyBo lendApplyBo = new LendApplyBo();
        bfLendApplyLendResourceCancelModule.cancelAccountLimit(lendApplyBo, input);
        bfLendApplyLendResourceCancelModule.cancelCoupon(input, lendApplyBo);

        // 第二步：借款订单cancel
        loanCoreService.simpleCancelOrderV2(input.getBizSerial(), false,
                BizFlowFieldGetter.lendAmount(input, lendApplyBo), null);

        // 借款记录置为失败
        LendApply lendApply = facadeLendApplyRepository.getLendApply(input.getBizSerial(), true);
        lendApply.setApplyStatus(LendApplyStatus.lendFailed);
        LendRecord lendRecord = lendApplyProxyRepository.fetchLendRecordByLendApply(lendApply).orElse(null);
        if (lendRecord != null) {
            lendRecord.setLendStatus(LendStatus.lendFailed);
            lendRecord.setLendSnapshot(LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        }
        facadeLendApplyRepository.updateLendApply(lendApply.getBizSerial(), lendApply.getApplyStatus(), FAIL_REASON);
        if (lendRecord != null) {
            facadeLendApplyRepository.updateLendRecord(lendRecord.getBizSerial(), lendRecord.getLendStatus(), FAIL_REASON, lendRecord.getLendSnapshot());
        }
        // 发生失败消息
        LendResultMsg lendResultMsg = LendResultMsg.builder()
                .lendResultTime(lendApply.getApplyTime()).orderType(OrderTypeEnum.NORMAL.name())
                .orderNo(lendApply.getOrderNo()).firstOrderNo(lendApply.getOrderNo()).applyTime(lendApply.getApplyTime())
                .lendStatus(LendStatusCode.lendFailed).assetType(UserAccTypeCode.HEAVY_ASSET.name())
                .auditedOvertime(false).failedReason(FAIL_REASON).submitBizSerial(lendApply.getBizSerial())
                .lendSource("STAGESTORE").uid(input.getUid()).lendTime(lendApply.getApplyTime())
                .bizType(BizTypeEnum.FLASH_PAY.name()).flashPayGoodsName("商品1")
                .lendAmount(input.getLendAmount()).lendAmountByYuan(LEUtils.toYuanV2(input.getLendAmount()).toString())
                .flashPayTradeTime(DateUtil.convert2Str(lendApply.getApplyTime(), "yyyy-MM-dd HH:mm:ss"))
                .flashPayBankName("百信银行").lendType(LendTypeCode.LOAN.name()).build();

        CardBo lendCard = null;
        try {
            lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("获取放款卡信息失败", input));
        }
        lendengineProducer.sendLendResultMsg(lendResultMsg);
        lendApplyBo.fetchAccount().setBizType(BizTypeCode.FLASH_PAY);
        transLogMsgAdapter.sendTransLogMsg(input, lendApplyBo, lendCard, TransStatusType.LEND_FAILED);
    }


    public void cancelLimit(BizFlowRestoreInfo restoreInfo) {
        LendConfirmReq req = restoreInfo.getReq();
        LendRecord record = lendRecordService.getByBizSerial(req.getBizSerial(), true);
        if (record == null || StringUtils.isBlank(record.getLendSnapshot())) {
            log.error("cancelLimit record.getLendSnapshot is null");
            return;
        }
        LendInput lendInput = lendApplyProxyCommitService.buildLendConfirmInput(req);
        LendApplyCommitInput input = lendApplyProxyCommitService.buildLendApplyCommitInput(lendInput);
        LendApplyBo lendApplyBo = JSON.parseObject(record.getLendSnapshot(), LendApplyBo.class);
        bfLendApplyLendResourceCancelModule.cancelAccountLimit(lendApplyBo, input);
    }


    public void cancelCoupon(BizFlowRestoreInfo restoreInfo) {
        LendConfirmReq req = restoreInfo.getReq();
        LendRecord record = lendRecordService.getByBizSerial(req.getBizSerial(), true);
        if (record == null || StringUtils.isBlank(record.getLendSnapshot())) {
            log.error("cancelCoupon record.getLendSnapshot is null");
            return;
        }
        LendInput lendInput = lendApplyProxyCommitService.buildLendConfirmInput(req);
        LendApplyCommitInput input = lendApplyProxyCommitService.buildLendApplyCommitInput(lendInput);
        LendApplyBo lendApplyBo = JSON.parseObject(record.getLendSnapshot(), LendApplyBo.class);
        bfLendApplyLendResourceCancelModule.cancelCoupon(input, lendApplyBo);
    }


    //  仅支持重资产，一次性成功的场景
    public void restore(BizFlowRestoreInfo restoreInfo) {

        log.info("restore 开始");
        LendConfirmReq req = restoreInfo.getReq();
        String bizSerial = req.getBizSerial();
        LendRecord record = lendRecordService.getByBizSerial(restoreInfo.getLendRecordSerial(), true);
        if (record == null || StringUtils.isBlank(record.getLendSnapshot())) {
            log.error("restore record.getLendSnapshot is null");
            return;
        }
        // 初始化 lendApplyBo 仅支持单笔正常放款，轮询不支持
        LendApplyBo lendApplyBo = JSON.parseObject(record.getLendSnapshot(), LendApplyBo.class);
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();


        String lendRecordBizSerial = lendRecordDataBo.getBizSerial();
        String bank = lendRecordDataBo.getBank();
        String assetId = lendRecordDataBo.getAssetId();
        String orderNo = lendApplyBo.getStageOrderNo();
        String lendCardId = lendRecordDataBo.getLendCardId();


        // 参数转换
        String uid = req.getUid();
        LendInput lendInput = lendApplyProxyCommitService.buildLendConfirmInput(req);
        LendApplyCommitInput input = lendApplyProxyCommitService.buildLendApplyCommitInput(lendInput);
        String couponId = input.getCouponId();


        String fundLendMode = input.getFundLendMode();
        if (StringUtils.isBlank(fundLendMode)) {
            fundLendMode = fundConfigService.buildDefaultFundLendMode(bank, assetId);
            input.setFundLendMode(fundLendMode);
            lendApplyBo.setFundLendMode(fundLendMode);
        }
        lendApplyBo.setLendResultReason("放款成功");


        // 加工 account
        bfLendApplyDataAssembleHeavyAssetModule.assembleAccount(lendApplyBo.fetchAccount(), input);


        // 模拟调用放款回调结果
        LendApplyBo.LendRecordDataBo.DockingResult dockingResult = queryDockingResult(lendRecordBizSerial, orderNo, uid, bank);
        lendRecordDataBo.setDockingResult(dockingResult);


        // 额度确认
        creditAccountClient.deductAvailableLimitConfirm(bizSerial, input.getUid());

        // 放款入账参数准备
        NewConfirmOrderReq orderReq = new NewConfirmOrderReq();
        // 优惠券相关
        if (StringUtils.isNotBlank(couponId)) {
            // 获取优惠券
            Coupon coupon = lendBizCacheProxyService.safetyCoupon(bizSerial, couponId, LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE);
            if (LendUtils.isTradeFullMinusCoupon(coupon.getCouponType())) {
                coupon = null;
            }
            if (null != coupon) {
                orderReq.setCoupon(orderConfirmService.buildCouponForLoanCord(coupon));
                orderReq.setCouponInput(coupon);
            }
        }
        orderReq.setOrderNo(orderNo);
        orderReq.setBank(bank);
        orderReq.setAssetId(assetId);
        orderReq.setCreationSerial(input.getBizSerial());
        orderReq.setLendCardId(lendCardId);
        orderReq.setLendFundCode(dockingResult.getLendFundCode());
        orderReq.setBankOrderInfoBo(dockingResult.getBankStageOrderBo());
        orderReq.setLendDate(dockingResult.getBizDate());
        orderReq.setOuterRiskCode(lendApplyBo.fetchLoanAudit().getApiRejectHlOwner());
        OrderInfoLCBo orderInfoLcBo = loanCoreService.queryLoanOrderV2(orderReq);
        orderInfoLcBo.setBank(orderReq.getBank());
        orderInfoLcBo.setAssetId(orderReq.getAssetId());
        // 调用试算
        loanCoreStageOrderConfirmService.lendTrailNewV2AndDoConfirm(orderReq, orderInfoLcBo, input, lendApplyBo);


        // ----------------- 借款申请流程成功完成 ------------------

        StageOrderBfAdaptInfo orderInfo = lendBizCacheProxyService.safetyStageOrderAdaptInfo(input.getBizSerial(), StageOrderAdaptInfoGatherReq.builder()
                .uid(input.getUid())
                .stageOrderNo(lendApplyBo.getStageOrderNo())
                .userAccType(lendRecordDataBo.getUserAccType())
                .bank(lendRecordDataBo.getBank())
                .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE);

        bfLendApplySuccessCompleteModule.updateFeeRate(lendApplyBo, orderInfo);

        // 更新数据库
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.lent, lendApplyBo.getLendResultReason());
        facadeLendApplyRepository.updateLendRecord(lendRecordDataBo.getBizSerial(), LendStatus.lent, lendApplyBo.getLendResultReason(), LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        // 发送消息
        CardBo lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        LendResultMsg lendResultMsg = bfLendApplySuccessCompleteModule.buildLendSuccessResultMsg(input, lendApplyBo, orderInfo, null);
        lendengineProducer.sendLendResultMsg(lendResultMsg);
        transLogMsgAdapter.sendTransLogMsg(input, lendApplyBo, lendCard, TransStatusType.LEND_SUCCESS);
        // 协议生成埋点
        loanMapService.productContract(input.getUid(), input.getBizSerial(), ProductContractSceneEnum.LEND_PRODUCT.name());
        esignService.saveEsignEvent(bfLendApplySuccessCompleteModule.buildEsignEventInput(input, lendApplyBo, lendRecordDataBo));

    }


    private LendApplyBo.LendRecordDataBo.DockingResult queryDockingResult(String bizSerial, String stageOrderNo, String uid, String bank) {
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(bizSerial, uid, LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE);
        QueryTradeReq queryTradeReq = new QueryTradeReq();
        queryTradeReq.setBizSerial(bizSerial);
        queryTradeReq.setStageOrderNo(stageOrderNo);
        queryTradeReq.setAccountNo(userInfo.getCustomerNo());
        queryTradeReq.setUid(uid);
        queryTradeReq.setBank(bank);

        Map<String, Object> queryResult = bankGatewayProxyService.queryTradeStatus(queryTradeReq);
        TransResult transResult = baseDoLendResultModule.getTransResult(queryResult, null);
        // 只考虑放款成功
        if (!TransResultStatus.SUCCESS.equals(transResult.getResult())) {
            throw new CjjServerException(0001, "放款非成功，不考虑补偿");
        }


        LendApplyBo.LendRecordDataBo.DockingResult dockingResult = new LendApplyBo.LendRecordDataBo.DockingResult();
        dockingResult.setRawReason(transResult.getRawReason());
        // 获取实际放款方
        if (queryResult.containsKey("lendFundCode") && queryResult.get("lendFundCode") != null) {
            dockingResult.setLendFundCode((String) queryResult.get("lendFundCode"));
        }
        dockingResult.setBankStageOrderBo(transResult.getBankStageOrderBo());
        baseDoLendResultModule.updateBizDate(transResult, dockingResult);
        dockingResult.setEachPeriodPayable(transResult.getEachPeriodPayable());
        dockingResult.setServiceCall(transResult.getServiceCall());
        dockingResult.setInterestRate(transResult.getInterestRate());
        dockingResult.setCoopName(transResult.getCoopName());
        dockingResult.setInsuFeeRate(transResult.getInsuFeeRate());
        dockingResult.setInsuName(transResult.getInsuName());
        if (dockingResult.getBizDate() == null) {
            LELog.warn(log, null, () -> "资方放款结果响应内容有误, 缺少字段 bizDate, 修复为当前系统时间");
            dockingResult.setBizDate(Date.from(Instant.now()));
        }
        return dockingResult;
    }


}
