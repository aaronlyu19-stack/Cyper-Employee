package cn.caijiajia.hbloandeal.service.burying.lend;

import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.common.bo.RepaymentWayBo;
import cn.caijiajia.hbloandeal.common.bo.StageBo;
import cn.caijiajia.hbloandeal.common.enums.BizTypeCode;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import cn.caijiajia.hbloandeal.lend.req.TrialSchemeReq;
import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import cn.caijiajia.hbloandeal.lend.resp.TrialSchemeResp;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.StageInfo;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2RespForClient;
import cn.caijiajia.hbloandeal.service.burying.AbstractBuryingHandler;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.util.LendTypeUtil;
import cn.caijiajia.mvc.threadlocal.RequestThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.burying.lend
 * @date:2020/8/22
 **/
@Slf4j
@Service
public class TrialSchemeBuryingHandler extends AbstractBuryingHandler {

    private static final String TRIAL_SCHEME_SUCCESS_MSG = "放款试算成功";
    private static final String TRIAL_SCHEME_FAILED_MSG = "放款试算失败";
    private static final String ACCOUNTTYPE_LIGHT = "light";

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Override
    public void sendSuccess(ProceedingJoinPoint joinPoint, Object result, UserLendBehaviorStepEnum type) {
        saveUserBehavior(buildUserBehaviorBo(result, type, ""));
    }

    @Override
    public void sendFail(ProceedingJoinPoint joinPoint, Throwable throwable, UserLendBehaviorStepEnum type) {
        String errMsg = "系统忙不过来啦，请稍等一下";
        if (throwable instanceof HttpClientException) {
            if (((HttpClientException) throwable).getErrorResponse() != null) {
                //有错误响应的异常
                String developerMessage = ((HttpClientException) throwable).getErrorResponse().getDeveloperMessage();
                if (!StringUtils.isBlank(developerMessage)) {
                    if (isJSONValid(developerMessage)) {
                        Map msgMap = JSONObject.parseObject(developerMessage, Map.class);
                        errMsg = (String) msgMap.get("message");
                    } else {
                        errMsg = developerMessage;
                    }
                }
            } else {
                Map msgMap = JSONObject.parseObject(throwable.getMessage(), Map.class);
                errMsg = (String) msgMap.get("message");
            }
        } else if (throwable instanceof CjjException) {
            errMsg = throwable.getMessage();
        }
        saveUserBehavior(buildUserBehaviorBo(null, type, errMsg));
    }

    private UserBehaviorBo buildUserBehaviorBo(Object result, UserLendBehaviorStepEnum type, String errMsg) {
        String requestBody = RequestThreadLocal.getRequestBody();
        Map<String, Object> userBehavior = Maps.newHashMap();
        userBehavior.put("uid", ParameterThreadLocal.getUid());
        try {
            if (UserLendBehaviorStepEnum.TRIAL_SCHEME_V2.equals(type)) {
                userBehavior = buildLendV2TrialBehavior(result, requestBody, errMsg);
            } else if (UserLendBehaviorStepEnum.TRIAL_SCHEME_V1.equals(type)) {
                userBehavior = buildLendV1TrialBehavior(result, requestBody, errMsg);
            }
        } catch (Exception e) {
            log.warn("组装埋点信息失败{}", ParameterThreadLocal.getRequestId(), e);
        }

        if (result != null) {
            return UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(type.name())
                    .step(type.name())
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .resultDescribe(TRIAL_SCHEME_SUCCESS_MSG)
                    .build();
        } else {
            return UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(type.name())
                    .step(type.name())
                    .behaviorResult(BehaviorResultEnum.FAIL.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .resultDescribe(TRIAL_SCHEME_FAILED_MSG)
                    .build();
        }
    }

    private Map<String, Object> buildLendV2TrialBehavior(Object result, String requestBody, String errMsg) {
        Map<String, Object> userBehavior = Maps.newHashMap();
        TrialSchemeV2Req req = JSONObject.parseObject(requestBody, TrialSchemeV2Req.class);
        userBehavior.put("status", BehaviorResultEnum.FAIL.name());
        userBehavior.put("bank", lendV2CacheService.getAssetBank(req.getLoanLifeToken()));
        userBehavior.put("assetId", lendV2CacheService.getAssetProductId(req.getLoanLifeToken()));
        userBehavior.put("bizType", switchBizType(req.getLoanLifeToken()));
        userBehavior.put("lendAmount", LPUtils.nvl(req.getLendAmount(), ""));
        userBehavior.put("lendStage", LPUtils.nvl(req.getStage(), ""));
        userBehavior.put("repaymentWayType", LPUtils.nvl(req.getRepaymentWayType(), ""));
        userBehavior.put("lendCard", LPUtils.nvl(req.getLendCardId(), ""));
        userBehavior.put("repayCard", LPUtils.nvl(req.getRepayCardId(), ""));
        userBehavior.put("couponId", LPUtils.nvl(req.getCouponId(), ""));
        userBehavior.put("trialTime", DateUtil.convert2Str(new Date(), DateUtil.NYRSFM));
        userBehavior.put("loanLifeToken", LPUtils.nvl(req.getLoanLifeToken(), ""));
        userBehavior.put("showCouponList", false);

        if (result != null) {
            userBehavior.put("status", BehaviorResultEnum.SUCCESS.name());
            TrialSchemeV2RespForClient resp = JSON.parseObject(JSON.toJSONString(result),TrialSchemeV2RespForClient.class);
            userBehavior.put("minLendAmount", LPUtils.nvl(resp.getMinAmount(), ""));
            userBehavior.put("maxLendAmount", LPUtils.nvl(resp.getMaxAmount(), ""));
            userBehavior.put("displayRepaymentWayTypeList", LPUtils.nvl(Joiner.on(",").join(resp.getRepaymentMethodInfo().getRepaymentMethodList().stream()
                    .filter(repaymentMethodDetail -> BooleanUtils.isNotTrue(repaymentMethodDetail.isDisabled()))
                    .map(RepaymentMethodInfo.RepaymentMethodDetail::getRepaymentWayType).collect(Collectors.toList())), ""));
            userBehavior.put("recommendStage", LPUtils.nvl(resp.getStageInfo().getStageList().stream()
                    .filter(stageDetail -> StringUtils.isNotEmpty(stageDetail.getTagText()))
                    .findFirst().orElse(new StageInfo.StageDetail()).getKey(), ""));
            userBehavior.put("enableStageList", LPUtils.nvl(Joiner.on(",").join(resp.getStageInfo().getStageList().stream()
                    .filter(stageDetail -> BooleanUtils.isTrue(stageDetail.isEnable())).map(StageInfo.StageDetail::getKey).collect(Collectors.toList())), ""));
            userBehavior.put("disableStageList", LPUtils.nvl(Joiner.on(",").join(resp.getStageInfo().getStageList().stream()
                    .filter(stageDetail -> BooleanUtils.isNotTrue(stageDetail.isEnable())).map(StageInfo.StageDetail::getKey).collect(Collectors.toList())), ""));
            userBehavior.put("debitOnly", resp.getUseDebitCardLend());
            userBehavior.put("enableLendCardList", LPUtils.nvl(Joiner.on(",").join(resp.getLendCardInfoResp().getLendCardList().stream()
                    .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
            userBehavior.put("disableLendCardList", LPUtils.nvl(Joiner.on(",").join(resp.getLendCardInfoResp().getLendCardList().stream()
                    .filter(cardInfo -> BooleanUtils.isNotTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
            userBehavior.put("returnSelectedLendCardId", LPUtils.nvl(resp.getLendCardInfoResp().getLendCardList().stream()
                    .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getSelected())).findFirst().orElse(new CardInfoResp.CardInfo()).getCardId(), ""));
            if (resp.getUseDebitCardLend()) {
                userBehavior.put("repayCard", LPUtils.nvl(req.getLendCardId(), ""));
                userBehavior.put("enableRepayCardList", LPUtils.nvl(Joiner.on(",").join(resp.getLendCardInfoResp().getLendCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
                userBehavior.put("disableRepayCardList", LPUtils.nvl(Joiner.on(",").join(resp.getLendCardInfoResp().getLendCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isNotTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
                userBehavior.put("returnSelectedRepayCardId", LPUtils.nvl(resp.getLendCardInfoResp().getLendCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getSelected())).findFirst().orElse(new CardInfoResp.CardInfo()).getCardId(), ""));
            } else {
                userBehavior.put("enableRepayCardList", LPUtils.nvl(Joiner.on(",").join(resp.getRepayCardInfoResp().getRepayCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
                userBehavior.put("disableRepayCardList", LPUtils.nvl(Joiner.on(",").join(resp.getLendCardInfoResp().getLendCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isNotTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
                userBehavior.put("returnSelectedRepayCardId", LPUtils.nvl(resp.getRepayCardInfoResp().getRepayCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getSelected())).findFirst().orElse(new CardInfoResp.CardInfo()).getCardId(), ""));
            }
            if (resp.getCouponDetailBo() != null && CollectionUtils.isNotEmpty(resp.getCouponDetailBo().getCouponBoList())) {
                userBehavior.put("showCouponList", true);
                userBehavior.put("enableCouponList", LPUtils.nvl(Joiner.on(",").join(resp.getCouponDetailBo().getCouponBoList().stream()
                        .filter(couponBo -> BooleanUtils.isTrue(couponBo.isEffective()))
                        .map(CouponBo::getCouponId).collect(Collectors.toList())), ""));
                userBehavior.put("disableCouponList", LPUtils.nvl(Joiner.on(",").join(resp.getCouponDetailBo().getCouponBoList().stream()
                        .filter(couponBo -> BooleanUtils.isNotTrue(couponBo.isEffective()))
                        .map(CouponBo::getCouponId).collect(Collectors.toList())), ""));
            } else {
                userBehavior.put("enableCouponList", "");
                userBehavior.put("disableCouponList", "");
            }
            userBehavior.put("returnSelectedStage", LPUtils.nvl(resp.getStageInfo().getStageList().stream()
                    .filter(stageDetail -> StringUtils.isNotEmpty(stageDetail.getTagText()))
                    .findFirst().orElse(new StageInfo.StageDetail()).getKey(), ""));
            userBehavior.put("returnSelectedRepaymentWayType", LPUtils.nvl(resp.getRepaymentMethodInfo().getRepaymentMethodList().stream()
                    .filter(repaymentMethodDetail -> BooleanUtils.isTrue(repaymentMethodDetail.isDefaultSelected())).findFirst()
                    .orElse(new RepaymentMethodInfo.RepaymentMethodDetail()).getRepaymentWayType(), ""));
            userBehavior.put("showUserProfession", resp.getUserProfessionBo() != null);
            userBehavior.put("errMsg", "");
        } else {
            userBehavior.put("errMsg", errMsg);
        }

        return userBehavior;
    }

    private Map<String, Object> buildLendV1TrialBehavior(Object result, String requestBody, String errMsg) {
        Map<String, Object> userBehavior = Maps.newHashMap();
        TrialSchemeReq req = JSONObject.parseObject(requestBody, TrialSchemeReq.class);
        userBehavior.put("status", BehaviorResultEnum.FAIL.name());
        userBehavior.put("bank", LPUtils.nvl(req.getCurrentTrialInfo().getBanks(), ""));
        userBehavior.put("assetId", LPUtils.nvl(req.getCurrentTrialInfo().getAssetIds(), ""));
        userBehavior.put("bizType", LPUtils.nvl(req.getCurrentTrialInfo().getBusinessType(), ""));
        if (LendTypeUtil.isPreLoan(req.getCurrentTrialInfo().getLendType())) {
            userBehavior.put("bizType", req.getCurrentTrialInfo().getLendType());
        }
        userBehavior.put("lendAmount", LPUtils.nvl(req.getCurrentTrialInfo().getLendAmount(), ""));
        userBehavior.put("lendStage", LPUtils.nvl(req.getCurrentTrialInfo().getStage(), ""));
        userBehavior.put("repaymentWayType", LPUtils.nvl(req.getCurrentTrialInfo().getRepaymentWayType(), ""));
        userBehavior.put("lendCard", LPUtils.nvl(req.getCurrentTrialInfo().getLendCardId(), ""));
        userBehavior.put("repayCard", LPUtils.nvl(req.getCurrentTrialInfo().getRepayCardId(), ""));
        userBehavior.put("couponId", LPUtils.nvl(req.getCurrentTrialInfo().getCouponId(), ""));
        userBehavior.put("trialTime", DateUtil.convert2Str(new Date(), DateUtil.NYRSFM));
        userBehavior.put("loanLifeToken", LPUtils.nvl(req.getCurrentTrialInfo().getLoanLifeToken(), ""));
        userBehavior.put("showCouponList", false);

        if (result != null) {
            userBehavior.put("status", BehaviorResultEnum.SUCCESS.name());
            TrialSchemeResp resp = JSON.parseObject(JSON.toJSONString(result),TrialSchemeResp.class);
            userBehavior.put("minLendAmount", LPUtils.nvl(resp.getMinAmount(), ""));
            userBehavior.put("maxLendAmount", LPUtils.nvl(resp.getMaxAmount(), ""));
            userBehavior.put("displayRepaymentWayTypeList", LPUtils.nvl(Joiner.on(",").join(resp.getRepaymentWayBoList().stream()
                    .filter(repaymentWayBo -> BooleanUtils.isNotTrue(repaymentWayBo.getDisabled()))
                    .map(RepaymentWayBo::getRepaymentWayType).collect(Collectors.toList())), ""));
            userBehavior.put("recommendStage", LPUtils.nvl(resp.getStageBoList().stream()
                    .filter(stageBo -> StringUtils.isNotEmpty(stageBo.getTagText()))
                    .findFirst().orElse(new StageBo()).getKey(), ""));
            userBehavior.put("enableStageList", LPUtils.nvl(Joiner.on(",").join(resp.getStageBoList().stream()
                    .filter(stageBo -> BooleanUtils.isTrue(stageBo.getEnable())).map(StageBo::getKey).collect(Collectors.toList())), ""));
            userBehavior.put("disableStageList", LPUtils.nvl(Joiner.on(",").join(resp.getStageBoList().stream()
                    .filter(stageBo -> BooleanUtils.isNotTrue(stageBo.getEnable())).map(StageBo::getKey).collect(Collectors.toList())), ""));
            userBehavior.put("debitOnly", req.getCurrentTrialInfo().getUseDebitCardLend());
            userBehavior.put("enableLendCardList", LPUtils.nvl(Joiner.on(",").join(resp.getCardInfoResp().getLendCardList().stream()
                    .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
            userBehavior.put("disableLendCardList", LPUtils.nvl(Joiner.on(",").join(resp.getCardInfoResp().getLendCardList().stream()
                    .filter(cardInfo -> BooleanUtils.isNotTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
            userBehavior.put("returnSelectedLendCardId", LPUtils.nvl(resp.getCardInfoResp().getLendCardList().stream()
                    .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getSelected())).findFirst().orElse(new CardInfoResp.CardInfo()).getCardId(), ""));
            if (req.getCurrentTrialInfo().getUseDebitCardLend()) {
                userBehavior.put("repayCard", LPUtils.nvl(req.getCurrentTrialInfo().getLendCardId(), ""));
                userBehavior.put("enableRepayCardList", LPUtils.nvl(Joiner.on(",").join(resp.getCardInfoResp().getLendCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
                userBehavior.put("disableRepayCardList", LPUtils.nvl(Joiner.on(",").join(resp.getCardInfoResp().getLendCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isNotTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
                userBehavior.put("returnSelectedRepayCardId", LPUtils.nvl(resp.getCardInfoResp().getLendCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getSelected())).findFirst().orElse(new CardInfoResp.CardInfo()).getCardId(), ""));
            } else {
                userBehavior.put("enableRepayCardList", LPUtils.nvl(Joiner.on(",").join(resp.getCardInfoResp().getRepayCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
                userBehavior.put("disableRepayCardList", LPUtils.nvl(Joiner.on(",").join(resp.getCardInfoResp().getRepayCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isNotTrue(cardInfo.getAvailable())).map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList())), ""));
                userBehavior.put("returnSelectedRepayCardId", LPUtils.nvl(resp.getCardInfoResp().getRepayCardList().stream()
                        .filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getSelected())).findFirst().orElse(new CardInfoResp.CardInfo()).getCardId(), ""));
            }

            if (resp.getCouponDetailBo() != null && CollectionUtils.isNotEmpty(resp.getCouponDetailBo().getCouponBoList())) {
                userBehavior.put("showCouponList", true);
                userBehavior.put("enableCouponList", LPUtils.nvl(Joiner.on(",").join(resp.getCouponDetailBo().getCouponBoList().stream()
                        .filter(couponBo -> BooleanUtils.isTrue(couponBo.isEffective()))
                        .map(CouponBo::getCouponId).collect(Collectors.toList())), ""));
                userBehavior.put("disableCouponList", LPUtils.nvl(Joiner.on(",").join(resp.getCouponDetailBo().getCouponBoList().stream()
                        .filter(couponBo -> BooleanUtils.isNotTrue(couponBo.isEffective()))
                        .map(CouponBo::getCouponId).collect(Collectors.toList())), ""));
            } else {
                userBehavior.put("enableCouponList", "");
                userBehavior.put("disableCouponList", "");
            }
            userBehavior.put("returnSelectedStage", LPUtils.nvl(resp.getStageBoList().stream()
                    .filter(stageBo -> StringUtils.isNotEmpty(stageBo.getTagText()))
                    .findFirst().orElse(new StageBo()).getKey(), ""));
            userBehavior.put("returnSelectedRepaymentWayType", LPUtils.nvl(resp.getRepaymentWayBoList().stream()
                    .filter(repaymentWayBo -> BooleanUtils.isTrue(repaymentWayBo.getDefaultSelected()))
                    .findFirst().orElse(new RepaymentWayBo()).getRepaymentWayType(), ""));
            userBehavior.put("showLendPurpose", resp.getLendUseTypeBoList() != null);
            userBehavior.put("showUserProfession", resp.getUserProfessionList() != null);
            userBehavior.put("errMsg", "");
        } else {
            userBehavior.put("errMsg", errMsg);
        }
        return userBehavior;
    }

    /**
     * 判断是否是字符串
     */
    private boolean isJSONValid(String jsonStr) {
        try {
            JSONObject.parseObject(jsonStr);
        } catch (JSONException ex) {
            return false;
        }
        return true;
    }

    /**
     * 转换bizType
     *
     * @param loanLifeToken
     * @return
     */
    private String switchBizType(String loanLifeToken) {
        String bizType = lendV2CacheService.getBizType(loanLifeToken);
        if (BizTypeCode.isBalanceTransfer(bizType)
                && ACCOUNTTYPE_LIGHT.equals(lendV2CacheService.getAccountType(loanLifeToken))) {
            return BizTypeCode.TRAFFIC_TRANSFER.name();
        } else if (BizTypeCode.isCash(bizType)
                && ACCOUNTTYPE_LIGHT.equals(lendV2CacheService.getAccountType(loanLifeToken))){
            return BizTypeCode.TT_CASH.name();
        }
        return bizType;
    }
}
