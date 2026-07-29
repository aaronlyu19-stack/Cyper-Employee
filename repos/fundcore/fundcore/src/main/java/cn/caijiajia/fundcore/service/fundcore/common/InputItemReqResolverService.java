package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.decisionflow.common.req.InputItemReq;
import cn.caijiajia.feignclient.focusloanengine.FocusLoanCutLineClient;
import cn.caijiajia.focusloancore.common.constant.CreditStrategySceneEnum;
import cn.caijiajia.focusloancore.common.req.CreditStrategyReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.mapper.LendAmountMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.lend.check.PreLendCheckFactory;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.impl.RateService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.riskcontrol.UniteRiskControlService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.LENDING;
import static cn.caijiajia.fundcore.enums.InputItemSupportEnum.*;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.SUCCESS;

/**
 * Created by huanghe on 2019/5/17.
 */

@Slf4j
@Service
public class InputItemReqResolverService {

    private static final String UID_STR = "uid";
    private static final String STAGE_STR = "stage";
    private static final String ASSET_ID = "assetId";
    private static final String COMMA = ",";

    private static final String HB_STATUS_STR = "hbStatus";

    public static final String REDIS_KEY = "fundcore:%s:%s:%s";

    @Autowired
    private List<SupportLendService> services;

    @Autowired
    private XishangSupportLendService xishangSupportLendService;

    @Autowired
    private Configs configs;
    @Autowired
    private LendAmountMapper lendAmountMapper;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private RateService rateService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private PreLendCheckFactory preLendCheckFactory;
    @Autowired
    private AccountLimitQueryService accountLimitQueryService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private CreditAccessService creditAccessService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FocusLoanCutLineClient focusLoanCutLineClient;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private UniteRiskControlService uniteRiskControlService;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    private static final List<InputItemSupportEnum> INPUT_ITEM_CREDIT_INFO = Lists.newArrayList(CREDIT_AMOUNT, CREDIT_AVAIL_AMOUNT,CREDIT_START,
           CREDIT_START_TIME, CREDIT_END_DATE, CREDIT_ACCOUNT_STATUS);

    public Map<String, Object> resolver(String bank, InputItemReq inputItemReq, InputItemSupportEnum supportEnum) {
        Map<String, Object> resultPrams = new HashMap<>(1);

        String assetId = inputItemReq.getRelatedValueMap().getOrDefault(ASSET_ID, bank);
        String uid = inputItemReq.getRelatedValueMap().get(UID_STR);
        CreditInfo info;
        if (ALL_CREDIT_INFO.equals(supportEnum)) {
            return queryCreditInputItem(inputItemReq, bank, assetId);
        }
        switch (supportEnum) {
            case SIGNED_CARD:
                makeUidISNotNUll(inputItemReq.getRelatedValueMap());
                List<ValidationLog> signedCards = validationLogService.getAllSuccessCardByUid(uid);
                StringBuilder sb = new StringBuilder();
                if (CollectionUtils.isNotEmpty(signedCards)) {
                    signedCards.forEach(s -> sb.append(s.getCardNo()).append(COMMA));
                }
                resultPrams.put(InputItemSupportEnum.SIGNED_CARD.getInputName(), 0 == sb.length() ? StringUtils.EMPTY : sb.deleteCharAt(sb.length() - 1).toString());
                break;
            case SIGNED_CARD_INFO:
                // 已签约卡
                makeUidISNotNUll(inputItemReq.getRelatedValueMap());
                resultPrams.put(InputItemSupportEnum.SIGNED_CARD_INFO.getInputName(), queryUserBindCards(uid));
                break;
            // 授信可用额度
            case CREDIT_AVAIL_AMOUNT:
                String creditAvailAmount = redisSerivce.get(covertRedisKey(CREDIT_AVAIL_AMOUNT.getInputName(), bank, uid, assetId));
                if (StringUtils.isNotBlank(creditAvailAmount)){
                    resultPrams.put(CREDIT_AVAIL_AMOUNT.getInputName(), Integer.valueOf(creditAvailAmount));
                    break;
                }
                info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(uid).bank(bank)
                        .assetId(assetId).build());
                if (info == null || !SUCCESS.toString().equals(info.getCreditStatus())) {
                    resultPrams.put(CREDIT_AVAIL_AMOUNT.getInputName(), 0);
                } else {
                    AccountInfoResp accountInfoResp = queryFundCreditAcctInfo(info);
                    resultPrams.put(CREDIT_AVAIL_AMOUNT.getInputName(), accountInfoResp == null ? info.getCreditAvailableLimit() : accountInfoResp.getAvailAmount());
                    creditAvailAmount = String.valueOf(resultPrams.get(CREDIT_AVAIL_AMOUNT.getInputName()));
                    // 设置缓存get
                    setCacheData(CREDIT_AVAIL_AMOUNT.getInputName(), bank, uid, creditAvailAmount, assetId);
                }
                break;
            // 资方授信有效期
            case CREDIT_START_TIME:
                // 优先从缓存读取
                String creditStartTime = redisSerivce.get(covertRedisKey(InputItemSupportEnum.CREDIT_START_TIME.getInputName(), DbKeyThreadlocalStore.getBankThreadLocal(), uid, assetId));
                if (StringUtils.isBlank(creditStartTime)) {
                    info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                            .uid(uid).bank(bank)
                            .assetId(assetId).build());
                    if (info != null && StatusEnum.SUCCESS.name().equals(info.getCreditStatus())) {
                        Date credtiTime = info.getCreditAt();
                        if (credtiTime == null) {
                            credtiTime = info.getCreatedAt();
                        }
                        creditStartTime = DateUtils.dateToString(credtiTime, DateStyle.YYYY_MM_DD);
                        // 设置缓存
                        setCacheData(InputItemSupportEnum.CREDIT_START_TIME.getInputName(), DbKeyThreadlocalStore.getBankThreadLocal(), uid, creditStartTime, assetId);
                    }
                }
                resultPrams.put(InputItemSupportEnum.CREDIT_START_TIME.getInputName(), creditStartTime);
                break;
            case CREDIT_ROUTING:
                info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(uid).bank(bank)
                        .assetId(assetId).build());
                resultPrams.put(InputItemSupportEnum.CREDIT_ROUTING.getInputName(), queryCreditMethod(bank, info) ? new Integer(1) : new Integer(0));
                break;
            // 用户借款年利率
            case LOAN_INTEREST_RATE:
                String loanInterestRate = redisSerivce.get(covertRedisKey(InputItemSupportEnum.LOAN_INTEREST_RATE.getInputName(), DbKeyThreadlocalStore.getBankThreadLocal(), uid, assetId));
                if (StringUtils.isBlank(loanInterestRate)) {
                    info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                            .uid(uid).bank(bank)
                            .assetId(assetId).build());
                    if (info == null || info.getFundInterestRate() != null) {
                        loanInterestRate = info == null ? BigDecimal.ZERO.toString() : info.getFundInterestRate().toString();
                    } else {
                        AnnualInterestReq annualInterestReq = AnnualInterestReq.builder().uid(uid)
                                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                                .stageTerm(Integer.parseInt(inputItemReq.getRelatedValueMap().get(STAGE_STR)))
                                .assetId(assetId)
                                .amount(0)
                                .build();
                        String fundInterestRate = rateService.getRate(annualInterestReq);
                        if (StringUtils.isNotBlank(fundInterestRate)) {
                            loanInterestRate = fundInterestRate;
                            creditInfoService.updateAccountStatusAndFundInterestRateById(info.getId(), null, new BigDecimal(fundInterestRate));
                            if (StringUtils.isNotBlank(fundInterestRate)) {
                                lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder()
                                        .fundInterestRate(new BigDecimal(fundInterestRate))
                                        .uid(uid)
                                        .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                                        .shareGroup(info.getShareGroup())
                                        .build());
                            }
                            setCacheData(InputItemSupportEnum.LOAN_INTEREST_RATE.getInputName(), DbKeyThreadlocalStore.getBankThreadLocal(), uid, loanInterestRate, assetId);
                        } else {
                            loanInterestRate = BigDecimal.ZERO.toString();
                        }
                    }
                }

                resultPrams.put(InputItemSupportEnum.LOAN_INTEREST_RATE.getInputName(), new BigDecimal(loanInterestRate));
                break;
            // 提现申请准入检测
            case LOAN_CHECK_ENABLE:
                String loanCheckEnableVal = redisSerivce.get(covertRedisKey(InputItemSupportEnum.LOAN_CHECK_ENABLE.getInputName(), DbKeyThreadlocalStore.getBankThreadLocal(), uid, assetId));
                if (StringUtils.isBlank(loanCheckEnableVal)) {
                    PreLendCheckResult preLendCheckResult = preLendCheckFactory.preLendCheckEnable(PreLendCheckBo.builder().bank(bank).uid(uid).dataJson(new JSONObject()).build());
                    if (preLendCheckResult != null) {
                        // 记录准入结果日志
                        transLogService.insertLoanCheckLog(uid, preLendCheckResult, bank);
                        setCacheData(InputItemSupportEnum.LOAN_CHECK_ENABLE.getInputName(), DbKeyThreadlocalStore.getBankThreadLocal(), uid, JSONObject.toJSONString(preLendCheckResult), assetId);
                        loanCheckEnableVal = JSONObject.toJSONString(preLendCheckResult);
                    }
                }
                log.info("LOAN_CHECK_ENABLE response:" + loanCheckEnableVal);
                resultPrams.put(InputItemSupportEnum.LOAN_CHECK_ENABLE.getInputName(), StringUtils.isBlank(loanCheckEnableVal) ? PreLendCheckResult.builder().refuseDesc("D#999").allowed(true).build() : JSONObject.parseObject(loanCheckEnableVal, PreLendCheckResult.class));
                break;
            case CREDIT_START:
                info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(uid).bank(bank)
                        .assetId(assetId).build());
                resultPrams.put(InputItemSupportEnum.CREDIT_START.getInputName(), info == null ? CreditStatusEnum.UNCREATED.toString() : info.getCreditStatus());
                break;
            case CREDIT_ACCOUNT_STATUS:
                String creditAccountStatus = redisSerivce.get(covertRedisKey(InputItemSupportEnum.CREDIT_ACCOUNT_STATUS.getInputName(), bank, uid, assetId));
                if (StringUtils.isNotBlank(creditAccountStatus)) {
                    resultPrams.put(InputItemSupportEnum.CREDIT_ACCOUNT_STATUS.getInputName(), Boolean.valueOf(creditAccountStatus));
                    break;
                }
                makeUidISNotNUll(inputItemReq.getRelatedValueMap());
                resultPrams.put(InputItemSupportEnum.CREDIT_ACCOUNT_STATUS.getInputName(),
                        checkCreditAccountStatus(uid, bank, null, null, assetId));
                creditAccountStatus = String.valueOf(resultPrams.get(InputItemSupportEnum.CREDIT_ACCOUNT_STATUS.getInputName()));
                // 设置缓存
                setCacheData(InputItemSupportEnum.CREDIT_ACCOUNT_STATUS.getInputName(), bank, uid, creditAccountStatus, assetId);
                break;
            case REAL_ACCOUNT_STATUS:
                makeUidISNotNUll(inputItemReq.getRelatedValueMap());
                resultPrams.put(inputItemReq.getItemKey(), queryRealAccountStatus(uid, bank, assetId));
                break;
            case REPAY_METHOD:
                makeUidISNotNUll(inputItemReq.getRelatedValueMap());
                resultPrams.put(inputItemReq.getItemKey(), queryRepayMethod(uid, bank, assetId));
                break;
            //是否支持借款
            case SUPPORTLEND:
                makeUidISNotNUll(inputItemReq.getRelatedValueMap());
                resultPrams.put(inputItemReq.getItemKey(), querySupportLend(uid, bank));
                break;
            case CAN_CREDIT_AGAIN:
                makeUidISNotNUll(inputItemReq.getRelatedValueMap());
                resultPrams.put(inputItemReq.getItemKey(), getCreditAgainResult(uid, bank));
                break;
            case CREDIT_AMOUNT:
                String creditAmount = redisSerivce.get(covertRedisKey(InputItemSupportEnum.CREDIT_AMOUNT.getInputName(), bank, uid, assetId));
                if (StringUtils.isNotBlank(creditAmount)) {
                    resultPrams.put(InputItemSupportEnum.CREDIT_AMOUNT.getInputName(), Integer.valueOf(creditAmount));
                    break;
                }
                info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(uid).bank(bank)
                        .assetId(assetId).build());
                if (info == null || !SUCCESS.toString().equals(info.getCreditStatus())) {
                    resultPrams.put(InputItemSupportEnum.CREDIT_AMOUNT.getInputName(), 0);
                } else {
                    AccountInfoResp accountInfoResp = queryFundCreditAcctInfo(info);
                    resultPrams.put(InputItemSupportEnum.CREDIT_AMOUNT.getInputName(), accountInfoResp == null ? info.getCreditLimit() : accountInfoResp.getApproveAmount());
                    creditAvailAmount = String.valueOf(resultPrams.get(InputItemSupportEnum.CREDIT_AMOUNT.getInputName()));
                    // 设置缓存
                    setCacheData(InputItemSupportEnum.CREDIT_AMOUNT.getInputName(), bank, uid, creditAvailAmount, assetId);
                }
                break;
            // 借款准入路由和授信路由获取资信策略数据
            case CREDIT_SPARKLING_RESULT:
                makeUidISNotNUll(inputItemReq.getRelatedValueMap());
                // fosunLoan获取资信数据
                // 判断轻资产或者重资产
                CreditStrategySceneEnum scene = CreditStrategySceneEnum.LIGHT_CREDIT_ROUTE.getDesc().equals(inputItemReq.getRelatedValueMap().get(CutLineConstant.SCENE_STR)) ? CreditStrategySceneEnum.LIGHT_CREDIT_ROUTE : CreditStrategySceneEnum.HEAVY_ROUTE_AD;
                resultPrams.put(InputItemSupportEnum.CREDIT_SPARKLING_RESULT.getInputName(), focusLoanCutLineClient.queryCreditStrategy(CreditStrategyReq.builder().uid(uid).channel(inputItemReq.getRelatedValueMap().get(CutLineConstant.CHANNEL_STR)).scene(scene).build()));
                break;
            case ALL_STAGE_ORDER:
                ArrayList<String> hbStatus = Optional.ofNullable(inputItemReq.getRelatedValueMap().get(HB_STATUS_STR))
                        .map(status -> status.split(",")).map(Lists::newArrayList).orElseGet(() -> Lists.newArrayList(LENDING.name()));
                List<StageOrder> stageOrders = stageOrderService.getOrderByUidAndHbStatus(uid, hbStatus);
                List<String> stageOrderNos = new ArrayList<>();
                if (!CollectionUtils.isEmpty(stageOrders)) {
                    stageOrderNos = stageOrders.stream().map(StageOrder::getStageOrderNo).collect(Collectors.toList());
                }
                resultPrams.put(InputItemSupportEnum.ALL_STAGE_ORDER.getInputName(), stageOrderNos);
                break;
            case CUT_LINT_CREDIT:
                // 判断当前用户授信是否走过断直连
                String cutLineCredit = redisSerivce.get(covertRedisKey(InputItemSupportEnum.CUT_LINT_CREDIT.getInputName(), bank, uid, assetId));
                if (StringUtils.isNotBlank(cutLineCredit)) {
                    resultPrams.put(InputItemSupportEnum.CUT_LINT_CREDIT.getInputName(), cutLineCredit);
                    break;
                }
                CreditInfoWithBLOBs creditInfoWithBLOBs = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                        .uid(uid).bank(bank)
                        .assetId(assetId).build());
                if (creditInfoWithBLOBs != null && StringUtils.isNotBlank(creditInfoWithBLOBs.getRequestInfo())) {
                    JSONObject cutLineJson = JSONObject.parseObject(creditInfoWithBLOBs.getRequestInfo());
                    String cutLineMode = cutLineJson.getOrDefault(CutLineConstant.CUT_LINE_MODE, "D#999").toString();

                    resultPrams.put(InputItemSupportEnum.CUT_LINT_CREDIT.getInputName(), cutLineMode);

                    // 设置缓存
                    setCacheData(InputItemSupportEnum.CUT_LINT_CREDIT.getInputName(), bank, uid, cutLineMode, assetId);
                }
                break;
            case CREDIT_PORTRAIT_PASS:
                // 查询用户准入结果
                String creditPortraitPass = redisSerivce.get(covertRedisKey(InputItemSupportEnum.CREDIT_PORTRAIT_PASS.getInputName(), bank, uid, assetId));
                if (StringUtils.isNotBlank(creditPortraitPass)) {
                    resultPrams.put(InputItemSupportEnum.CUT_LINT_CREDIT.getInputName(), creditPortraitPass);
                    break;
                }

                CreditPortraitStatusEnum creditPortraitStatusEnum = uniteRiskControlService.queryPortraitStatus(uid);
                creditPortraitPass = Optional.ofNullable(creditPortraitStatusEnum).orElse(CreditPortraitStatusEnum.UNKNOWN).name();
                resultPrams.put(InputItemSupportEnum.CREDIT_PORTRAIT_PASS.getInputName(), creditPortraitPass);
                // 设置缓存
                setCacheData(InputItemSupportEnum.CREDIT_PORTRAIT_PASS.getInputName(), bank, uid, creditPortraitPass, assetId);
                break;
            default:
                List<LendSuccessAmountBo> lendSuccessAmountBoList = lendAmountMapper.getLendSuccessTotalAmount(bank);
                for (LendSuccessAmountBo bo : lendSuccessAmountBoList) {
                    resultPrams.put(bo.getAssetId() + InputItemSupportEnum.DAY_TOTAL_AMOUNT.getInputName(), bo.getAmount());
                }
                List<String> assetids = configs.getBankAssetidList().get(bank);
                if (CollectionUtils.isNotEmpty(assetids)) {
                    for (String asset : assetids) {
                        if (!resultPrams.containsKey(asset + InputItemSupportEnum.DAY_TOTAL_AMOUNT.getInputName())) {
                            resultPrams.put(asset + InputItemSupportEnum.DAY_TOTAL_AMOUNT.getInputName(), 0);
                        }
                    }
                }
                return resultPrams;
        }
        return resultPrams;
    }

    private Map<String, Object> queryCreditInputItem(InputItemReq inputItemReq, String bank, String assetId) {
        Map<String, Object> resultPrams = new HashMap<>(6);
        String uid = inputItemReq.getRelatedValueMap().get(UID_STR);
        String creditInfoDataCache = redisSerivce.get(covertRedisKey(ALL_CREDIT_INFO.getInputName(), bank, uid, assetId));
        if (StringUtils.isNotBlank(creditInfoDataCache)) {
            resultPrams = JSON.parseObject(creditInfoDataCache, new TypeReference<Map<String, Object>>(){});
        } else {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(uid).bank(bank)
                    .assetId(assetId).build());
            String creditStatus = creditInfo == null ? CreditStatusEnum.UNCREATED.toString() : creditInfo.getCreditStatus();
            Integer creditLimit = 0;
            Integer availableLimit = 0;
            String creditEndTime = null;
            String creditStartTime = null;
            AccountInfoResp accountInfoResp = queryFundCreditAcctInfo(creditInfo);
            // 已经调用过接口，可直接用授信表里的数据
            creditInfo = accountInfoResp != null && SUCCESS.name().equals(creditStatus) ? creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(uid).bank(bank)
                    .assetId(assetId).build()) : creditInfo;

            if (SUCCESS.name().equals(creditStatus) && creditInfo != null) {
                creditLimit = creditInfo.getCreditLimit();
                availableLimit = creditInfo.getCreditAvailableLimit();
                creditEndTime = creditInfo.getRsv2();
                creditStartTime = DateUtils.dateToString(creditInfo.getCreditAt() == null ? creditInfo.getCreatedAt() : creditInfo.getCreditAt(), DateStyle.YYYY_MM_DD);
            }

            resultPrams.put(CREDIT_AVAIL_AMOUNT.getInputName(), availableLimit);
            resultPrams.put(CREDIT_START_TIME.getInputName(), creditStartTime);
            resultPrams.put(CREDIT_START.getInputName(), creditStatus);
            resultPrams.put(CREDIT_ACCOUNT_STATUS.getInputName(), checkCreditAccountStatus(uid, bank, accountInfoResp, creditInfo, assetId));
            resultPrams.put(CREDIT_AMOUNT.getInputName(), creditLimit);
            resultPrams.put(CREDIT_END_DATE.getInputName(), creditEndTime);
            setCacheData(ALL_CREDIT_INFO.getInputName(), bank, uid, JSONObject.toJSONString(resultPrams), assetId);
        }
        return resultPrams;
    }

    private boolean queryCreditMethod(String bank, CreditInfo info) {
        if (info == null) {
            return true;
        } else {
            if (CreditStatusEnum.SUCCESS.name().equals(info.getCreditStatus())) {
                JSONObject dataJson = new JSONObject();
                if (configs.getGetBankTokenInfo().containsKey(bank)) {
                    String accessToken = commonService.getAccessToken(bank);
                    if (StringUtils.isNotBlank(accessToken)) {
                        dataJson.put(GwParamKeyConstant.TOKEN, accessToken);
                    }
                }
                dataJson.put(GwParamKeyConstant.DATA, obtainDataService.obtainDate(DbKeyThreadlocalStore.getBankThreadLocal(), ObtainTypeEnum.LIMIT_QUERY, info));
                CreditAccountResult resp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(dataJson), CreditAccountResult.class);
                if (resp != null && StatusEnum.SUCCESS == resp.getStatus()) {
                    Integer accountStatus = Integer.valueOf(resp.getAccountStatus());
                    if (accountStatus.compareTo(1) == 0 || accountStatus.compareTo(4) == 0) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return true;
                }
            } else {
                Date lastForbiddenDay = DateUtils.addDay(info.getCreditAt() != null ? info.getCreditAt() : info.getCreatedAt(), Optional.ofNullable(bankInfoConfigs.getFundForbiddenConf().get(bank)).orElse(0));
                if (DateUtils.compareDate(lastForbiddenDay, new Date()) <= 0) {
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    /**
     * 检查是否可以单笔单批重新授信
     *
     * @param uid
     * @param bank
     * @return
     */
    private boolean getCreditAgainResult(String uid, String bank) {
        //如果授信状态非成功,拒绝再次授信
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(bank).build());
        if (Objects.isNull(creditInfo)) {
            return false;
        }
        //查询用户是否存在在途订单
        List<StageOrder> orders = stageOrderService.querySortStageOrderByUid(uid);
        //1.不存在订单记录,拒绝再次授信
        if (CollectionUtils.isEmpty(orders)) {
            return false;
        }
        //获取最新的订单记录
        StageOrder stageOrder = orders.get(0);
        //2.订单如果已结清,允许再次授信
        if (stageOrder.getFundStatus().equals(OrderStatusExEnum.PAY_OFF.toString())) {
            return true;
        }
        return false;
    }

    /**
     * 是否支持用户借款
     *
     * @param uid
     * @param bank
     * @return
     */
    private boolean querySupportLend(String uid, String bank) {
        BankEnum bankEnum = BankEnum.valueOf(bank);
        SupportLendService service = ServiceSupportUtils.getAnalysisService(services, bankEnum, xishangSupportLendService);
        return service.supportLend(bank, uid);
    }

    private Object queryRepayMethod(String uid, String bank, String assetId) {
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(uid, bank, TransType.CREDIT_ADMISSION.name());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID, uid);
        jsonObject.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
        String repayMethod = "";
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        //未授信成功用户
        if (creditInfo == null || SUCCESS != CreditStatusEnum.valueOf(creditInfo.getCreditStatus())) {
            return "";
        }
        try {
            CreditRealAccountResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.QUERY_REAL_ACCOUNT, jsonObject.toJSONString(), CreditRealAccountResult.class);
            if (result.getProductInfo().size() == 2) {
                repayMethod = RepayMethodEnum.ALL.toString();
            } else {
                repayMethod = convertRepayMethod(result.getProductInfo().get(0).getRepayMethod());
            }
            creditAccessService.updateRepayMethodById(creditPreInfo.getId(), repayMethod);
            return repayMethod;
        } catch (Exception e) {
            log.warn("查询实时账户接口失败");
        }
        return creditPreInfo.getRepayMethod();
    }

    private String convertRepayMethod(String repayMethod) {
        switch (repayMethod) {
            case "等额本金":
                return RepayMethodEnum.STANDARD.toString();
            case "等本等费":
                return RepayMethodEnum.FEE.toString();
            default:
                return RepayMethodEnum.STANDARD.toString();
        }
    }

    private String queryRealAccountStatus(String uid, String bank, String assetId) {
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(uid, bank, TransType.CREDIT_ADMISSION.name());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        //未授信成功用户
        if (creditPreInfo == null || creditInfo == null || SUCCESS != CreditStatusEnum.valueOf(creditInfo.getCreditStatus())) {
            return "";
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID, uid);
        jsonObject.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
        String realAccountStatus = AccountStatusEnum.NORMAL.toString();

        try {
            CreditRealAccountResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.QUERY_REAL_ACCOUNT, jsonObject.toJSONString(), CreditRealAccountResult.class);
            realAccountStatus = result.getRealAccountStatus();
            String dbAccountStatus = convertRealStatus(realAccountStatus);
            creditInfoService.updateAccountStatusAndFundInterestRateById(creditInfo.getId(), dbAccountStatus, null);
            return realAccountStatus;
        } catch (Exception e) {
            log.warn("查询实时账户接口失败");
        }
        return convertDbStatus(creditInfo.getAccountStatus());


    }

    private String convertDbStatus(String dbAccountStatus) {
        switch (dbAccountStatus) {
            case "0":
                return "ACTIVE";
            case "3":
                return "CLOSE";
            case "4":
                return "LOCK";
            default:
                return "ACTIVE";
        }
    }

    private String convertRealStatus(String realAccountStatus) {
        switch (realAccountStatus) {
            case "ACTIVE":
                return "0";
            case "CLOES":
                return "3";
            case "LOCK":
                return "4";
            default:
                return "";
        }
    }

    public String queryUserBindCards(String uid) {
        List<ValidationLog> validationLogs = validationLogService.getAllSuccessCardByUid(uid);
        if (CollectionUtils.isEmpty(validationLogs)) {
            return "";
        }
        List<String> bindCards = validationLogs.stream().filter(v -> StringUtils.isNotBlank(v.getCardNo())).map(ValidationLog::getCardNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bindCards)) {
            return "";
        }
        return String.join(",", bindCards);
    }

    private void makeUidISNotNUll(Map<String, String> relatedValueMap) {
        //因为有传送p_u是null情况这个处理下下
        if (!relatedValueMap.containsKey(UID_STR) && StringUtils.isNotBlank(ParameterThreadLocal.getUid())) {
            relatedValueMap.put(UID_STR, ParameterThreadLocal.getUid());
        }
        if (!(relatedValueMap.containsKey(UID_STR) && relatedValueMap.get(UID_STR) != null)) {
            throw new CjjServerException(ErrorResponse.INPUT_ITEM_INFO_NOT_FOUND_CODE, ErrorResponse.INPUT_ITEM_INFO_NOT_FOUND_MSG);
        }

    }

    /**
     * 设置缓存
     *
     * @param inputItemKey
     * @param bank
     * @param uid
     * @param cacheValue
     */
    public void setCacheData(String inputItemKey, String bank, String uid, String cacheValue, String assetId) {
        Integer cacheTime = configs.getInputItemKeyCacheTime().get(inputItemKey).get(bank);
        // 没有配置走默认的缓存时间
        if (cacheTime == null) {
            cacheTime = configs.getInputItemKeyCacheTime().get(inputItemKey).get("DEFAULT");
        }
        redisSerivce.set(covertRedisKey(inputItemKey, bank, uid, assetId), cacheValue, cacheTime, TimeUnit.MINUTES);

    }

    /**
     * 转换缓存的key
     *
     * @param inputItemName
     * @param bank
     * @param uid
     * @return
     */
    public String covertRedisKey(String inputItemName, String bank, String uid, String assetId) {
        if (StringUtils.isNotBlank(assetId)) {
            return String.format(ContractConstant.REDIS_KEY, bank + "-" + assetId, inputItemName, uid);
        }
        return String.format(ContractConstant.REDIS_KEY, bank, inputItemName, uid);
    }

    /**
     * 调用资方接口获取用户授信相关信息
     *
     * @param creditInfo
     * @return
     */
    public AccountInfoResp queryFundCreditAcctInfo(CreditInfo creditInfo) {
        AccountInfoResp accountInfo = null;
        try {
            if (creditInfo != null && SUCCESS.name().equals(creditInfo.getCreditStatus()) && fundGatewayAdaptor.getFundGwConfigByKey(creditInfo.getChannel(), TransCodeEnum.LIMIT_QUERY) != null) {
                accountInfo = accountLimitQueryService.getAccountInfo(creditInfo);
            }
        } catch (Exception e) {
            log.warn("获取资方账户信息异常",e);
        }

        return accountInfo;
    }

    /**
     * 校验用户授信账户状态是否为正常
     *
     * @param uid  用户 UID
     * @param bank 资方bank
     * @return true-正常，false-非正常
     */
    public boolean checkCreditAccountStatus(String uid, String bank, AccountInfoResp accountResp, CreditInfo info, String assetId) {
        CreditInfo creditInfo = info != null ? info : creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        if (Objects.isNull(creditInfo) || !StatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            return false;
        }
        AccountInfoResp accountInfoResp = accountResp != null ? accountResp : queryFundCreditAcctInfo(creditInfo);
        log.info("校验用户授信账户状态是否为正常，查询账户信息为，uid:{}，bank:{}，accountInfo:{}", uid, bank, JSON.toJSONString(accountInfoResp));

        if (Objects.isNull(accountInfoResp)) {
            return false;
        }
        String accountStatus = accountInfoResp.getAccountStatus();
        if (StringUtils.isNotBlank(accountStatus)) {
            return Objects.equals(AccountStatusEnum.NORMAL.getCode(), accountStatus);
        }
        if (StringUtils.isBlank(accountInfoResp.getRespInfo())) {
            return false;
        }
        try {
            accountStatus = (String) JSON.parseObject(accountInfoResp.getRespInfo()).get("acctStatus");
        } catch (Exception e) {
            log.warn("校验用户授信账户状态是否为正常，获取acctStatus异常，uid:{}，bank:{}，accountInfoResp:{}",
                    uid, bank, JSON.toJSONString(accountInfoResp), e);
            return false;
        }
        return Objects.equals(AccountStatusEnum.NORMAL.getCode(), accountStatus);
    }
}
