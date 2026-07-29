
package cn.caijiajia.fundcore.service.fundcore.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardResp;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardResp;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.bo.resp.BankCardDto;
import cn.caijiajia.fundcore.bo.resp.QueryBindCardResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.domain.ValidationLogExample;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendTrialCacheService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.FundStandardObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.CommonUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.BIND_CARD_DEFAULT_SUCCESS;

@Slf4j
@Service
public class CommonBindCardService {

    @Autowired
    private Configs configs;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private IObtainDataService obtainDataService;

    @Resource
    private CreditInfoService creditInfoService;
    @Autowired
    private BindCardService bindCardService;
    @Autowired
    private LendTrialCacheService lendTrialCacheService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private GrayReleaseService grayReleaseService;

    @Autowired
    private FundStandardObtainDataService fundStandardObtainDataService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ValidationLogService validationLogService;


    public TryBindCardResp tryBindCard(TryBindCardReq tryBindCardReq) {
        // 绑卡默认成功，即不做处理，直接返回成功
        if (bindCardDefaultSuccess(tryBindCardReq.getBank())) {
            return TryBindCardResp.builder()
                    .status(TransResultStatus.SUCCESS.toString())
                    .sendVcode(false)
                    .build();
        }

        // 资方配置驱动：白名单资方绑卡申请前先查询资方已绑卡列表，
        // 当前待绑卡号已在列表中则跳过绑卡流程直接返回成功
        if (alreadyBoundInRemoteList(tryBindCardReq)) {
            log.info("资方已绑定该卡号，跳过绑卡申请流程, uid={}, bank={}, cardNo={}",
                    tryBindCardReq.getUid(), tryBindCardReq.getBank(), tryBindCardReq.getCardNo());
            return TryBindCardResp.builder()
                    .status(TransResultStatus.SUCCESS.toString())
                    .sendVcode(false)
                    .build();
        }

        // 获取绑卡申请biz_key
        Map<String, String> tryBindCardBsKeyMap = configs.getTryBindCardBsKey();
        String bsKey = tryBindCardBsKeyMap.get(tryBindCardReq.getBank());
        if (StringUtils.isBlank(bsKey)) {
            bsKey = tryBindCardBsKeyMap.get("DEFAULT");
        }
        // 业务流请求参数
        BizFlowReq<BindCardBo> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(bsKey);
        executeReq.setBizSerial(UUID.randomUUID().toString());

        // 数据输入项，与远程决策有关
        Map<String, Object> facts = Maps.newHashMap();
        executeReq.setFacts(facts);

        // 请求参数及处理过程中获取的参数
        BindCardBo bindCardBo = BindCardBo.builder()
                .bank(tryBindCardReq.getBank())
                .bizSupport(BizSupportEnum.TRY_BIND_CARD)
                .tryBindCardReq(tryBindCardReq)
                .build();
        executeReq.setRequestParam(bindCardBo);
        BizflowResp<BindCardBo> resp = bizFlowFactory.syncRunBizFlow(executeReq.getBizKey(), executeReq.getBizSerial(), executeReq.getFacts(), executeReq.getRequestParam());
        TryBindCardResp tryBindCardResp = resp.getRequestParam().getTryBindCardResp();
        if (StringUtils.isNotBlank(tryBindCardResp.getCode()) && BindCardErrorEnum.MOBILE_ERROR.name().equals(tryBindCardResp.getCode())) {
            throw new CjjClientException(ErrorResponse.BIND_CARD_MOBILE_ERROR_CODE, ErrorResponse.BIND_CARD_MOBILE_ERROR_MSG);
        }
        return tryBindCardResp;
    }

    /**
     * 1.体系化取数(组装网关报文)
     * 2.发送报文，获取绑卡申请响应结果
     *
     * @param tryBindCardReq
     * @return
     */
    public TryBindCardResult getTryBindCardResult(TryBindCardReq tryBindCardReq) {

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(tryBindCardReq.getUid()).bank(tryBindCardReq.getBank())
                // 绑卡先默认取bank
                .assetId(tryBindCardReq.getBank()).build());
        tryBindCardReq.setBankAccountNo(creditInfo != null ? StringUtils.isBlank(creditInfo.getBankAccountNo())
                ? creditInfo.getCertNo() : creditInfo.getBankAccountNo() : null);

        // 绑卡申请取数
        Map<String, Object> params = new HashMap<>();
        params.put("uid", tryBindCardReq.getUid());
        params.put("cardNo", tryBindCardReq.getCardNo());

        JSONObject data = obtainTryBindCardData(tryBindCardReq, params);
        if (BankEnum.SRCBANK.name().equals(tryBindCardReq.getBank())) {
            String fundUserId = getFundUserId(tryBindCardReq.getBank(), data);
            data.put("fundUserId", fundUserId);
        }

        if (configs.getLendTrialNoRequiredBanks().contains(tryBindCardReq.getBank())) {
            String loanTrialNo = lendTrialCacheService.getCachedLoanTrialNo(tryBindCardReq.getBank(), tryBindCardReq.getUid());
            if (StringUtils.isNotBlank(loanTrialNo)) {
                data.put("loanTrialNo", loanTrialNo);
            }
        }

        // 绑卡申请流水号
        String requestNo = sequenceUtil.getSeqNo(tryBindCardReq.getBank(), BizSupportEnum.TRY_BIND_CARD);

        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        if (tryBindCardReq.getExtParam() == null) {
            Map<String, Object> extMap = new HashMap<>(2);
            tryBindCardReq.setExtParam(extMap);
        }
        tryBindCardReq.getExtParam().put("requestNo", String.valueOf(System.nanoTime()));
        dataJson.put(GwParamKeyConstant.TRY_BIND_CARD_REQ, JSONObject.toJSONString(tryBindCardReq));
        dataJson.put(GwParamKeyConstant.BIND_CARD_REQUEST_NO, requestNo);
        dataJson.put(GwParamKeyConstant.UID, tryBindCardReq.getUid());
        dataJson.put(GwParamKeyConstant.DATA, data);
        dataJson.put(GwParamKeyConstant.OPRATION_TYPE, bindCardService.alreadyBindCard(tryBindCardReq));

        if (creditInfo != null) {
            dataJson.put("creditInfo", JSON.toJSONString(creditInfo));
        }
        StageOrder stageOrder = obtainStageOrderByExtParam(tryBindCardReq);
        if (stageOrder != null) {
            dataJson.put(GwParamKeyConstant.STAGE_ORDER, JSON.toJSONString(stageOrder));
        }
        return fundGatewayAdaptor.sendMsg(tryBindCardReq.getBank(), TransCodeEnum.TRY_BIND_CARD,
                JSONObject.toJSONString(dataJson), TryBindCardResult.class);
    }

    private JSONObject obtainTryBindCardData(TryBindCardReq tryBindCardReq, Map<String, Object> params) {
        return grayReleaseService.execute(tryBindCardReq.getUid(), tryBindCardReq.getBank(), () -> {
            JSONObject data = obtainDataService.obtainData(tryBindCardReq.getBank(), ObtainTypeEnum.TRY_BIND_CARD, params);
            JSONObject selfData = obtainDataService.obtainDate(tryBindCardReq.getBank(), ObtainTypeEnum.TRY_BIND_CARD, tryBindCardReq);
            Optional.ofNullable(selfData).ifPresent(selfJson -> data.putAll(selfJson));
            return data;
        }, () -> fundStandardObtainDataService.standardObtainDataByScene(ObtainTypeEnum.TRY_BIND_CARD.name(), ObtainParamBo.builder()
                .uid(tryBindCardReq.getUid())
                .cardNo(tryBindCardReq.getCardNo())
                .bank(tryBindCardReq.getBank())
                .build()), "获取绑卡申请数据-tryBindCardStandardObtainData");
    }

    /**
     * 调用资方查看是否需要绑卡
     * @param tryBindCardReq
     * @return
     */
    public TryBindCardResult getNeedTryBindCardResult(TryBindCardReq tryBindCardReq) {
        // 绑卡申请取数
        Map<String, Object> params = new HashMap<>();
        params.put("uid", tryBindCardReq.getUid());
        params.put("cardNo", tryBindCardReq.getCardNo());

        JSONObject data = obtainTryBindCardData(tryBindCardReq, params);

        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.TRY_BIND_CARD_REQ, JSONObject.toJSONString(tryBindCardReq));
        dataJson.put(GwParamKeyConstant.UID, tryBindCardReq.getUid());
        dataJson.put(GwParamKeyConstant.DATA, data);
        dataJson.put(GwParamKeyConstant.OPRATION_TYPE, bindCardService.alreadyBindCard(tryBindCardReq));
        return fundGatewayAdaptor.sendMsg(tryBindCardReq.getBank(), TransCodeEnum.NEED_TRY_BIND_CARD,
                JSONObject.toJSONString(dataJson), TryBindCardResult.class);
    }

    private String getFundUserId(String bank, JSONObject dataJson) {
        UserRegisterResult userRegisterResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.GET_OPENID, JSONObject.toJSONString(dataJson), UserRegisterResult.class);
        if (StatusEnum.SUCCESS.equals(userRegisterResult.getStatus())) {
            return userRegisterResult.getOpenId();
        }
        throw new CjjServerException(1001, "获取资方用户id异常");
    }


    /**
     * 换绑
     *
     * @param bank
     * @param validationLog
     * @return
     */
    public ChangeBindCardResult getChangeBindCardResult(String bank, ValidationLog validationLog) {
        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.CHANGE_BIND_CARD_REQ, JSONObject.toJSONString(validationLog));
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CHANGE_BIND_CARD, JSONObject.toJSONString(dataJson), ChangeBindCardResult.class);
    }

    public ConfirmBindCardResp confirmBindCard(ConfirmBindCardReq confirmBindCardReq) {
        // 绑卡默认成功，即不做处理，直接返回成功
        if (bindCardDefaultSuccess(confirmBindCardReq.getBank())) {
            return ConfirmBindCardResp.builder()
                    .result(TransResultStatus.SUCCESS.toString())
                    .message("成功")
                    .code("0000")
                    .build();
        }

        // 获取biz_key
        Map<String, String> confirmBindCardBsKeyMap = configs.getConfirmBindCardBsKey();
        String bsKey = confirmBindCardBsKeyMap.get(confirmBindCardReq.getBank());
        if (StringUtils.isEmpty(bsKey)) {
            bsKey = confirmBindCardBsKeyMap.get("DEFAULT");
        }

        // 业务流请求参数
        BizFlowReq<BindCardBo> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(bsKey);
        executeReq.setBizSerial(UUID.randomUUID().toString());

        // 数据输入项，与远程决策有关
        Map<String, Object> facts = Maps.newHashMap();
        executeReq.setFacts(facts);

        // 请求参数及处理过程中获取的参数
        BindCardBo bindCardBo = BindCardBo.builder()
                .bank(confirmBindCardReq.getBank())
                .bizSupport(BizSupportEnum.CONFIRM_BIND_CARD)
                .confirmBindCardReq(confirmBindCardReq)
                .build();
        executeReq.setRequestParam(bindCardBo);
        BizflowResp<BindCardBo> resp = bizFlowFactory.syncRunBizFlow(executeReq.getBizKey(), executeReq.getBizSerial(), executeReq.getFacts(), executeReq.getRequestParam());
        return resp.getRequestParam().getConfirmBindCardResp();
    }

    /**
     * 1.体系化取数(组装网关报文)
     * 2.发送报文，获取绑卡提交响应结果
     *
     * @param confirmBindCardReq
     * @return
     */
    public ConfirmBindCardResult getConfirmBindCardResult(ConfirmBindCardReq confirmBindCardReq, ValidationLog vLog) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(confirmBindCardReq.getUid()).bank(confirmBindCardReq.getBank())
                .assetId(confirmBindCardReq.getBank()).build());
        confirmBindCardReq.setBankAccountNo(creditInfo != null ? StringUtils.isBlank(creditInfo.getBankAccountNo())
                ? creditInfo.getCertNo() : creditInfo.getBankAccountNo() : null);

        // 绑卡确认取数
        Map<String, Object> params = CommonUtils.obj2Map(confirmBindCardReq);
        JSONObject data = obtainDataService.obtainData(confirmBindCardReq.getBank(), ObtainTypeEnum.CONFIRM_BIND_CARD, params);
        JSONObject selfJsonObject = obtainDataService.obtainDate(confirmBindCardReq.getBank(), ObtainTypeEnum.CONFIRM_BIND_CARD, confirmBindCardReq);
        if (data == null) {
            data = selfJsonObject;
        } else if (selfJsonObject != null) {
            data.putAll(selfJsonObject);
        }
        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, confirmBindCardReq.getUid());
        dataJson.put(GwParamKeyConstant.CONFIRM_BIND_CARD_REQ, JSONObject.toJSONString(confirmBindCardReq));
        dataJson.put(GwParamKeyConstant.VALIDATION_LOG, JSONObject.toJSONString(vLog));
        dataJson.put(GwParamKeyConstant.APPLY_NO, sequenceUtil.getSeqNo(confirmBindCardReq.getBank(), BizSupportEnum.TRY_BIND_CARD));
        dataJson.put(GwParamKeyConstant.SMS_CODE, confirmBindCardReq.getVcode());
        dataJson.put(GwParamKeyConstant.DATA, data);

        if (creditInfo != null) {
            dataJson.put(GwParamKeyConstant.CREDIT_INFO, JSON.toJSONString(creditInfo));
        }

        if (configs.getLendTrialNoRequiredBanks().contains(confirmBindCardReq.getBank())) {
            String loanTrialNo = lendTrialCacheService.getCachedLoanTrialNo(confirmBindCardReq.getBank(), confirmBindCardReq.getUid());
            if (StringUtils.isNotBlank(loanTrialNo)) {
                dataJson.put("loanTrialNo", loanTrialNo);
            }
        }

        StageOrder stageOrder = obtainStageOrderByExtParam(confirmBindCardReq);
        if (stageOrder != null) {
            dataJson.put(GwParamKeyConstant.STAGE_ORDER, JSON.toJSONString(stageOrder));
        }

        return fundGatewayAdaptor.sendMsg(confirmBindCardReq.getBank(), TransCodeEnum.CONFIRM_BIND_CARD,
                JSONObject.toJSONString(dataJson), ConfirmBindCardResult.class);
    }

    public ConfirmBindCardResult getChangeBindCardV2Result(ConfirmBindCardReq confirmBindCardReq, ValidationLog validationLog) {
        // 换卡自身取数
        JSONObject data = obtainDataService.obtainDate(confirmBindCardReq.getBank(), ObtainTypeEnum.CHANGE_BIND_CARD, confirmBindCardReq);

        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.CONFIRM_BIND_CARD_REQ, JSONObject.toJSONString(confirmBindCardReq));
        dataJson.put(GwParamKeyConstant.VALIDATION_LOG, JSONObject.toJSONString(validationLog));
        dataJson.put(GwParamKeyConstant.DATA, data);

        return fundGatewayAdaptor.sendMsg(confirmBindCardReq.getBank(), TransCodeEnum.CHANGE_BIND_CARD,
                JSONObject.toJSONString(dataJson), ConfirmBindCardResult.class);
    }
    /**
     * 绑卡结果查询
     *
     * @param confirmBindCardReq
     * @param vLog
     * @return
     */
    public ConfirmBindCardResult queryBindCardResult(ConfirmBindCardReq confirmBindCardReq, ValidationLog vLog) {
        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, confirmBindCardReq.getUid());
        dataJson.put(GwParamKeyConstant.CONFIRM_BIND_CARD_REQ, JSONObject.toJSONString(confirmBindCardReq));
        dataJson.put(GwParamKeyConstant.APPLY_NO, sequenceUtil.getSeqNo(confirmBindCardReq.getBank(), BizSupportEnum.TRY_BIND_CARD));
        dataJson.put(GwParamKeyConstant.VALIDATION_LOG, JSONObject.toJSONString(vLog));

        return fundGatewayAdaptor.sendMsg(confirmBindCardReq.getBank(), TransCodeEnum.BIND_CARD_QUERY,
                JSONObject.toJSONString(dataJson), ConfirmBindCardResult.class);

    }

    /**
     * 查询还款是否需要发送验证码
     *
     * @param repaySendSmsBo
     * @return
     */
    public TryBindCardResult queryRepayNeedSendSms(RepaySendSmsBo repaySendSmsBo) {
        return fundGatewayAdaptor.sendMsg(repaySendSmsBo.getBank(), TransCodeEnum.REPAY_NEED_SEND_SMS,
                JSONObject.toJSONString(repaySendSmsBo), TryBindCardResult.class);
    }

    /**
     * 查询借款是否需要发送验证码
     *
     * @param repaySendSmsBo
     * @return
     */
    public TryBindCardResult queryLendNeedSendSms(RepaySendSmsBo repaySendSmsBo) {
        return fundGatewayAdaptor.sendMsg(repaySendSmsBo.getBank(), TransCodeEnum.LEND_NEED_SEND_SMS,
                JSONObject.toJSONString(repaySendSmsBo), TryBindCardResult.class);
    }

    /**
     * 绑卡默认成功，即不做处理，直接返回成功
     *
     * @param bank 资方
     * @return 判断结果
     */
    private boolean bindCardDefaultSuccess(String bank) {
        List<String> bankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get(BIND_CARD_DEFAULT_SUCCESS))
                .orElse(new ArrayList<>());
        return CollectionUtils.isNotEmpty(bankList) && bankList.contains(bank);
    }

    /**
     * 绑卡申请前预查资方已绑卡列表，判断当前待绑卡号是否已经在列表中
     * 仅对配置 CommonConstant.CHECK_BOUND_BEFORE_BIND 白名单内的资方生效
     *
     * @param tryBindCardReq 绑卡申请请求
     * @return true 表示已绑，可跳过绑卡流程
     */
    private boolean alreadyBoundInRemoteList(TryBindCardReq tryBindCardReq) {
        String bank = tryBindCardReq.getBank();
        List<String> bankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get(CommonConstant.CHECK_BOUND_BEFORE_BIND))
                .orElse(Collections.emptyList());
        if (!bankList.contains(bank)) {
            return false;
        }

        String cardNo = tryBindCardReq.getCardNo();
        if (StringUtils.isBlank(cardNo)) {
            return false;
        }

        try {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(tryBindCardReq.getUid()).bank(bank).assetId(bank).build());
            if (creditInfo == null || StringUtils.isBlank(creditInfo.getRsv1())) {
                return false;
            }
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.CREDIT_APPLY_NO, creditInfo.getRsv1());
            // 翼支付等资方的请求脚本需要完整 creditInfo 取 creditNo 作为 customerNo
            dataJson.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
            // 配置白名单资方补借款试算流水号（请求脚本据此透传给资方）
            if (configs.getLendTrialNoRequiredBanks().contains(bank)) {
                String loanTrialNo = lendTrialCacheService.getCachedLoanTrialNo(bank, tryBindCardReq.getUid());
                if (StringUtils.isNotBlank(loanTrialNo)) {
                    dataJson.put("loanTrialNo", loanTrialNo);
                }
            }
            StageOrder stageOrder = obtainStageOrderByExtParam(tryBindCardReq);
            if (stageOrder != null) {
                dataJson.put(GwParamKeyConstant.STAGE_ORDER, JSON.toJSONString(stageOrder));
            }

            QueryBindCardResp queryBindCardResp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.BOUND_CARDLIST_QUERY,
                    JSONObject.toJSONString(dataJson), QueryBindCardResp.class);
            String uid = tryBindCardReq.getUid();
            // 与 FundCoreService.queryBindBank 保持一致的本地↔远程绑卡同步策略
            List<ValidationLog> validationSuccessLogs = validationLogService.queryValidationLogList(uid, bank);
            //接口返回空
            if (queryBindCardResp == null || CollectionUtils.isEmpty(queryBindCardResp.getEnableCardList())) {
                if (queryBindCardResp != null && CollectionUtils.isEmpty(queryBindCardResp.getEnableCardList())) {
                    //本地绑卡有记录
                    if (CollectionUtils.isNotEmpty(validationSuccessLogs)) {
                        //更新本地成功的卡记录为失败
                        validationLogService.updateOtherCardFailed(validationSuccessLogs);
                    }
                }
                return false;
            }
            //接口有返回
            //本地无绑卡记录,将银行卡绑卡记录到本地
            if (CollectionUtils.isEmpty(validationSuccessLogs)) {
                queryBindCardResp.getEnableCardList().forEach(e -> insertValidationLogSelective(e, uid, bank));
            } else {
                //更新本地成功的卡记录为失败
                validationSuccessLogs.forEach(e -> {
                    //本地成功的卡记录和返回的卡记录不同,将本地绑卡成功记录为失败
                    if (queryBindCardResp.getEnableCardList().stream().filter(bankCardDto -> e.getCardNo().equals(bankCardDto.getCardNo())).collect(Collectors.toList()).isEmpty()) {
                        ValidationLogExample example = new ValidationLogExample();
                        example.createCriteria().andIdEqualTo(e.getId());
                        ValidationLog validationLog = new ValidationLog();
                        validationLog.setStatus(ValidationLogStatus.FAILED.toString());
                        validationLogService.updateValidationByExample(validationLog, example);
                    }
                });
                queryBindCardResp.getEnableCardList().forEach(e -> {
                    if (validationSuccessLogs.stream().filter(v -> e.getCardNo().equals(v.getCardNo())).collect(Collectors.toList()).isEmpty()) {
                        insertValidationLogSelective(e, uid, bank);
                    }
                });
            }
            return queryBindCardResp.getEnableCardList().stream()
                    .anyMatch(c -> cardNo.equals(c.getCardNo()));
        } catch (Exception e) {
            log.warn("预查资方已绑卡列表异常，回退走常规绑卡流程, uid={}, bank={}",
                    tryBindCardReq.getUid(), bank, e);
            return false;
        }
    }

    /**
     * 保存资方返回卡数据 (与 FundCoreService.insertValidationLogSelective 行为一致)
     */
    private void insertValidationLogSelective(BankCardDto bankCardDto, String uid, String fund) {
        ValidationLog validationLog = new ValidationLog();
        validationLog.setStatus(ValidationLogStatus.SUCCESS.toString());
        validationLog.setBankName(bankCardDto.getBankName());
        validationLog.setCardNo(bankCardDto.getCardNo());
        validationLog.setCardType(bankCardDto.getType());
        validationLog.setCertificateNo(bankCardDto.getIdNo());
        validationLog.setBankInfo(bankCardDto.getBankCode());
        validationLog.setMobile(bankCardDto.getPhone());
        validationLog.setName(bankCardDto.getCardHolderName());
        validationLog.setFund(fund);
        validationLog.setUid(uid);
        validationLog.setMessage("资方返回绑卡数据成功");
        validationLogService.insertSelective(validationLog);
    }

    /**
     * 从绑卡申请扩展字段中按 orderNo 查询订单信息，用于透传给 fundgw 资方脚本。
     * extParam 缺失/无 orderNo/订单查不到/查询异常 时均返回 null，不影响主流程。
     */
    private StageOrder obtainStageOrderByExtParam(TryBindCardReq tryBindCardReq) {
        return obtainStageOrderByExtParam(tryBindCardReq.getExtParam(), tryBindCardReq.getUid(), tryBindCardReq.getBank());
    }

    private StageOrder obtainStageOrderByExtParam(ConfirmBindCardReq confirmBindCardReq) {
        return obtainStageOrderByExtParam(confirmBindCardReq.getExtParam(), confirmBindCardReq.getUid(), confirmBindCardReq.getBank());
    }

    private StageOrder obtainStageOrderByExtParam(Map<String, Object> extParam, String uid, String bank) {
        if (extParam == null) {
            return null;
        }
        Object orderNoObj = extParam.get(GwParamKeyConstant.ORDER_NO);
        if (orderNoObj == null) {
            return null;
        }
        String orderNo = orderNoObj.toString();
        if (StringUtils.isBlank(orderNo)) {
            return null;
        }
        try {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            if (stageOrder == null) {
                log.warn("绑卡 extParam 透传 orderNo={} 未查到订单, uid={}, bank={}",
                        orderNo, uid, bank);
            }
            return stageOrder;
        } catch (Exception e) {
            log.warn("绑卡按 orderNo={} 查询订单异常, uid={}, bank={}",
                    orderNo, uid, bank, e);
            return null;
        }
    }
}
