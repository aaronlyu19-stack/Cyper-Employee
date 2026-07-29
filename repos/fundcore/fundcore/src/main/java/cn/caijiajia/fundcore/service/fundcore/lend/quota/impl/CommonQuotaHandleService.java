package cn.caijiajia.fundcore.service.fundcore.lend.quota.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundgw.FundGwBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.cutline.CutLineTransService;
import cn.caijiajia.fundcore.service.cutline.ICommonCutLineModeService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendTrialCacheService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.CustomerLevelServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.geo.GeoDataService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.FundStandardObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.AssetInfoThreadLocal;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.BankSupportEnumUtils;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.cutline.CutLineConstant.CUT_LINE_MODE;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;
import static cn.caijiajia.fundcore.service.fundcore.geo.GeoDataService.*;

/**
 * 通用额度支用Service
 *
 * @Author wangjingyuan
 * @Date 2019-05-12 15:40
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonQuotaHandleService implements IQuotaHandleService {

    @Autowired
    private Configs configs;
    @Autowired
    private ObtainDataFlowService obtainDataService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private LendLogService lendLogService;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;

    @Autowired
    private List<ICommonCutLineModeService> commonCutLineModeServices;

    @Autowired
    private CutLineTransService cutLineTransService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private JointLoanService jointLoanService;

    @Autowired
    private GrayReleaseService grayReleaseService;

    @Autowired
    private FundStandardObtainDataService fundStandardObtainDataService;

    @Autowired
    private GeoDataService geoDataService;

    @Autowired
    private RedisSerivce redisService;

    @Autowired
    private LendTrialCacheService lendTrialCacheService;

    /**
     * 不支持粤财资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    @Override
    public boolean supportBank(String bank) {
        return BankSupportEnum.YUECAI != BankSupportEnumUtils.getBankSupportEnum(bank) &&
                BankSupportEnum.JDGOLDBAR != BankSupportEnumUtils.getBankSupportEnum(bank);
    }

    /**
     * 通用额度支用
     *
     * @param lendForm          额度支用请求参数
     * @param quotaHandleInfoBo 额度支用参数
     * @return
     */
    @Override
    public QuotaHandleResult handleQuota(LendForm lendForm, QuotaHandleInfoBo quotaHandleInfoBo) {
        try {
            AssetInfoThreadLocal.setAssetIdThreadLocal(lendForm.getAssetId());
            String cutLineMode = lendForm.getCutLineMode();
            // 断直连模式走不同实现
            if (StringUtils.isNotBlank(cutLineMode) && StringUtils.isNotBlank(lendForm.getExecuteMode())) {
                return ServiceSupportUtils.getCutLineAnalysisService(commonCutLineModeServices, BankEnum.valueOf(lendForm.getBank()), cutLineMode).handleQuota(lendForm, quotaHandleInfoBo);
            }
            return getQuotaHandleResultByFundGw(lendForm, quotaHandleInfoBo);
        } finally {
            AssetInfoThreadLocal.clearAssetIdThreadLocal();
        }
    }

    /**
     * 网关调用获取额度支用结果
     *
     * @param lendForm          上下文
     * @param quotaHandleInfoBo 额度支用参数
     * @return 额度支用结果
     */
    private QuotaHandleResult getQuotaHandleResultByFundGw(LendForm lendForm, QuotaHandleInfoBo quotaHandleInfoBo) {
        JSONObject quotaInfos = quotaHandleInfoBo.getDataJson();
        String bank = quotaHandleInfoBo.getBank();
        String realAssetId = configs.getFundAssetId().get(lendForm.getAssetId());
        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        dataJson.put(GwParamKeyConstant.REAL_PROD, Strings.isNullOrEmpty(realAssetId) ? lendForm.getAssetId() : realAssetId);
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
        dataJson.put(GwParamKeyConstant.ORDER_NO, lendForm.getStageOrderNo());
        dataJson.put(GwParamKeyConstant.APPLY_NO, quotaHandleInfoBo.getApplyNo());
        dataJson.put(GwParamKeyConstant.UPLOAD_FACE_IMAGE_INFO_BO, quotaHandleInfoBo.getUploadFaceImageInfoBo());
        dataJson.put(GwParamKeyConstant.CREDIT_CONTRACT_NO, quotaHandleInfoBo.getCreditContractNo());
        dataJson.put(GwParamKeyConstant.LINKED_TRANSFER_SEQ, quotaHandleInfoBo.getTransferReq());
        dataJson.put(GwParamKeyConstant.ENTRUST_DT, quotaHandleInfoBo.getEntrustDt());
        dataJson.put(GwParamKeyConstant.UID, lendForm.getUid());
        dataJson.put(GwParamKeyConstant.BANK, bank);
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bank));
        dataJson.put(GwParamKeyConstant.TIMESTAMP,
                quotaHandleInfoBo.getApplyDt() != null ?
                        String.valueOf(quotaHandleInfoBo.getApplyDt().getTime())
                        : String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(GwParamKeyConstant.DOC_TIME, quotaHandleInfoBo.getDocTime());
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, quotaInfos);
        dataJson.put(GwParamKeyConstant.CREDIT_NO, quotaHandleInfoBo.getCreditApplyNo());
        dataJson.put(TOKEN, quotaInfos.getString(TOKEN));
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, quotaHandleInfoBo.getLendProcessParam());
        dataJson.put(GwParamKeyConstant.FUND_ORDER_NO, quotaHandleInfoBo.getFundOrderNo());
        dataJson.put(GwParamKeyConstant.CREDIT_CONTRACT_INFO, quotaHandleInfoBo.getCreditContractInfo());
        dataJson.put(GwParamKeyConstant.IMAGE_INFO, quotaHandleInfoBo.getUploadFaceImageInfoBo());
        // 根据资金成本获取key
        dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));

        // 只有联保或朴道才算断直连
        dataJson.put(GwParamKeyConstant.CUT_LINE_UNION_FLAG, StringUtils.isNotBlank(lendForm.getFundLendMode()) && Lists.newArrayList(CutLineModelEnum.CUT_LINE_MODE_UNION.name(), CutLineModelEnum.CUT_LINE_MODE.name()).contains(lendForm.getFundLendMode()));
        // 对客最大利率上现
        dataJson.put(GwParamKeyConstant.MAX_FUND_INTEREST_RATE, quotaHandleInfoBo.getMaxFundInterestRate());
        //联保-担保公司List
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(lendForm.getStageOrderNo());
        CreditInfo creditInfo = null;
        if (stageOrder != null) {
            dataJson.put(GwParamKeyConstant.EXTEND, stageOrder.getExtend());
            // 合作主体
            dataJson.put(GwParamKeyConstant.COLLABORATIVE_ENTITY, stageOrder.getCollaborativeEntity());
            // 保费切割点
            dataJson.put(GwParamKeyConstant.GUARANTEE_FEE_POINTCUT, stageOrder.getGuaranteeFeePointcut());
            creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId()).build());
        }


        List<String> onceCreditApply = configs.getOnceCreditApply();
        if (CollectionUtils.isEmpty(onceCreditApply)
                || !onceCreditApply.contains(bank)) {
            // 笔笔授信

            if (creditInfo != null && StringUtils.isNotEmpty(quotaHandleInfoBo.getCreditNo())) {
                creditInfo.setCreditNo(quotaHandleInfoBo.getCreditNo());
            }
        }

        if (creditInfo != null) {
            dataJson.put(GwParamKeyConstant.CREDIT_INFO, JSONObject.toJSON(creditInfo));
        }

        // 查询客户等级
        CustomerLevelBo customerLevelBo = CustomerLevelBo.build().setUid(lendForm.getUid()).setBank(bank);
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(bank).getCustomerLevel(customerLevelBo);
        if (Objects.nonNull(customerLevelDto) && StringUtils.isNotBlank(customerLevelDto.getCustomerLevel())) {
            dataJson.put(GwParamKeyConstant.CUSTOMER_LEVEL, customerLevelDto.getCustomerLevel());
        }

        // 获取地理数据（IP 和 GPS）
        // 优先从 Redis 读取授信阶段保存的地理数据，如果没有才重新获取
        try {
            String orderNo = lendForm.getStageOrderNo();
            String geoDataRedisKey = String.format("fundcore:geo:data:%s:%s", bank, orderNo);
            String geoDataJson = redisService.get(geoDataRedisKey);

            Map<String, Object> geoData = null;
            if (StringUtils.isNotBlank(geoDataJson)) {
                // 从 Redis 读取授信阶段的地理数据
                geoData = JSONObject.parseObject(geoDataJson, Map.class);
                // 使用后删除 Redis 中的数据
                redisService.delete(new String[]{geoDataRedisKey});
            } else {
                // Redis 中没有数据，重新获取
                geoData = geoDataService.getRandomIpAndGpsByBank(bank);
            }

            if (geoData != null) {
                dataJson.put(DATA_KEY_CLIENT_IP_DATA, geoData.get(RESULT_KEY_IP));
                dataJson.put(DATA_KEY_GPS_DATA, geoData.get(RESULT_KEY_GPS));
                log.info("额度支用添加地理数据成功, orderNo={}, bank={}, province={}, city={}",
                        orderNo, bank, geoData.get(RESULT_KEY_PROVINCE), geoData.get(RESULT_KEY_CITY));
            }
        } catch (Exception e) {
            log.error("获取地理数据失败, orderNo={}, bank={}", lendForm.getStageOrderNo(), bank, e);
        }

        // 放款申请需要试算流水号
        // 优先读 BO（放款前试算节点产出）；过渡期兜底读 Redis 缓存，待画布全量切到 v2 后由独立 patch 移除兜底。
        if (configs.getLendTrialNoRequiredBanks().contains(bank)) {
            String loanTrialNo = quotaHandleInfoBo.getLoanTrialNo();
            if (StringUtils.isBlank(loanTrialNo)) {
                loanTrialNo = lendTrialCacheService.getCachedLoanTrialNo(bank, lendForm.getUid());
            }
            if (StringUtils.isNotBlank(loanTrialNo)) {
                dataJson.put("loanTrialNo", loanTrialNo);
            }
        }

        // 断直连交易申请模式
        if (Objects.equals(lendForm.getFundLendMode(), CUT_LINE_MODE)
                && Optional.ofNullable(configs.getCutLineRequestModel().get(CutLineConstant.CUT_LINE_LEND_APPLY)).orElse(Lists.newArrayList()).contains(lendForm.getBank())) {
            return cutLineTransService.cutLineLendApply(lendForm, dataJson, BizSupportEnum.LEND, quotaHandleInfoBo.getApplyNo());
        }

        // 联合贷调用网关
        if (standardGrayChecker.sendMessageGray(StandardBusinessTypeEnum.SEND_MESSAGE_GRAY.name(), TransCodeEnum.QUOTA_HANDLE.name(),
                bank, lendForm.getUid(), lendForm.getAssetId())) {
            return fundGatewayAdaptor.sendMsgByFundGwBo(FundGwBo.builder()
                    .bankCode(bank)
                    .assetId(lendForm.getAssetId())
                    .businessType(TransCodeEnum.QUOTA_HANDLE)
                    .isJointLoan(jointLoanService.isJointLoan(quotaHandleInfoBo.getLendProcessParam(), lendForm))
                    .jointLoanCurBank(quotaHandleInfoBo.getLendProcessParam().getJointLoanCurBank())
                    .build(), JSONObject.toJSONString(dataJson), QuotaHandleResult.class);
        }

        // 网关调用
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.QUOTA_HANDLE,
                JSONObject.toJSONString(dataJson), QuotaHandleResult.class);
    }

    /**
     * 放款体系化取数
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public JSONObject obtainData(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        return grayReleaseService.execute(lendForm.getUid(), lendForm.getBank(), lendForm.getAssetId(),
                () -> obtainDataOld(lendTransBo),
                () -> obtainDataNew(lendTransBo), "老流程放款取数-lendStandardObtainData");
    }

    private JSONObject obtainDataNew(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        return fundStandardObtainDataService.standardObtainDataByScene(BizSupportEnum.LEND.name(), ObtainParamBo.builder()
                .uid(lendForm.getUid())
                .bank(lendForm.getBank())
                .assetId(lendForm.getAssetId())
                .cardNo(lendForm.getDebitCardNo())
                .lendAmount(lendForm.getAmount())
                .orderNo(lendForm.getStageOrderNo())
                .build());
    }

    private JSONObject obtainDataOld(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String bank = lendForm.getBank();

        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        boolean supportDebitCard = lendLogService.supportDebitCard(bank);
        String lendCardNo = supportDebitCard ? lendForm.getDebitCardNo() : lendForm.getCreditCardNo();
        params.put("cardNo", lendCardNo);
        params.put("creditCardNo", lendForm.getCreditCardNo());
        JSONObject obtainDataJson = obtainDataService.obtainData(bank, ObtainTypeEnum.QUOTA, params);
        JSONObject selfJson = obtainDataService.obtainDate(bank, ObtainTypeEnum.QUOTA, lendTransBo);
        if (obtainDataJson == null) {
            return selfJson;
        }
        if (selfJson == null) {
            return obtainDataJson;
        }
        obtainDataJson.putAll(selfJson);
        return obtainDataJson;
    }

    /**
     * 放款体系化取数-策略版
     * 通过灰度发布服务控制新老版本切换
     *
     * @param lendTransBo 放款交易BO
     * @return 取数结果
     */
    @Override
    public JSONObject obtainDataByStrategy(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String bankSupport = lendForm.getBank();
        String assetId = lendForm.getAssetId();

        return grayReleaseService.execute(uid, bankSupport, assetId,
                () -> obtainDataByStrategyOld(lendTransBo, lendForm),
                () -> obtainDataByStrategyNew(lendTransBo, lendForm),
                "标准流程放款取数-lendObtainDataByStrategy");
    }

    /**
     * 新版放款取数策略
     * 基于标准化配置进行动态取数，支持四种取数类型：RPC、FEATURE、MYSQL、SPEL
     *
     * @param lendTransBo 放款交易BO，包含业务场景、数据上下文等信息
     * @param lendForm 放款表单，包含用户uid、银行卡号、资方等基础信息
     * @return 取数结果JSONObject，包含放款所需的各项数据；如果配置不存在则返回null
     */
    private JSONObject obtainDataByStrategyNew(LendTransBo lendTransBo, LendForm lendForm) {
        return fundStandardObtainDataService.standardObtainDataByScene(lendTransBo.getBizSupport().name(), ObtainParamBo.builder()
                .uid(lendForm.getUid())
                .cardNo(lendForm.getDebitCardNo())
                .bank(lendForm.getBank())
                .assetId(lendForm.getAssetId())
                .lendAmount(lendForm.getAmount())
                .orderNo(lendForm.getStageOrderNo())
                .build());
    }

    /**
     * 老版放款取数策略
     * 基于策略配置进行取数，兼容旧版逻辑
     *
     * @param lendTransBo 放款交易BO
     * @param lendForm 放款表单
     * @return 取数结果
     */
    private JSONObject obtainDataByStrategyOld(LendTransBo lendTransBo, LendForm lendForm) {
        if (lendTransBo.getSparklingStrategyOutBo() == null || lendTransBo.getSparklingStrategyOutBo().getLendDataFetch() == null) {
            return null;
        }

        String uid = lendForm.getUid();
        String bank = lendForm.getBank();

        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        params.put("cardNo", lendForm.getCreditCardNo());
        params.put("creditCardNo", lendForm.getCreditCardNo());

        SparklingStrategyOutBo.DataFetchConfig lendDataFetch = lendTransBo.getSparklingStrategyOutBo().getLendDataFetch();
        JSONObject obtainDataJson = null;
        if (!CollectionUtils.isEmpty(lendDataFetch.getTemplateAndParamKeys())) {
            obtainDataJson = obtainDataService.obtainData(bank, lendDataFetch.getTemplateAndParamKeys(), ObtainTypeEnum.QUOTA, params);
        }

        JSONObject selfJson = null;
        if (!CollectionUtils.isEmpty(lendDataFetch.getObtainDateExpressionBos())) {
            selfJson = obtainDataService.obtainData(null, lendDataFetch.getObtainDateExpressionBos(), null, lendTransBo);
        }
        if (obtainDataJson == null) {
            return selfJson;
        }
        if (selfJson == null) {
            return obtainDataJson;
        }
        obtainDataJson.putAll(selfJson);
        return obtainDataJson;
    }

    /**
     * 取loan试算计划
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public JSONObject loanTrial(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        Integer amount = lendForm.getAmount();
        String bizType = lendForm.getBizType();
        Integer totalStage = lendForm.getTotalStage();
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        params.put("principal", amount);
        params.put("businessType", bizType);
        params.put("totalStage", totalStage);
        params.put("bank", lendForm.getBank());
        return obtainDataService.obtainData(lendForm.getBank(), ObtainTypeEnum.LOAN_TRIAL, params);
    }
}
