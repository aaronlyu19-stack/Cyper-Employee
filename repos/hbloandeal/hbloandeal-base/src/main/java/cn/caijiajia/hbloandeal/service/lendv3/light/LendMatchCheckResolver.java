package cn.caijiajia.hbloandeal.service.lendv3.light;

import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.MatchErrorCodeMsgInfo;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.cms.CMSLightLendService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendfacade.common.resp.LendMatchResponse;
import com.alibaba.excel.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.CODE_MSG_TYPE_ALERT;
import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.CODE_MSG_TYPE_CONFIRM;


/**
 * @author gyk
 * @describle: 根据LendMatch返回，校验可用额度、可借金额、且通过路由后的返回结果
 */
@Slf4j
@Service
public class LendMatchCheckResolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {


    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private CMSLightLendService cmsLightLendService;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    private static final String TRY_LEND_DEFAULT_INTERCEPT_CODE="65000";

    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req req) {
        return resolveLendV4(req);
    }

    public TryLendV2Resp dealAlertInfo(LendPrepositionRecord record, MatchErrorCodeMsgInfo codeMsgInfo, TryLendV2Req req, Integer code) {
        if (code == 21000) {
            if (BizTypeCode.HB_IMPREST.name().equals(req.getBizType()) && "heavy".equals(req.getAccountType())) {
                AlertInfo alertInfo = codeMsgInfo.getAlertInfo();
                alertInfo.setMessage("在主产品完成1笔任意金额的借款后方可使用备用金哦");
                codeMsgInfo.setAlertInfo(alertInfo);
            }
        }
        record.setReasonCode(StringUtil.isNotEmptyToString(code));
        record.setReasonDesc(codeMsgInfo.getAlertInfo().getMessage());
        recordService.sendMetricsLogger(record);
        TryLendV2Resp resp = TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                .alertInfo(codeMsgInfo.getAlertInfo())
                .build();
        resp.setReasonDesc(codeMsgInfo.getAlertInfo().getMessage());
        resp.setReasonCode(String.valueOf(code));
        return resp;
    }


    public TryLendV2Resp dealConfirmInfo(Integer code, MatchErrorCodeMsgInfo codeMsgInfo, TryLendV2Req req, LendPrepositionRecord record, String respMsg) {
        //用户没有对应额度账户
        if (code == 900003) {
            String message = codeMsgInfo.getConfirmInfo().getMessage();
            Map<String, String> bizTypeMaps = configs.getLendV3InterceptBizTypeText();
            String bizTypeText = bizTypeMaps.get(req.getBizType());
            if (StringUtil.isNullOrEmpty(bizTypeText)) {
                bizTypeText = bizTypeMaps.get("default");
            }
            message = String.format(message, bizTypeText);
            codeMsgInfo.getConfirmInfo().setMessage(message);
        }
        //用户可用额度小于等于0
        if (code == 900004 || code == 900006 || code == 102014086) {
            //主营流程
            ConfirmInfo.PositiveInfo positiveInfo = codeMsgInfo.getConfirmInfo().getPositiveInfo();
            if (AccountType.ACCOUNT_TYPE_LIGHT.equals(req.getAccountType())) {
                Map<String, Object> spareField = codeMsgInfo.getSpareField();
                positiveInfo.setUrl(MapUtils.isNotEmpty(spareField) ? String.valueOf(spareField.get("lightRaiseUrl")) : positiveInfo.getUrl());
            }
        }
        //轻资产重构
        if (code == 50001) {
            ConfirmInfo confirmInfo = codeMsgInfo.getConfirmInfo();
            confirmInfo.setMessage(respMsg);
            ConfirmInfo.PositiveInfo positiveInfo = confirmInfo.getPositiveInfo();
            positiveInfo.setUrl(cmsLightLendService.buildUrl(false, null, null, null));
            confirmInfo.setTrackName(respMsg);
            confirmInfo.setPositiveInfo(positiveInfo);
            codeMsgInfo.setConfirmInfo(confirmInfo);
        }
        record.setReasonDesc(codeMsgInfo.getConfirmInfo().getMessage());
        recordService.sendMetricsLogger(record);
        TryLendV2Resp resp = TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                .confirmInfo(codeMsgInfo.getConfirmInfo())
                .build();
        resp.setReasonDesc(codeMsgInfo.getConfirmInfo().getMessage());
        resp.setReasonCode(String.valueOf(code));
        return resp;
    }

    public void sendLightInterceptUserBehavior(LendMatchResponse lendMatch) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("resultNo", lendMatch.getResultNo());
            userBehavior.put("loanAllow", lendMatch.getLoanAllow());
            userBehavior.put("loanMsg", lendMatch.getLoanMsg());
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process("LEND_TRYLEND")
                    .step("LEND_MATCH")
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("sendLendMatchUserBehavior发送埋点信息失败:{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    public void sendLightInterceptUserBehaviorV4(LendMatchV2Resp lendMatchV2Resp) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put("resultNo", lendMatchV2Resp.getLightLendInfo().getResultNo());
            userBehavior.put("loanAllow", lendMatchV2Resp.getLightLendInfo().getLoanAllow());
            userBehavior.put("loanMsg", lendMatchV2Resp.getLightLendInfo().getLoanMsg());
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process("LEND_TRYLEND")
                    .step("LEND_MATCH")
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("sendLendMatchUserBehavior发送埋点信息失败:{}", ParameterThreadLocal.getRequestId(), e);
        }
    }

    public TryLendV2Resp buildLightInterceptResp(LendMatchResponse lendMatch) {
        Map<String, String> cmsLightBankMap = configs.getCmsLightBankJumpUrl();
        LendPrepositionRecord record = recordService.queryRecord();
        record.setReasonDesc(lendMatch.getLoanMsg());
        recordService.sendMetricsLogger(record);
        TryLendV2Resp resp = TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                .confirmInfo(ConfirmInfo.builder()
                        .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(cmsLightBankMap.get("lendCheckButtonRightName"))
                                .url(cmsLightLendService.buildUrl(false, null, null, null)).build())
                        .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(cmsLightBankMap.get("lendCheckButtonLeftName")).url(null).build())
                        .message(lendMatch.getLoanMsg())
                        .title(cmsLightBankMap.get("title"))
                        .trackName(lendMatch.getLoanMsg())
                        .build()).build();
        resp.setReasonCode(TRY_LEND_DEFAULT_INTERCEPT_CODE);
        resp.setReasonDesc(lendMatch.getLoanMsg());
        return resp;
    }

    public TryLendV2Resp buildLightInterceptRespV4(LendMatchV2Resp lendMatchV2Resp) {
        Map<String, String> cmsLightBankMap = configs.getCmsLightBankJumpUrl();
        LendPrepositionRecord record = recordService.queryRecord();
        record.setReasonDesc(lendMatchV2Resp.getLightLendInfo().getLoanMsg());
        String reasonCode = TRY_LEND_DEFAULT_INTERCEPT_CODE;
        if (StringUtils.isBlank(record.getReasonCode()) && Objects.nonNull(lendMatchV2Resp.getLightLendInfo().getLoanCode())) {
            reasonCode = String.valueOf(lendMatchV2Resp.getLightLendInfo().getLoanCode());
            record.setReasonCode(reasonCode);
        }
        recordService.sendMetricsLogger(record);
        TryLendV2Resp resp = TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                .confirmInfo(ConfirmInfo.builder()
                        .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(cmsLightBankMap.get("lendCheckButtonRightName"))
                                .url(cmsLightLendService.buildUrl(false, null, null, null)).build())
                        .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(cmsLightBankMap.get("lendCheckButtonLeftName")).url(null).build())
                        .message(lendMatchV2Resp.getLightLendInfo().getLoanMsg())
                        .title(cmsLightBankMap.get("title"))
                        .trackName(lendMatchV2Resp.getLightLendInfo().getLoanMsg())
                        .build()).build();
        resp.setReasonCode(reasonCode);
        resp.setReasonDesc(lendMatchV2Resp.getLightLendInfo().getLoanMsg());
        return resp;
    }

    private TryLendV2Resp resolveLendV4(TryLendV2Req req) {
        long start = System.currentTimeMillis();
        //缓存获取lenMatch
        LendMatchV2Resp lendMatchV2Resp = lendV2CacheService.queryLendMatchV2(req.getLoanLifeToken());
        int code = lendMatchV2Resp.getRespCode();
        String respMsg = lendMatchV2Resp.getRespMsg();
        //轻资产重构拦截处理
        if (code == 200 && lendMatchV2Resp.getLightLendInfo() != null) {
            if (StringUtil.isNotEmpty(lendMatchV2Resp.getLightLendInfo().getLoanAllow()) && "0".equals(lendMatchV2Resp.getLightLendInfo().getLoanAllow())) {
                //先发送埋点数据
                sendLightInterceptUserBehaviorV4(lendMatchV2Resp);
                return hbloandealLoanMapService.lightLendRouteFailedQuit(() -> buildLightInterceptRespV4(lendMatchV2Resp));
            }
        }
        //重资产处理
        TryLendV2Resp resp = dealBlock(respMsg, code, req);
        log.debug("trylend撮合结果逻辑,资产类型:{},耗时：{}", req.getAccountType(), System.currentTimeMillis() - start);
        return resp;
    }

    private TryLendV2Resp dealBlock(String respMsg, Integer code, TryLendV2Req req) {
        //获取前置流水
        LendPrepositionRecord record = recordService.queryRecord();
        record.setReasonCode(String.valueOf(code));
        if (code == 200) {
            return null;
        }
        //异常code处理
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(req.getAccountType())) {
            return hbloandealLoanMapService.lightAccountQuit(() -> buildLendMatchCustomerQuit(respMsg, code, req, record));
        }
        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(req.getAccountType())) {
            if (code == 900005 || code == 900006 || code == 102014085 || code == 102014086) {
                return hbloandealLoanMapService.heavyLendPlanQuit(() -> buildLendMatchCustomerQuit(respMsg, code, req, record));
            }
            return hbloandealLoanMapService.heavyAccountQuit(() -> buildLendMatchCustomerQuit(respMsg, code, req, record));
        }
        return buildLendMatchCustomerQuit(respMsg, code, req, record);
    }


    @Nullable
    public TryLendV2Resp buildLendMatchCustomerQuit(String respMsg, Integer code, TryLendV2Req req, LendPrepositionRecord record) {
        Map<String, MatchErrorCodeMsgInfo> codeMsgMap = configs.getLendV3ErrorCodeMessage();
        MatchErrorCodeMsgInfo codeMsgInfo = codeMsgMap.get(String.valueOf(code));
        if (null == codeMsgInfo) {
            //走兜底配置
            codeMsgInfo = codeMsgMap.get("default");
        }
        if (codeMsgInfo.getType().equals(CODE_MSG_TYPE_CONFIRM)) {
            return dealConfirmInfo(code, codeMsgInfo, req, record, respMsg);
        } else if (codeMsgInfo.getType().equals(CODE_MSG_TYPE_ALERT)) {
            return dealAlertInfo(record, codeMsgInfo, req, code);
        }
        return null;
    }
}
