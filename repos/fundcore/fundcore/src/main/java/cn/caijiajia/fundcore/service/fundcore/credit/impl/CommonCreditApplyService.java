package cn.caijiajia.fundcore.service.fundcore.credit.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundgw.FundGwBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerInfoService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.cutline.CutLineTransService;
import cn.caijiajia.fundcore.service.cutline.ICommonCutLineModeService;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.CustomerLevelServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitCalService;
import cn.caijiajia.fundcore.service.fundcore.geo.GeoDataService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.FundStandardObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.*;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.bo.config.CreditLimitConfig.CAL_CREDIT_LIMIT;
import static cn.caijiajia.fundcore.constant.cutline.CutLineConstant.CUT_LINE_MODE;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.*;
import static cn.caijiajia.fundcore.service.fundcore.geo.GeoDataService.*;


/**
 * 通用授信申请服务实现类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 20:35
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonCreditApplyService implements ICreditApplyService {

    @Autowired
    private Configs configs;
    @Autowired
    private ObtainDataFlowService obtainDataService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private CreditLimitCalService creditLimitCalService;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;

    @Autowired
    private List<ICommonCutLineModeService> commonCutLineModeServices;

    @Autowired
    private CutLineTransService cutLineTransService;

    @Autowired
    private JointLoanService jointLoanService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private GrayReleaseService grayReleaseService;

    @Autowired
    private FundStandardObtainDataService fundStandardObtainDataService;

    @Autowired
    private GeoDataService geoDataService;

    @Autowired
    private RedisSerivce redisSerivce;

    /**
     * 最大授信额度
     */
    private static final BigDecimal MAX_CREDIT_LIMIT = new BigDecimal("5000000");

    /**
     * 支持所有资方
     *
     * @param bank 资方;
     * @return true：支持资方；false：不支持资方;
     */
    @Override
    public boolean supportBank(String bank) {
        return BankSupportEnum.YUECAI != BankSupportEnumUtils.getBankSupportEnum(bank)
                && BankSupportEnum.JDGOLDBAR != BankSupportEnumUtils.getBankSupportEnum(bank);
    }

    /**
     * 授信申请
     *
     * @param creditApplyInfo 授信申请请求参数
     * @return 授信申请返回结果
     */
    @Override
    public CreditApplyResult applyCredit(LendForm lendForm, CreditApplyInfoBo creditApplyInfo) {
        String cutLineMode = lendForm.getCutLineMode();
        JSONObject creditApplyJson = creditApplyInfo.getDataJson();
        // 断直连模式走不同实现
        if (StringUtils.isNotBlank(cutLineMode) && StringUtils.isNotBlank(lendForm.getExecuteMode())) {
            return ServiceSupportUtils.getCutLineAnalysisService(commonCutLineModeServices, BankEnum.valueOf(lendForm.getBank()), cutLineMode).applyCredit(lendForm, creditApplyInfo);
        }
        // 通过网关进行授信申请
        return getCreditApplyResultByFundGw(lendForm, creditApplyInfo, creditApplyJson);
    }

    /**
     * 通过网关进行授信申请
     *
     * @param lendForm
     * @param creditApplyInfo
     * @param creditApplyJson
     * @return
     */
    private CreditApplyResult getCreditApplyResultByFundGw(LendForm lendForm, CreditApplyInfoBo creditApplyInfo, JSONObject creditApplyJson) {
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();


        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
        dataJson.put(GwParamKeyConstant.ORDER_NO, orderNo);
        dataJson.put(GwParamKeyConstant.UID, uid);
        dataJson.put(GwParamKeyConstant.BANK, bankSupport);
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
        dataJson.put(GwParamKeyConstant.REQUEST_NO, creditApplyInfo.getApplyNo());
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditApplyInfo.getApplyNo());
        dataJson.put(GwParamKeyConstant.LINKED_TRANSFER_SEQ, creditApplyInfo.getLinkedTransferReq());
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
        dataJson.put(GwParamKeyConstant.TIMESTAMP,
                creditApplyInfo.getApplyDt() != null ?
                        String.valueOf(creditApplyInfo.getApplyDt().getTime())
                        : String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(GwParamKeyConstant.MAX_CREDIT_LIMIT, MAX_CREDIT_LIMIT);
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, creditApplyJson);
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, creditApplyInfo.getLendProcessParam());
        dataJson.put(TOKEN, creditApplyJson.getString(TOKEN));
        dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));
        dataJson.put(GwParamKeyConstant.IMAGE_INFO, creditApplyInfo.getUploadFaceImageInfoBo());
        dataJson.put(GwParamKeyConstant.CREDIT_MOBILE, creditApplyInfo.getCreditMobile());
        dataJson.put(GwParamKeyConstant.CREDIT_BIZ_DATE, creditApplyInfo.getCreditBizDate());
        // 只有联保或朴道才算断直连
        dataJson.put(GwParamKeyConstant.CUT_LINE_UNION_FLAG, StringUtils.isNotBlank(lendForm.getFundLendMode()) && Lists.newArrayList(CutLineModelEnum.CUT_LINE_MODE_UNION.name(), CutLineModelEnum.CUT_LINE_MODE.name()).contains(lendForm.getFundLendMode()));
        // 对客最大利率
        dataJson.put(MAX_FUND_INTEREST_RATE, creditApplyInfo.getMaxFundInterestRate());
        //查询订单信息塞到请求里
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        if (stageOrder != null) {
            dataJson.put(GwParamKeyConstant.STAGE_ORDER, stageOrder);
        }
        Optional.ofNullable(creditApplyInfo.getCreditApplyInvokeDate())
                .ifPresent(v -> dataJson.put(GwParamKeyConstant.CREDIT_APPLY_INVOKE_DATE,
                        DateUtils.dateToString(v, DateStyle.YYYYMMDD)));
        // 协议照片名称信息
        dataJson.put(CONTRACT_INFO, creditApplyInfo.getContractNameList());

        // 新客户中心用户数据
        dataJson.put(CUSTOMER_MAIN_INFO, fundCoreCustomerInfoService.queryCustomerMainInfo(uid));

        // 获取客户等级
        CustomerLevelBo customerLevelBo = CustomerLevelBo.build().setUid(uid).setBank(bankSupport);
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(bankSupport).getCustomerLevel(customerLevelBo);
        if (Objects.nonNull(customerLevelDto)) {
            dataJson.put(CUSTOMER_LEVEL, customerLevelDto.getCustomerLevel());
        }

        // 获取地理数据（IP 和 GPS）
        try {
            Map<String, Object> geoData = geoDataService.getRandomIpAndGpsByBank(bankSupport);
            if (geoData != null) {
                dataJson.put(DATA_KEY_CLIENT_IP_DATA, geoData.get(RESULT_KEY_IP));
                dataJson.put(DATA_KEY_GPS_DATA, geoData.get(RESULT_KEY_GPS));
                log.info("授信申请添加地理数据成功, orderNo={}, bank={}, province={}, city={}", orderNo, bankSupport, geoData.get(RESULT_KEY_PROVINCE), geoData.get(RESULT_KEY_CITY));

                // 将地理数据保存到 Redis，供放款阶段使用
                String geoDataRedisKey = String.format("fundcore:geo:data:%s:%s", bankSupport, orderNo);
                redisSerivce.set(geoDataRedisKey, JSONObject.toJSONString(geoData), 7, java.util.concurrent.TimeUnit.DAYS);
                log.info("授信地理数据已保存到Redis, key={}", geoDataRedisKey);
            }
        } catch (Exception e) {
            log.error("获取地理数据失败, orderNo={}, bank={}", orderNo, bankSupport, e);
        }

        // 断直连交易申请模式
        if (Objects.equals(lendForm.getFundLendMode(), CUT_LINE_MODE)
                && Optional.ofNullable(configs.getCutLineRequestModel().get(CutLineConstant.CUT_LINE_CREDIT_APPLY)).orElse(Lists.newArrayList()).contains(lendForm.getBank())) {
            return cutLineTransService.cutLineCreditApply(lendForm, dataJson, BizSupportEnum.CREDIT, creditApplyInfo.getApplyNo());
        }

        // 新的模式获取网关接口的实现
        if (standardGrayChecker.sendMessageGray(StandardBusinessTypeEnum.SEND_MESSAGE_GRAY.name(), TransCodeEnum.CREDIT_APPLY.name(),
                bankSupport, uid, lendForm.getAssetId())) {
            return sendFundGwMessage(creditApplyInfo, lendForm,
                    TransCodeEnum.CREDIT_APPLY, JSONObject.toJSONString(dataJson));
        }

        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(creditApplyInfo.getBank(), TransCodeEnum.CREDIT_APPLY,
                JSONObject.toJSONString(dataJson), CreditApplyResult.class);
    }

    /**
     * 授信申请通知
     *
     * @param
     * @return 授信申请返回结果
     */
    public CreditApplyResult applyCreditNotice(LendTransBo lendTransBo) {
        JSONObject creditApplyJson = lendTransBo.getDataJson();
        LendForm lendForm = lendTransBo.getLendForm();
        String bankSupport = lendForm.getBank();

        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();

        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));

        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));

        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, creditApplyJson);
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        if (lendTransBo.getLendProcess().getCreditResult() != null) {
            dataJson.put(GwParamKeyConstant.CREDIT_RESULT, JSONObject.toJSON(lendTransBo.getLendProcess().getCreditResult()));
        }

        dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId()));
        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.CREDIT_APPLY_NOTICE,
                JSONObject.toJSONString(dataJson), CreditApplyResult.class);
    }


    /**
     * 授信申请结果查询
     *
     * @param creditApplyInfoBo 授信申请查询参数
     * @return 授信申请结果
     */
    @Override
    public CreditApplyResult queryCreditApply(CreditApplyInfoBo creditApplyInfoBo) {
        String cutLineMode = creditApplyInfoBo.getLendForm().getCutLineMode();
        // 断直连模式走不同实现
        if (StringUtils.isNotBlank(cutLineMode) && StringUtils.isNotBlank(creditApplyInfoBo.getLendForm().getExecuteMode())) {
            return ServiceSupportUtils.getCutLineAnalysisService(commonCutLineModeServices, BankEnum.valueOf(creditApplyInfoBo.getLendForm().getBank()), cutLineMode).queryCreditApply(creditApplyInfoBo);
        }

        return getCreditApplyResultByFundGw(creditApplyInfoBo);
    }

    private CreditApplyResult getCreditApplyResultByFundGw(CreditApplyInfoBo creditApplyInfoBo) {
        String bank = creditApplyInfoBo.getBank();
        LendForm lendForm = creditApplyInfoBo.getLendForm();
        JSONObject creditApplyJson = JSONObject.parseObject(JSONObject.toJSONString(creditApplyInfoBo));
        JSONObject selfJsonObject = obtainDataService.obtainDate(creditApplyInfoBo.getBank(), ObtainTypeEnum.CREDIT_QUERY, creditApplyInfoBo);
        if (selfJsonObject != null) {
            creditApplyJson.putAll(selfJsonObject);
        }
        creditApplyJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        // 大多数情况下不需要使用值，所以判断下减少对sequence服务的调用-配置化？
        if (BankEnum.ZBANK.name().equals(creditApplyInfoBo.getBank())) {
            dataJson.put(GwParamKeyConstant.REQUEST_NO, sequenceUtil.getSeqNo(bank, BizSupportEnum.CREDIT_QUERY));
        }
        dataJson.put(GwParamKeyConstant.UID, creditApplyInfoBo.getUid());
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditApplyInfoBo.getApplyNo());
        dataJson.put(GwParamKeyConstant.MAX_CREDIT_LIMIT, MAX_CREDIT_LIMIT);
        dataJson.put(GwParamKeyConstant.ID_CARD_NO, creditApplyInfoBo.getIdCardNo());
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bank));
        dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(GwParamKeyConstant.DATA, creditApplyJson);
        dataJson.put(TOKEN, creditApplyInfoBo.getDataJson().getString(TOKEN));
        dataJson.put(OPEN_ID, creditApplyInfoBo.getLendProcessParam().getOpenId());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, creditApplyInfoBo.getLendProcessParam());
        dataJson.put(RC_ORDER_ID, creditApplyInfoBo.getDataJson().getString(RC_ORDER_ID));

        if (creditApplyInfoBo.getLendForm() != null) {
            dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(creditApplyInfoBo.getLendForm()));
        }

        // 联合贷调用网关
        if (standardGrayChecker.sendMessageGray(StandardBusinessTypeEnum.SEND_MESSAGE_GRAY.name(), TransCodeEnum.CREDIT_QUERY.name(),
                bank, lendForm.getUid(), lendForm.getAssetId())) {
            return sendFundGwMessage(creditApplyInfoBo, lendForm,
                    TransCodeEnum.CREDIT_QUERY, JSONObject.toJSONString(dataJson));
        }

        return fundGatewayAdaptor.sendMsg(creditApplyInfoBo.getBank(), TransCodeEnum.CREDIT_QUERY,
                JSONObject.toJSONString(dataJson), CreditApplyResult.class);
    }

    /**
     * 调用网关的新函数方式
     *
     * @param creditApplyInfoBo 授信申请BO
     * @param lendForm          授信放款请求参数
     * @param transCodeEnum     交易场景
     * @param reqStr            请求参数
     * @return 授信结果
     */
    private CreditApplyResult sendFundGwMessage(CreditApplyInfoBo creditApplyInfoBo,
                                                LendForm lendForm, TransCodeEnum transCodeEnum, String reqStr) {
        return fundGatewayAdaptor.sendMsgByFundGwBo(FundGwBo.builder()
                .bankCode(lendForm.getBank())
                .assetId(lendForm.getAssetId())
                .businessType(transCodeEnum)
                .isJointLoan(jointLoanService.isJointLoan(creditApplyInfoBo.getLendProcessParam(), lendForm))
                .jointLoanCurBank(creditApplyInfoBo.getLendProcessParam().getJointLoanCurBank())
                .build(), reqStr, CreditApplyResult.class);
    }

    /**
     * 授信体系化取数
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public JSONObject obtainData(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();

        // 体系化取数获取授信申请请求参数;
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        params.put("cardNo", lendForm.getDebitCardNo());
        params.put("bankId", lendForm.getBank());
        JSONObject jsonObject = obtainDataService.obtainData(bankSupport, ObtainTypeEnum.CREDIT, params);
        boolean isSrcbankCreditPortrait = BankEnum.SRCBANK.name().equalsIgnoreCase(lendForm.getBank()) && "fundcore_srcb_credit_portrait".equalsIgnoreCase(lendTransBo.getBiz_key());
        JSONObject selfJsonObject = null;
        if (!isSrcbankCreditPortrait) {
            selfJsonObject = obtainDataService.obtainDate(bankSupport, ObtainTypeEnum.CREDIT, lendTransBo);
        }

        if (jsonObject == null) {
            return selfJsonObject;
        }
        if (selfJsonObject == null) {
            return jsonObject;
        }
        jsonObject.putAll(selfJsonObject);
        jsonObject.put(CAL_CREDIT_LIMIT, creditLimitCalService.calLimit(bankSupport, jsonObject));
        return jsonObject;
    }

    /**
     * 授信体系化取数
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public JSONObject obtainDataByStrategy(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String bankSupport = lendForm.getBank();
        String assetId = lendForm.getAssetId();

        return grayReleaseService.execute(uid, bankSupport,assetId,
                () -> obtainDataByStrategyOld(lendTransBo, uid, lendForm, bankSupport),
                () -> obtainDataByStrategyNew(lendTransBo, lendForm),
                "标准流程授信取数-creditObtainDataByStrategy");
    }

    /**
     * 新版授信取数策略
     * 基于标准化配置进行动态取数，支持四种取数类型：RPC、FEATURE、MYSQL、SPEL
     *
     * @param lendTransBo 放款交易BO，包含业务场景、数据上下文等信息
     * @param lendForm 放款表单，包含用户uid、银行卡号、资方等基础信息
     * @return 取数结果JSONObject，包含授信申请所需的各项数据；如果配置不存在则返回null
     */
    private JSONObject obtainDataByStrategyNew(LendTransBo lendTransBo, LendForm lendForm) {
        JSONObject jsonObject = fundStandardObtainDataService.standardObtainDataByScene(lendTransBo.getBizSupport().name(), ObtainParamBo.builder()
                .uid(lendForm.getUid())
                .cardNo(lendForm.getDebitCardNo())
                .bank(lendForm.getBank())
                .assetId(lendForm.getAssetId())
                .lendAmount(lendForm.getAmount())
                .orderNo(lendForm.getStageOrderNo())
                .build());
        // 针对授信手机号的特殊处理
        if (jsonObject != null && jsonObject.containsKey("creditMobile")) {
            lendTransBo.getSparklingStrategyOutBo().getFundConfiguration().setCreditMobile(jsonObject.getString("creditMobile"));
        }
        return jsonObject;
    }


    private JSONObject obtainDataByStrategyOld(LendTransBo lendTransBo, String uid, LendForm lendForm, String bankSupport) {
        if (lendTransBo.getSparklingStrategyOutBo() == null || lendTransBo.getSparklingStrategyOutBo().getCreditDataFetch() == null) {
            return null;
        }

        // 体系化取数获取授信申请请求参数
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        params.put("cardNo", lendForm.getDebitCardNo());
        params.put("bankId", lendForm.getBank());

        SparklingStrategyOutBo.DataFetchConfig creditDataFetch = lendTransBo.getSparklingStrategyOutBo().getCreditDataFetch();
        JSONObject jsonObject = null;
        if (!CollectionUtils.isEmpty(creditDataFetch.getTemplateAndParamKeys())) {
            jsonObject = obtainDataService.obtainData(bankSupport, creditDataFetch.getTemplateAndParamKeys(), ObtainTypeEnum.CREDIT, params);
        }

        // 自定义取数
        JSONObject selfJsonObject = null;
        if (!CollectionUtils.isEmpty(creditDataFetch.getObtainDateExpressionBos())) {
            selfJsonObject = obtainDataService.obtainData(null, creditDataFetch.getObtainDateExpressionBos(), null, lendTransBo);
        }

        if (jsonObject == null) {
            return selfJsonObject;
        }
        if (selfJsonObject == null) {
            return jsonObject;
        }
        jsonObject.putAll(selfJsonObject);
        jsonObject.put(CAL_CREDIT_LIMIT, creditLimitCalService.calLimit(bankSupport, jsonObject));
        return jsonObject;
    }

    @Override
    public CreditApplyResult queryCreditLimit(CreditApplyInfoBo creditApplyInfo) {
        String bank = creditApplyInfo.getBank();
        // 使用spel表达式
        JSONObject creditLimitJson = obtainDataService.obtainDate(bank, ObtainTypeEnum.CREDIT_LIMIT_QUERY, creditApplyInfo);
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, creditApplyInfo.getUid());
        dataJson.put(GwParamKeyConstant.DATA, creditLimitJson);
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditApplyInfo.getApplyNo());
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CREDIT_LIMIT_QUERY,
                JSONObject.toJSONString(dataJson), CreditApplyResult.class);
    }

}
