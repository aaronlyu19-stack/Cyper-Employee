package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.cardengine.common.resp.BindDefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbapplycollector.common.resp.feign.UserApplyInfo;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.configs.ConvenientLendFaiSwitchBo;
import cn.caijiajia.hbloandeal.bo.configs.ConvenientLendFailConfig;
import cn.caijiajia.hbloandeal.bo.constant.preloan.PreLoanStatus;
import cn.caijiajia.hbloandeal.common.bo.UserInfo;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.msg.InsureLendMsg;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LoanExtendKey;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.hbloandeal.lend.v3.ConvenientBizSceneEnum;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.PendingLendRequestService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.card.SupportSetDefaultCardService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.lend.InsureService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.mq.LendResultMsg;
import cn.caijiajia.loan.common.req.SetDefaultCardReq;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanproduct.common.constant.TransLogExtendKey;
import cn.caijiajia.loanproduct.domain.TransLogExtend;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.BindDefaultCardReq;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class LendResultMsgConsumer {

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Autowired
    private InsureService insureService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private SupportSetDefaultCardService supportSetDefaultCardService;

    @Autowired
    private LoanOrderFeignClientProxy loanFeignClient;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private BindCardFeignClient bindCardFeignClient;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private CustomerSdkSupportService customerSdk;

    public static final String HBLOANDEAL = "hbloandeal";

    /**
     * le借款结果消息
     * <p>借款成功后处理保险消息<p/>
     *
     * @param lendMsg
     */
    public void receiveLendResultMsg(@Payload LendResultMsg lendMsg) {
        try {
            if (null == lendMsg) {
                log.error(ErrorResponseConstants.RECEIVE_NULL_MSG + "method :receiveLendResultMsg");
                return;
            }
            log.info("[hbloandeal消费者]receiveLendResultMsg接收消息:{}", lendMsg.getUid());

            distributedLock.lock("LOANPRODUCT:receiveLendResultMsg:" + lendMsg.getOrderNo() + TransLogExtendKey.LEND_INSURE_KEY);

            //预借款业务
            preLoanResultMsg(lendMsg);
            //极速借款业务
            convenientLendBankRefuse(lendMsg);

            //保险业务
            if (LendStatusCode.isLent(lendMsg.getLendStatus()) && lendMsg.getExtField() != null && lendMsg.getExtField().containsKey("insureLendReq")) {
                Integer result = transLogService.getInsureByOrderNoAndKey(lendMsg.getOrderNo(), TransLogExtendKey.LEND_INSURE_KEY);
                if (result != null) {
                    log.warn("保险信息已存在,orderNo:{} , uid:{}", lendMsg.getOrderNo(), lendMsg.getUid());
                    return;
                }

                //解析保险对象
                String jsonStr = String.valueOf(lendMsg.getExtField().get("insureLendReq"));
                if (StringUtils.isNotBlank(jsonStr)) {
                    InsureLendMsg insureLendMsg = buildInsureLendMsg(lendMsg);
                    if (insureLendMsg.getInsureLendReq() == null || CollectionUtils.isEmpty(insureLendMsg.getInsureLendReq().getInsureCodeList())) {
                        return;//保险信息为空，则认为用户没有选择保险
                    }
                    insureLendMsg.getInsureLendReq().setOrderNo(insureLendMsg.getOrderNo());
                    insureService.doConfirmLendInsurance(insureLendMsg.getInsureLendReq(), lendMsg.getLendTransId());
                    insureService.doLendSuccessInsurance(insureLendMsg);
                }
            }
            //马上联合贷合作资金方与保险信息
            if (lendMsg.getExtField() != null && lendMsg.getExtField().containsKey("dockingResult")) {
                List<TransLogExtend> transLogExtends = transLogService.selectTransLogExtendByTransLogIdAndKeyWithBLOBs(lendMsg.getOrderNo(), LoanExtendKey.UNION_LOAN_DOCKING_INFO);
                if (CollectionUtils.isNotEmpty(transLogExtends)) {
                    log.warn("合作资金方保险信息已存在,orderNo:{} , uid:{}", lendMsg.getOrderNo(), lendMsg.getUid());
                    return;
                }
                Object dockingResult = lendMsg.getExtField().get("dockingResult");
                transLogService.insertTranslogExtend(lendMsg.getOrderNo(), JSONObject.toJSONString(dockingResult));
            }
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("receiveLendResultMsg error:" + JSONObject.toJSONString(lendMsg), e);
            }
            throw e;
        } finally {
            distributedLock.unlock("LOANPRODUCT:receiveLendResultMsg:" + lendMsg.getOrderNo() + TransLogExtendKey.LEND_INSURE_KEY);
        }
    }

    private InsureLendMsg buildInsureLendMsg(LendResultMsg lendResultMsg) {
        UserApplyInfo userApplyInfo = applyCollectorFeignClient.getUserApplyInfo(lendResultMsg.getUid());
        UserInfo userInfo = new UserInfo();
        modelMapper.map(userApplyInfo, userInfo);
        return InsureLendMsg.builder()
                .assetBank(lendResultMsg.getAssetBank())
                .insureLendReq(JSONObject.parseObject(lendResultMsg.getExtField().get("insureLendReq") + "", InsureLendReq.class))
                .lendAmount(lendResultMsg.getLendAmount())
                .orderNo(lendResultMsg.getOrderNo())
                .stage(lendResultMsg.getStage())
                .userInfo(userInfo)
                .build();
    }

    /**
     * 监听LE的借款消息，处理借现金，大额贷等同卡进出业务的设置默认卡的逻辑
     *
     * @param lendMsg 借款结果消息
     */
    public void setDefaultCardAfterLent(@Payload LendResultMsg lendMsg) throws Exception {
        String requestId = UUID.randomUUID().toString();
        ParameterThreadLocal.setRequestId(requestId);
        log.debug("LE 消息设置默认卡,r_i:{},lendMsg:{}", ParameterThreadLocal.getRequestId(), JSON.toJSONString(lendMsg));
        String lockKey = "LOANPRODUCT:setDefaultCardAfterLent:" + lendMsg.getOrderNo();
        String uid = lendMsg.getUid();

        try {
            distributedLock.lock(lockKey);
            //判断借款状态为"已放款"再继续设置默认卡
            if (StringUtils.equals(lendMsg.getMsgSender(), "lendengine") && LendStatusCode.isLent(lendMsg.getLendStatus())) {
                //判断资方是否支持设置默认卡
                if (supportSetDefaultCardService.isSupportSetDefaultCard(lendMsg.getAssetBank(), lendMsg.getAssetProductId())) {
                    //设置资方默认卡
                    setDockingDefaultCard(lendMsg, uid);
                } else {
                    //设置还呗默认卡
                    setHbDefaultCard(lendMsg, uid);
                }
            }
        } catch (Exception e) {
            doException(lendMsg, e);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 异常处理
     *
     * @param lendMsg 借款成功消息
     * @param e 异常信息
     *
     */
    private void doException(LendResultMsg lendMsg, Exception e) throws Exception {
        if (configs.getDefaultCardAfterLentOnErrorConfig().contains(lendMsg.getAssetBank())) {
            log.warn("资方暂不支持静默设置默认储蓄卡，数据：{}", JSONObject.toJSONString(lendMsg), e);
        } else {
            log.error("设置默认储蓄卡异常: {}", JSONObject.toJSONString(lendMsg), e);
        }
    }

    /**
     * 设置资方默认卡
     *
     * @param lendMsg 借款成功消息
     * @param uid 用户uid
     *
     */
    private void setDockingDefaultCard(LendResultMsg lendMsg, String uid) throws Exception {
        // 业务类型为现金贷、大额贷、体验金,可继续设置默认卡
        boolean bizTypeCheck = BizTypeCode.isCash(lendMsg.getBizType()) || BizTypeCode.isHugeLoan(lendMsg.getBizType()) || BizTypeCode.isTrialFund(lendMsg.getBizType());
        if (bizTypeCheck) {
            /**
             * 下列资方静默设置默认卡时发生错误需要忽略的资金方
             * [
             *   "MSXF",
             *   "SSJ",
             *   "SNCFC",
             *   "JXD_LIGHT",
             *   "MUCFC",
             *   "MIBANK"
             * ]
             */
            if (configs.getDefaultCardAfterLentOnErrorConfig().contains(lendMsg.getAssetBank())) {
                log.warn("资方暂不支持静默设置默认储蓄卡，数据：" + JSONObject.toJSONString(lendMsg), lendMsg.getAssetBank());
                return;
            }
            //内部调用docking或paymentengine设置默认卡
            lpFunctions.setDefaultCard(uid, lendMsg.getAssetProductId(), lendMsg.getAssetBank(), lendMsg.getLendCardId());
        }
    }

    /**
     * 设置还呗默认卡
     *
     * @param lendMsg 借款成功消息
     * @param uid 用户uid
     *
     */
    private void setHbDefaultCard(LendResultMsg lendMsg, String uid) {
        CardWrapper card = getCardWrapper(lendMsg, uid);
        if (card != null && card.getCard() != null && CardType.DEBIT.equals(card.getCard().getCardType())) {
            ParameterThreadLocal.setUid(uid);
            BindDefaultDebitCardReq bindDefaultDebitCardReq = BindDefaultDebitCardReq.builder().cardId(card.getCard().getCardId()).build();
            bindDefaultDebitCardReq.setUid(uid);
            bindDefaultDebitCardReq.setRequestSource(HBLOANDEAL);
            //paymentengine中有策略判断是否设置还呗默认卡
            BindDefaultDebitCardResp bindDefaultDebitCardResp = signDebitCardFeignClient.bindDefaultDebitCard(bindDefaultDebitCardReq);
            log.debug("LE 消息设置默认卡,r_i:{},bindDefaultDebitCardResp:{}", ParameterThreadLocal.getRequestId(), JSON.toJSONString(bindDefaultDebitCardResp));
        }
    }

    /**
     * 获取卡信息
     *
     * @param lendMsg 借款成功消息
     * @param uid 用户uid
     *
     */
    private CardWrapper getCardWrapper(LendResultMsg lendMsg, String uid) {
        CardWrapper card = null;
        //存在还款卡时校验业务类型:余额代偿、体验金
        boolean repayCardBizTypeCheck = BizTypeCode.isBalanceTransfer(lendMsg.getBizType()) || BizTypeCode.isTrialFund(lendMsg.getBizType());
        //存在借款卡时校验业务类型：余额代偿、现金贷、大额贷、小微贷、体验金
        boolean lendCardBizTypeCheck = (BizTypeCode.isBalanceTransfer(lendMsg.getBizType())
                || BizTypeCode.isCash(lendMsg.getBizType())
                || BizTypeCode.isHugeLoan(lendMsg.getBizType())
                || BizTypeCode.isBusinessLoan(lendMsg.getBizType())
                || BizTypeCode.isTrialFund(lendMsg.getBizType()));
        if (repayCardBizTypeCheck && StringUtils.isNotEmpty(lendMsg.getRepayCardId())) {
            //代偿 客户中心sdk迁移
            card = customerSdk.getCard(uid, lendMsg.getRepayCardId());
        } else if (lendCardBizTypeCheck && StringUtils.isNotEmpty(lendMsg.getLendCardId())) {
            //其他业务类型（包含代偿只支持储蓄卡） 客户中心sdk迁移
            card = customerSdk.getCard(uid, lendMsg.getLendCardId());
        }
        return card;
    }


    /**
     * 预借款结果消息处理
     *
     * @param lendMsg
     */
    private void preLoanResultMsg(LendResultMsg lendMsg) {
        if (BooleanUtils.isNotTrue(LendTypeEnum.isHeavyPreLoan(lendMsg.getLendType()))){
            return;
        }
        if (null == lendMsg.getLendStatus()){
            return;
        }
        try {
            //更新预借款状态
            if (lendMsg.getExtField() != null && lendMsg.getExtField().containsKey(CommonConstants.LOAN_LIFE_TOKEN_KEY)){
                PreLoanStatus loanResult = null;
                if (LendStatusCode.isLent(lendMsg.getLendStatus())){
                    loanResult = PreLoanStatus.LEND_SUCCESS;
                }else if (LendStatusCode.isLendFailed(lendMsg.getLendStatus())|| LendStatusCode.isRejected(lendMsg.getLendStatus())){
                    loanResult = PreLoanStatus.LEND_FAILED;
                }
                String loanLifeToken = String.valueOf(lendMsg.getExtField().get(CommonConstants.LOAN_LIFE_TOKEN_KEY));
                log.info("接收LendResultMsg:uid-{},lendStatus-{}",lendMsg.getUid(),lendMsg.getLendStatus());
                // 预借款下沉灰度
                ParameterThreadLocal.setUid(lendMsg.getUid());
                pendingLendRequestService.recordConsumerPreLoanOperation(loanLifeToken,loanResult);
            }
        } catch (Exception e) {
            log.error("接收LendResultMsg更新pendingLendRequest失败" + JSON.toJSONString(lendMsg), e);
        }
    }

    /**
     * 极速借款接受借款结果消息，处理资方拒绝
     *
     * @param lendMsg
     */
    private void convenientLendBankRefuse(LendResultMsg lendMsg){
        try{
            ParameterThreadLocal.setUid(lendMsg.getUid());
            if (0 == configs.getConvenientV3GrayConfig()){
                return;
            }
            lendPrepositionRecordService.storageConvenientV2MessageRecord(lendMsg.getUid(), ConvenientBizSceneEnum.ADJUST_LEND_CAPITAL.name(),null,null);
            log.info("hbloandeal极速借款接收借款结果消息:{}",JSON.toJSONString(lendMsg));
            ConvenientLendFailConfig config = configs.getConvenientLendFailConfig();
            ConvenientLendFaiSwitchBo preLoan = config.getPreLoan();
            ConvenientLendFaiSwitchBo loan = config.getLoan();
            List<String> bizTypeList = config.getLoanBizTypeList();
            //预借款
            if (BooleanUtils.isTrue(preLoan.isPassSwitch()) && BooleanUtils.isTrue(LendTypeEnum.isHeavyPreLoan(lendMsg.getLendType()))){
                //配置里不存在的业务类型拦截
                if (BooleanUtils.isFalse(bizTypeList.contains(lendMsg.getBizType()))){
                    return;
                }
                dealConvenientCache(preLoan.isUseLoanFailField(),preLoan.isUseRejectField(),preLoan.isUseFailReasonField(),preLoan.getFailReason(),lendMsg);
                return;
            }
            //主营
            if (BooleanUtils.isTrue(loan.isPassSwitch()) && BooleanUtils.isTrue(LendTypeEnum.LOAN.name().equals(lendMsg.getLendType()))){
                //配置里不存在的业务类型拦截
                if (BooleanUtils.isFalse(bizTypeList.contains(lendMsg.getBizType()))){
                    return;
                }
                dealConvenientCache(loan.isUseLoanFailField(),loan.isUseRejectField(),loan.isUseFailReasonField(),loan.getFailReason(),lendMsg);
            }
        }catch (Exception e){
            log.warn("极速借款接收借款结果消息，处理资方拒绝失败" + JSON.toJSONString(lendMsg), e);
        }
    }

    private void dealConvenientCache(boolean isUseLoanFailField, boolean isUseRejectField, boolean isUseFailReasonField, String failReason, LendResultMsg lendMsg) {
        boolean isLoanFail = BooleanUtils.isNotTrue(isUseLoanFailField) || LendStatusCode.isLendFailed(lendMsg.getLendStatus());
        boolean isReject = BooleanUtils.isNotTrue(isUseRejectField) || LendStatusCode.isRejected(lendMsg.getLendStatus());
        boolean isFailReason = BooleanUtils.isNotTrue(isUseFailReasonField) || (StringUtil.isNotEmpty(failReason) && failReason.contains(lendMsg.getFailedReason()));
        log.info("极速借款收受借款结果消息:uid-{},loanLifeToken-{},isLoanFail-{},isReject-{},isFailReason-{}", lendMsg.getUid(), lendMsg.getExtField().get(CommonConstants.LOAN_LIFE_TOKEN_KEY), isLoanFail, isReject, isFailReason);
        if (isLoanFail && isReject && isFailReason) {
            //放入缓存中
            cacheService.cacheLendFailResultForConvenient(lendMsg.getUid(), JSON.toJSONString(lendMsg));
            //尝试删除风险精准捞回缓存
            cacheService.deletePreciseRecoveryResult(lendMsg.getUid());
        }
    }
}
