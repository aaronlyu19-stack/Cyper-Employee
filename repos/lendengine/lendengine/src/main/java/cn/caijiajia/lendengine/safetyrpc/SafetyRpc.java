package cn.caijiajia.lendengine.safetyrpc;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.lendengine.bo.*;
import cn.caijiajia.lendengine.client.delegator.CouponDelegator;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.QueryStageOrdersReq;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendapply.service.loancore.loanproxy.LoanProxyAccountEnhanceService;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.RepayCardChannelReq;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.lightasset.ILightAssetService;
import cn.caijiajia.lendengine.service.lightasset.LightAssetOrderCountInput;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.feignclient.converter.EnumConverter;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.riskbizcore.feignclient.AuditStatusFeignClient;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.COUPON_NOT_FOUND;

/**
 * @Auther: houjun
 * @Date: 2018/6/15 14:28
 * @Description:
 */
@Component
@Slf4j
public class SafetyRpc {

    @Autowired
    protected LoanCoreService loanCoreService;
    @Autowired
    private PersonasFeignClient personasFeignClient;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CardFeignClient cardFeignClient;
    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Autowired
    private LoanWrapperService loanWrapperService;
    @Autowired
    private CouponDelegator couponDelegator;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private ILightAssetService lightAssetService;
    @Autowired
    private RiskBizCoreService riskBizCoreService;

    @Autowired
    private LoanProxyAccountEnhanceService loanProxyAccountEnhanceService;

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Autowired
    private AuditStatusFeignClient auditStatusFeignClient;

    public UserInfo getUserFromUserLoan(String uid, LendStepEnum lendStepEnum) {
        Integer seq_no = null;
        if (LendStepEnum.loan_step_end.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR;
        } else if (LendStepEnum.loan_step_one.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_ONE_IDENTITY_NOT_PASS;
        } else if (LendStepEnum.loan_step_three.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_THREE_LEND_DATA_ERR;
        } else if (LendStepEnum.loan_step_two.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_TWO_DEFAULT;
        }

        return getUserInfo(uid, seq_no);
    }

    private UserInfo getUserInfo(String uid, Integer seq_no) {

        UserApplyInfoReq req = UserApplyInfoReq.builder().uid(uid).build();


        req.setCustomerInfoTypeSet(Sets.newHashSet("MAIN_INFO", "ADDRESS_INFO"));

        List<UserApplyInfoResp> userApplyInfoRespList = customerFeignClientProxy.getUserApplyInfo(req);
        if (CollectionUtils.isEmpty(userApplyInfoRespList) || userApplyInfoRespList.get(0) == null) {
            if (seq_no == null) {
                throw ExceptionUtils.newClientException(ErrorRspCode.USER_NOT_FOUND);
            } else {
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.USER_NOT_FOUND, seq_no, uid);
            }
        }

        UserApplyInfoResp userApplyInfoResp = userApplyInfoRespList.get(0);
        UserInfo userInfo = modelMapper.map(userApplyInfoResp, UserInfo.class);
        AuditStatusResp auditStatusResp = auditStatusFeignClient.getAuditStatus(uid);
        if (auditStatusResp != null) {
            userInfo.setAuditStatus(auditStatusResp.getAuditStatus() != null ? auditStatusResp.getAuditStatus().name() : "");
        }

        return userInfo;
    }

    public CardBo getCardByCardId(String cardId) {
       CardWrapper cardWrapper = customerCardFeignClientProxy.getCardByCardId(null, cardId);
        if (cardWrapper == null || cardWrapper.getCard() == null)
            return null;
        return modelMapper.map(cardWrapper.getCard(), CardBo.class);
    }

    public Account getAccount(String uid, String accountType) {
        List<Account> list = getAccounts(uid, Lists.newArrayList(accountType));
        if (list.isEmpty())
            return null;
        return list.get(0);
    }


    public List<OrdersInfo> getOrdersWithStatus(String uid, List<String> orderStatusList, boolean includePlan) {
        QueryStageOrdersReq queryStageOrdersReq = new QueryStageOrdersReq();
        queryStageOrdersReq.setIncludePlan(includePlan);
        queryStageOrdersReq.setUid(uid);
        if (orderStatusList != null && !orderStatusList.isEmpty()) {
            queryStageOrdersReq.setStatuses(StringUtils.join(orderStatusList, ","));
        }
        return loanWrapperService.getOrders(queryStageOrdersReq);
    }

    public List<OrdersInfo> getOrders(String uid, List<String> accountTypes, boolean includePlan) {
        QueryStageOrdersReq queryStageOrdersReq = new QueryStageOrdersReq();
        queryStageOrdersReq.setIncludePlan(includePlan);
        queryStageOrdersReq.setUid(uid);
        queryStageOrdersReq.setBusinessTypes(accountTypes);
        return loanWrapperService.getOrders(queryStageOrdersReq);
    }

    public Coupon safetyCoupon(String couponId) {
        return Objects.requireNonNull(getCoupon(couponId));
    }

    public Coupon getCoupon(String couponId) {
        if (StringUtils.isBlank(couponId)) {
            return null;
        }
        CouponVo couponVo = couponDelegator.getCouponDetails(couponId);
        if (couponVo == null) {
            throw ExceptionUtils.newServerException(COUPON_NOT_FOUND, couponId);
        }
        Coupon coupon = new Coupon();
        coupon.setUseConditions(couponVo.getUseConditions());
        coupon.setCouponId(couponVo.getCouponId());
        coupon.setCouponType(CouponType.valueOf(couponVo.getType()));
        coupon.setValue(couponVo.getValue());
        coupon.setApplyToApp(couponVo.getApplyToApp());
        coupon.setStatus(Optional.ofNullable(couponVo.getStatus()).map(Enum::name).orElse(null));
        return coupon;
    }

    public List<Account> getAccounts(String uid, List<String> accountTypes) {
        return getAccountBalance(uid, accountTypes);
    }

    /**
     * 该方法会调用riskccountEngine获取用户额度、查询loan获取用户费率和手机号、身份证号等用户信息
     *
     * @param uid
     * @param accountTypes
     * @return
     */
    public List<Account> getAccountBalance(String uid, List<String> accountTypes) {
        // 现在API_ASSET只有拍拍贷，暂且写固定值
        if (CollectionUtils.isNotEmpty(accountTypes) && accountTypes.stream().anyMatch(BizTypeCode::isApiAsset)) {
            accountTypes = com.google.common.collect.Lists.newArrayList(LendengineConstants.API_ASSET_PPD);
        }

        List<GetLimitResp> limitRespList = creditAccountFeignClient.listLimits(uid, accountTypes, false);
        if (limitRespList == null || limitRespList.isEmpty())
            return Lists.newArrayList();

        // 特殊逻辑，针对API_ASSET
        return limitRespList.stream()
                .map(limitResp -> {
                    Account account = modelMapper.map(limitResp, Account.class);
                    account.setUid(uid);
                    account.setLimit(limitResp.getRiskCreditAcl());
                    account.setAvailableLimit(LEUtils.nvl(limitResp.getRiskAvailableAcl(), 0));
                    account.setCreatedAt(limitResp.getCreatedDate());
                    // 特殊逻辑，针对API_ASSET
                    if (LendengineConstants.API_ASSET_PPD.equals(account.getBusinessType())) {
                        account.setBusinessType(BizTypeCode.API_ASSET.name());
                    }

                    AccountQueryReq accountQueryReq = AccountQueryReq.builder()
                            .uid(account.getUid())
                            .businessTypes(Arrays.asList(account.getBusinessType()))
                            .build();
                    List<AccountQueryResp> accountQueryResps = loanWrapperService.queryAccounts(accountQueryReq);
                    if (CollectionUtils.isNotEmpty(accountQueryResps) && CollectionUtils.isNotEmpty(accountQueryResps.get(0).getFeeRateInfoList())) {
                        account.setFeeRateInfoList(JSONArray.parseArray(JSON.toJSONString(accountQueryResps.get(0).getFeeRateInfoList()), FeeRate.class));
                        account.setCustomerNo(accountQueryResps.get(0).getCustomerNo());
                        account.setName(accountQueryResps.get(0).getName());
                        account.setMobile(accountQueryResps.get(0).getMobile());
                        account.setIdentificationNo(accountQueryResps.get(0).getIdentificationNo());
                    }

                    return account;
                }).collect(Collectors.toList());
    }

    /**
     * 该方法会调用riskAccountEngine获取用户额度、查询loan获取用户费率和手机号、身份证号等用户信息
     */
    public Account getAccountV2(String uid, String productCd, UserLimitAccount userLimitAccount, CustomerInfoRes customerInfoRes, String lendSource) {
        Account account = new Account();
        account.setUid(uid);
        account.setAccountNo(userLimitAccount.getAccountNo());
        account.setBusinessType(userLimitAccount.getBusinessType());
        account.setLimit(userLimitAccount.getLimit());
        account.setAvailableLimit(userLimitAccount.getAvailableLimit());
        account.setCreatedAt(userLimitAccount.getCreatedAt());
        account.setCustomerNo(customerInfoRes.getCustomerNo());
        account.setName(customerInfoRes.getName());
        account.setMobile(customerInfoRes.getMobile());
        account.setIdentificationNo(customerInfoRes.getIdentificationNo());

        if (StringUtils.isNotBlank(productCd)) {
            List<JSONObject> feeRateList = loanProxyAccountEnhanceService.getFeeRateInfo(uid, productCd, lendSource);
            if (CollectionUtils.isNotEmpty(feeRateList)) {
                account.setFeeRateInfoList(JSON.parseArray(JSON.toJSONString(feeRateList), FeeRate.class));
            }
        }
        return account;
    }

    public void checkAccountBlocked(String uid, String accountType, String lendSource) {
        ChannelBlockCodeReq req = new ChannelBlockCodeReq();
        req.setUid(uid);
        req.setChannel(LendSourceService.getChannel(lendSource));
        req.setAccountType(accountType);
        riskBizCoreService.validateUserCode(req);
    }

    /**
     * 借款订单数量
     */
    public long queryTnqBillCount(String uid) {
        long heavyOrderCount = loanCoreService.queryTnqBillCount(uid);
        long lightAssetOrderCount = lightAssetService.queryLightAssetOrderCount(uid);

        return lightAssetOrderCount + heavyOrderCount;
    }


    /**
     * 订单数量
     *
     * @param commonInput
     * @return
     */
    public long queryOrderCount(CommonOrderQueryInput commonInput) {
        //todo 先catch
        try {
            long heavyCount = loanCoreService.queryTnqBillCount(commonInput);
            long lightCount = getLightOrderCount(commonInput);
            return heavyCount + lightCount;
        } catch (Exception e) {
            LELog.warn(log, e, () -> "获取订单个数失败,默认返回0");
            return 0;
        }
    }

    /**
     * 轻资产订单数量
     *
     * @param commonInput
     * @return
     */
    private long getLightOrderCount(CommonOrderQueryInput commonInput) {
        LightAssetOrderCountInput lightInput = new LightAssetOrderCountInput();
        lightInput.setUid(commonInput.getUid());
        lightInput.setAssetBanks(commonInput.getBanks());
        lightInput.setAccountTypes(commonInput.getBusinessTypes());
        if (CollectionUtils.isNotEmpty(commonInput.getLendStatus())) {
            lightInput.setApplyStatus(EnumConverter.orderStatus2LightAssetStatus(commonInput.getLendStatus()));
        } else {
            lightInput.setApplyStatus(commonInput.getApplyStatus());
        }
        return lightAssetService.queryLightAssetOrderCountV2(lightInput);
    }

    public List<RepayCardChannelBo> getRepayCardChannel(RepayCardChannelReq req) {

        String repayCardNo = req.getRepayCardNo();
        if (StringUtils.isBlank(repayCardNo)) {
            CardBo cardBo = getCardByCardId(req.getRepayCardId());
            if (cardBo == null) {
                return null;
            }
            repayCardNo = cardBo.getCardNo();
        }
        List<PaymentContractNoResp> paymentContractNoRespList = paymentFeignClient.getContractNosByCardNo(repayCardNo);
        if (paymentContractNoRespList == null || CollectionUtils.isEmpty(paymentContractNoRespList)) {
            return null;
        }
        return ConvertUtils.convertByMapper(paymentContractNoRespList, RepayCardChannelBo.class, modelMapper);
    }
}
