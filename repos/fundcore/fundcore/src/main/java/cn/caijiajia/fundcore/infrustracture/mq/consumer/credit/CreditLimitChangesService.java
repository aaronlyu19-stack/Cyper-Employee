package cn.caijiajia.fundcore.infrustracture.mq.consumer.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.AdjustCreditLimitReq;
import cn.caijiajia.fundcore.bo.common.CreditCommonReq;
import cn.caijiajia.fundcore.bo.common.CreditCommonResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundgw.CreditLimitAdjustQueryReq;
import cn.caijiajia.fundcore.bo.fundgw.CreditLimitAdjustReq;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.feign.riskaccountengine.FundCorerRiskAccountengineService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.cutline.CutLineTransService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreditLimitChangesService {

    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private Configs configs;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private CutLineTransService cutLineTransService;

    @Autowired
    private BankTokenService bankTokenService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private FundCorerRiskAccountengineService fundCorerRiskAccountengineService;


    private static final String NJBANK_SERIAL = "fundcore:njcbdocking:%s";

    /**
     * 南京银行，针对老docking的授信用户，触发授信额度的变更
     *
     * @param message
     */
    public void receiveNjBankCreditLimit(@Payload Object message) {
        try {
            log.info("收到南京银行额度更新消息 message={}", JSONObject.toJSONString(message));
            CreditInfo dockingInfo = JSONObject.parseObject(JSONObject.toJSONString(message), CreditInfo.class);
            String key = String.format(NJBANK_SERIAL, dockingInfo.getRsv3());
            String value = redisSerivce.get(key);
            if (StringUtils.isBlank(value)) {
                DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NJBANK.name());
                CreditInfoWithBLOBs localInfo = creditInfoService.queryCreditInfo(dockingInfo.getUid(), BankEnum.NJBANK.name());
                if (localInfo != null) {
                    Integer creditAvailableLimit = localInfo.getCreditAvailableLimit() + Integer.valueOf(dockingInfo.getRsv1());
                    CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
                    updateInfo.setId(localInfo.getId());
                    updateInfo.setCreditAvailableLimit(creditAvailableLimit > localInfo.getCreditLimit() ? localInfo.getCreditLimit() : creditAvailableLimit);
                    creditInfoService.updateByPrimaryKeySelective(updateInfo);
                    redisSerivce.set(key, JSONObject.toJSONString(message), 10, TimeUnit.MINUTES);
                }
            } else {
                log.info("{}该恢复额度的消息已处理", dockingInfo.getUid());
            }
        } catch (Exception ex) {
            log.warn("receiveNjBankCreditLimit error:" + JSONObject.toJSONString(message), ex);
            throw ex;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 接收队列中提额成功消息
     *
     * @param req
     */
    public void handAdjustCreditLimit(AdjustCreditLimitReq req) {
        try {
            if (StringUtils.isBlank(req.getUid())) {
                log.warn("CreditLimitChangesService  uid is null");
                return;
            }
            Map<String, Integer> bankMap = commonConfigs.getCreditLimitAdjustConfig();
            if (!bankMap.containsKey(req.getBank())) {
                log.warn("CreditLimitChangesService  该资方不支持调额");
                return;
            }

            // 多授信记录资方调额分开多次调用提额
            List<CreditInfo> creditInfoList = creditInfoService.queryCreditInfoMultipleByUid(req.getUid());
            if (CollectionUtils.isNotEmpty(creditInfoList)) {
                for (CreditInfo creditInfo : creditInfoList) {
                    if (!CreditInfoService.CREDIT_SUCCESS_STATUS.contains(creditInfo.getCreditStatus())) {
                        log.warn("CreditLimitChangesService 该{}未授信", req.getUid());
                        return;
                    }
                    // 获取当前额度节点所有的额度
                    List<GetLimitResp> limitRespList = fundCorerRiskAccountengineService.getCustomCreditLimitsByBizType(creditInfo.getUid(), getBusinessType(creditInfo));
                    if (CollectionUtils.isEmpty(limitRespList)) {
                        log.warn("CreditLimitChangesService 调用额度系统获取信息异常");
                        return;
                    }

                    // 获取额度最大的同步资方
                    GetLimitResp getLimitResp = limitRespList.stream().max(Comparator.comparingInt(GetLimitResp::getRiskCreditAcl)).get();

                    if (getLimitResp.getRiskCreditAcl() != null
                            && checkLocalLimit(creditInfo, getLimitResp)
                            && creditInfo.getCreditLimit() < bankMap.get(req.getBank())) {
                        Integer limitAmt = bankMap.get(req.getBank());
                        CreditCommonReq creditCommonReq = CreditCommonReq.builder().uid(req.getUid())
                                .bank(req.getBank())
                                .adjustCreditLimit(getLimitResp.getRiskCreditAcl() <= limitAmt ? getLimitResp.getRiskCreditAcl() : limitAmt)
                                .maxCreditlimit(limitAmt).build();
                        LendTransBo lendTransBo = buildLendTransBo(creditCommonReq, creditInfo, getLimitResp);
                        runCreditLimitChangesBizFlow(lendTransBo);
                    }
                }
            }

        } catch (Exception ex) {
            log.warn("CreditLimitChangesService error:" + JSONObject.toJSONString(req), ex);
            throw ex;
        }
    }

    /**
     * 获取额度产品类型
     * 一般重资产只需要HB_LV0即可
     * 重庆小贷需要LV1级的额度节点类型
     *
     * @param creditInfo
     * @return
     */
    private List<String> getBusinessType(CreditInfo creditInfo) {
        // 判断是否有产品分组
        List<String> shareGroupBusinessTypes = standardGrayChecker.queryAssetIdByShareGroup(creditInfo.getChannel(), creditInfo.getShareGroup());
        return CollectionUtils.isNotEmpty(shareGroupBusinessTypes)
                ? filterAssetId(creditInfo.getChannel(), shareGroupBusinessTypes) : Lists.newArrayList("HB_LV0");
    }

    /**
     * 剔除资金包
     *
     * @param channel
     * @param shareGroupBusinessTypes
     * @return
     */
    private List<String> filterAssetId(String channel, List<String> shareGroupBusinessTypes) {
        return shareGroupBusinessTypes.stream().filter(type -> !type.contains(channel)).collect(Collectors.toList());
    }

    /**
     * 校验是否所有调额都需要通知资方，包括调价、利率、调降等
     *
     * @param creditInfo
     * @param getLimitResp
     * @return
     */
    private boolean checkLocalLimit(CreditInfo creditInfo, GetLimitResp getLimitResp) {
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(creditInfo.getChannel());
        if (bankInfoConfig != null && bankInfoConfig.isAllAdjustLimitNeedNotify()) {
            return true;
        }
        return getLimitResp.getRiskCreditAcl() > creditInfo.getCreditLimit();
    }

    private LendTransBo buildLendTransBo(CreditCommonReq params, CreditInfo creditInfo, GetLimitResp getLimitResp) {
        LendForm lendForm = new LendForm();
        lendForm.setUid(params.getUid());
        lendForm.setBank(params.getBank());
        lendForm.setLimit(params.getAdjustCreditLimit());

        // 针对重资产，授信借款一个流程。找到第一笔订单
        StageOrder order = stageOrderService.getStageOrderBizSerial(creditInfo.getRsv3());
        if (order != null) {
            lendForm.setCreditCardNo(order.getLendCardNo());
            lendForm.setDebitCardNo(order.getLendCardNo());
            lendForm.setAssetId(order.getAssetId());
            lendForm.setStageOrderNo(order.getStageOrderNo());
            lendForm.setAmount(order.getAmount());
        }

        String seqNo = sequenceUtil.getSeqNo(params.getBank(), BizSupportEnum.PROMOTE_LIMIT);
        String bizSerial = UUID.randomUUID().toString();
        lendForm.setBizSerial(bizSerial);
        return LendTransBo.builder().bank(params.getBank())
                .lendProcess(LendProcessParam.builder()
                        .applyNo(seqNo)
                        .build())
                .lendForm(lendForm)
                .bank(lendForm.getBank())
                .shareGroup(creditInfo.getShareGroup())
                .assetId(lendForm.getAssetId())
                .bizSupport(BizSupportEnum.CREDIT_LIMIT_ADJUST)
                .dataJson(new JSONObject().fluentPut("promote_limit_applyNo", seqNo)).build();
    }

    private void runCreditLimitChangesBizFlow(LendTransBo lendTransBo) {
        Map<String, Object> facts = Maps.newHashMap();
        if (Optional.ofNullable(configs.getCutLineRequestModel().get(CutLineConstant.CUT_LINE_INCREASE_APPLY)).orElse(Lists.newArrayList()).contains(lendTransBo.getBank())) {
            facts.put("cutLineMode", YesNoEnum.YES.name());
        }
        log.info("CreditLimitChangesService  runCreditLimitChangesBizFlow {}", lendTransBo);
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), "fundcore_credit_limit_changes", lendTransBo.getLendForm().getBizSerial(), facts, lendTransBo);
    }

    /**
     * 调额调价接口
     *
     * @param req
     * @return
     */
    public StatusEnum adjustCreditLimit(CreditCommonReq req, LendTransBo lendTransBo) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        // 不存在授信信息
        // 授信状态不是成功状态
        // 当前时间在授信有效期后
        if (creditInfo == null || !CreditInfoService.CREDIT_SUCCESS_STATUS.contains(creditInfo.getCreditStatus()) ||
                DateUtils.compareDate(new Date(), DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD.getValue())) >= 0) {
            log.warn("授信信息异常");
            return StatusEnum.FAIL;
        }

        CreditLimitAdjustReq creditLimitAdjustReq = buildCreditLimitReq(req, creditInfo, lendTransBo);
        // 有token的资方
        if (configs.getGetBankTokenInfo().containsKey(lendTransBo.getBank())) {
            creditLimitAdjustReq.setToken(bankTokenService.getBankToken(lendTransBo.getBank()));
        }
        CreditCommonResult resp;

        if (Optional.ofNullable(configs.getCutLineRequestModel().get(CutLineConstant.CUT_LINE_INCREASE_APPLY)).orElse(Lists.newArrayList()).contains(req.getBank())
                && !Optional.ofNullable(configs.getCutLineRequestModel().get(CutLineConstant.CUT_LINE_SUBMIT_INFO)).orElse(Lists.newArrayList()).contains(req.getBank())) {
            resp = cutLineTransService.cutLineCreditLimit(lendTransBo.getLendForm(), JSONObject.parseObject(JSONObject.toJSONString(creditLimitAdjustReq)), BizSupportEnum.INCREASE, creditLimitAdjustReq.getApplyNo());
        } else {
            resp = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.CREDIT_LIMIT_ADJUST, JSONObject.toJSONString(creditLimitAdjustReq), CreditCommonResult.class);
        }

        lendTransBo.setCreditCommonResult(resp);
        return handAdjustCreditLimitResp(req, creditInfo, resp);

    }

    private CreditLimitAdjustReq buildCreditLimitReq(CreditCommonReq req, CreditInfo creditInfo, LendTransBo lendTransBo) {
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(req.getUid());
        JSONObject dataJson = obtainDataService.obtainDate(creditInfo.getChannel(), ObtainTypeEnum.CREDIT_LIMIT_ADJUST, creditInfo);
        if (dataJson != null) {
            req.getDataJson().putAll(dataJson);
        }

        return CreditLimitAdjustReq.builder()
                .applyNo(req.getApplyNo())
                .creditApplyNo(creditInfo.getRsv1())
                .creditInfo(creditInfo)
                .userInfo(UserApplyInfoResp.builder().name(userInfo.getName()).mobile(userInfo.getMobile())
                        .identAddress(userInfo.getIdentAddress())
                        .cardValidDateBegin(userInfo.getCardValidDateBegin())
                        .cardValidDateEnd(userInfo.getCardValidDateEnd())
                        .identificationNo(userInfo.getIdentificationNo()).auditMobile(userInfo.getAuditMobile()).build())
                .adjustCreditLimit(req.getAdjustCreditLimit())
                .merchantNo(configs.getBankMerchantNoConfig().get(req.getBank()))
                .channel(configs.getChannel().get(req.getBank()))
                .dataJson(req.getDataJson())
                .lendForm(lendTransBo.getLendForm())
                .cutLineMode(req.getCutLineMode())
                .build();
    }

    private StatusEnum handAdjustCreditLimitResp(CreditCommonReq req, CreditInfo creditInfo, CreditCommonResult resp) {
        StatusEnum statusEnum = StatusEnum.PROCESS;
        OperationLogDto operationLogDto = OperationLogDto.builder().uid(creditInfo.getUid()).
                fund(creditInfo.getChannel()).bizType(OperationLogBizTypeEnum.CREDIT_LIMIT_ADJUST).bizSerial(req.getApplyNo())
                .propertyName("credit_limit").beforeValue(String.valueOf(creditInfo.getCreditLimit()))
                .value(getAdjustLimit(req, resp)).dealType(AdjustLimitStatusEnum.UNKNOWN.getCode()).build();


        // 处理http超时，或者返回null的情况
        if (resp == null && !commonConfigs.getAdjustLimitRePushCode().containsKey(req.getBank())) {
            return StatusEnum.FAIL;
        }

        if (resp == null) {
            return statusEnum;
        }

        if (StatusEnum.SUCCESS.name().equals(resp.getStatus().name())) {
            //待资方回调成功后更新授信额度、可用额度
            operationLogDto.setDealType(AdjustLimitStatusEnum.APPLYING.getCode());
            statusEnum = StatusEnum.SUCCESS;
        } else if (!(commonConfigs.getAdjustLimitRePushCode().containsKey(req.getBank())
                && commonConfigs.getAdjustLimitRePushCode().get(req.getBank()).contains(resp.getRetCode()))) {
            //资方直接拒绝提额，数据不符合提额要求；
            operationLogDto.setDealType(AdjustLimitStatusEnum.FAIL.getCode());
            statusEnum = StatusEnum.FAIL;
        }

        if (Arrays.asList(AdjustLimitStatusEnum.APPLYING.getCode(), AdjustLimitStatusEnum.FAIL.getCode()).contains(operationLogDto.getDealType())) {
            operationLogService.saveLog(operationLogDto);
        }

        //保存调用资方调额调价记录
        return statusEnum;
    }

    /**
     * 优先已资方返回的额度为准，如果资方没有返回，已还呗提价的为准
     *
     * @param req
     * @param resp
     * @return
     */
    private String getAdjustLimit(CreditCommonReq req, CreditCommonResult resp) {
        Integer creditLimit = req.getAdjustCreditLimit();
        if (resp != null && resp.getCreditLimit() != null) {
            creditLimit = resp.getCreditLimit();
        }
        return String.valueOf(creditLimit);
    }


    /**
     * 调额调价结果查询
     *
     * @param req
     * @return
     */
    public StatusEnum queryCreditLimitAdjust(CreditCommonReq req) {

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(req.getUid()).bank(req.getBank()).shareGroup(req.getShareGroup())
                .assetId(req.getAssetId()).build());

        CreditLimitAdjustQueryReq limitAdjustQueryReq = CreditLimitAdjustQueryReq.builder()
                .applyNo(req.getApplyNo())
                .creditApplyNo(creditInfo.getRsv1())
                .creditNo(creditInfo.getCreditNo())
                .merchantNo(configs.getBankMerchantNoConfig().get(req.getBank()))
                .channel(configs.getChannel().get(req.getBank()))
                .dataJson(req.getDataJson())
                .build();

        OperationLogDto operationLogDto = operationLogService.getOperationLogByBizSerial(req.getApplyNo(), OperationLogBizTypeEnum.CREDIT_LIMIT_ADJUST.name());
        if (operationLogDto == null) {
            log.info("queryCreditLimitAdjust  applyNo不存在，{}", req.getApplyNo());
            return StatusEnum.FAIL;
        }

        if (AdjustLimitStatusEnum.SUCCESS.getCode().equals(operationLogDto.getDealType())) {
            return StatusEnum.SUCCESS;
        }

        CreditCommonResult resp;
        BankInfoConfig bankInfoConfig = Optional.ofNullable(bankInfoConfigs.getBankInfoConfig().get(creditInfo.getChannel())).orElseGet(BankInfoConfig::new);

        // 有token的资方
        if (configs.getGetBankTokenInfo().containsKey(req.getBank())) {
            limitAdjustQueryReq.setToken(bankTokenService.getBankToken(req.getBank()));
        }
        // 这边是判断，是否资方没有额度查询接口，以申请返回的结果为准
        if (bankInfoConfig.isCreditLimitStatusByApply()) {
            resp = CreditCommonResult.builder()
                    .status(req.getCreditCommonResult() != null ? req.getCreditCommonResult().getStatus() : StatusEnum.FAIL)
                    .creditLimit(req.getCreditCommonResult() != null ? req.getCreditCommonResult().getCreditLimit() : null)
                    .creditAvailableLimit(req.getCreditCommonResult() != null ? req.getCreditCommonResult().getCreditAvailableLimit() : null)
                    .build();
        } else {
            resp = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.CREDIT_LIMIT_ADJUST_QUERY,
                    JSONObject.toJSONString(limitAdjustQueryReq), CreditCommonResult.class);
        }

        if (resp != null && StatusEnum.SUCCESS.equals(resp.getStatus())) {
            operationLogDto.setDealType(AdjustLimitStatusEnum.SUCCESS.getCode());
            if (bankInfoConfig.isAllAdjustLimitNeedNotify() || Integer.parseInt(operationLogDto.getValue()) > creditInfo.getCreditLimit()) {
                Integer creditAvailableLimit = resp.getCreditAvailableLimit() != null ? resp.getCreditAvailableLimit() : creditInfo.getCreditAvailableLimit() + Integer.valueOf(operationLogDto.getValue()) - creditInfo.getCreditLimit();
                Integer creditLimit = resp.getCreditLimit() != null ? resp.getCreditLimit() : Integer.valueOf(operationLogDto.getValue());
                creditInfoService.updateLimitByAccountant(creditInfo, creditLimit, creditAvailableLimit);
                log.info("queryCreditLimitAdjust  applyNo:{}提额成功,creditAvailableLimit= {}", req.getApplyNo(), creditAvailableLimit);
                operationLogService.updateOperationLogByBizSerial(operationLogDto);
            } else {
                log.info("queryCreditLimitAdjust  applyNo:{}授信表额度大于调整额度，请重新核查后更新,aftAmt:{},curAmt:{}", req.getApplyNo(), operationLogDto.getValue(), creditInfo.getCreditLimit());
            }
            return StatusEnum.SUCCESS;
        }
        if (StatusEnum.FAIL.equals(resp.getStatus())) {
            operationLogDto.setDealType(AdjustLimitStatusEnum.FAIL.getCode());
            log.info("queryCreditLimitAdjust  applyNo:{}提额资方拒绝,retmsg= {}", req.getApplyNo(), resp.getRetMsg());
            operationLogService.updateOperationLogByBizSerial(operationLogDto);
            return StatusEnum.FAIL;
        }
        return StatusEnum.PROCESS;
    }

}



