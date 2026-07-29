package cn.caijiajia.fundcore.service.fundcore.esign;


import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.ProtocolParamReq;
import cn.caijiajia.bankgateway.common.resp.ProtocolParamResp;
import cn.caijiajia.contract.common.constant.ScenePeriodsEnum;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.contract.common.req.create.CommonContractCreatedV2Req;
import cn.caijiajia.contract.common.req.create.LendBankContractCreatedV2Req;
import cn.caijiajia.contract.common.resp.ContractCreatedResp;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.enums.EquityModelEnum;
import cn.caijiajia.esign.common.enums.JointModelEnum;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.contract.LendQueryContractPropertiesConst;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @desc ：协议服务 调用
 * @auth ：majc
 * @date ：2024/3/22
 **/
@Slf4j
@Component
public class ContractCallService {


    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;
    @Autowired
    private Configs configs;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private EquityOrderService equityOrderService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Autowired
    private FundConfigService fundConfigService;

    private static final String ALL = "ALL";

    private static final Integer SUCCESS_CODE = 100;

    public ContractCreatedResp bankContract(BankContractCreatedReq req) {
        return contractFeignClient.bankContract(req);
    }

    /**
     * 协议系统 v2版本的协议升成接口
     * <p>
     * 返回值重新构建为老版本响应，不影响上下游判断
     *
     * @param lendBankContractCreatedV2Req
     * @return
     */
    public ContractCreatedResp bankContractV2(LendBankContractCreatedV2Req lendBankContractCreatedV2Req) {
        try {
            log.info("ContractCallService,灰度协议迁移验证请求,{}", JSONObject.toJSONString(lendBankContractCreatedV2Req));
            ContractCreatedRespV2 respV2 = contractFeignClient.lendBankContractCreated(lendBankContractCreatedV2Req);
            log.info("ContractCallService,灰度协议迁移验证响应,{}", JSONObject.toJSONString(respV2));
            ContractCreatedResp contractCreatedResp = new ContractCreatedResp();
            contractCreatedResp.setReqSerial(respV2.getReqSerial());
            if (CollectionUtils.isNotEmpty(respV2.getSnapshotRespList())) {
                contractCreatedResp.setResCode(SUCCESS_CODE);
                contractCreatedResp.setContractList(respV2.getSnapshotRespList().stream().map(v -> {
                    ContractCreatedResp.ContractInfo contractInfo = new ContractCreatedResp.ContractInfo();
                    contractInfo.setBizSerial(v.getBizSerial());
                    contractInfo.setTemplateCode(v.getTemplateCode());
                    contractInfo.setContractPath(v.getContractPath());
                    contractInfo.setContractStatus(v.getStatus());
                    return contractInfo;
                }).collect(Collectors.toList()));
            }
            ;
            return contractCreatedResp;
        } catch (Exception e) {
            log.warn("ContractCallService,灰度协议迁移验证异常,{}", JSONObject.toJSONString(lendBankContractCreatedV2Req), e);
        }
        return null;
    }

    private static final List<String> REMOVE_SCENE = Arrays.asList(ScenePeriodsEnum.CREDIT_BANK.name(), ScenePeriodsEnum.LEND_BANK.name());

    /**
     * 判断是否命中灰度
     * 未命中，返回空
     * 命中则构建 v2版本的请求
     *
     * @param req
     * @param lendTransBo
     * @return
     */
    public LendBankContractCreatedV2Req buildV2Req(BankContractCreatedReq req, LendTransBo lendTransBo) {
        boolean gray = checkGray(req, lendTransBo);
        if (!gray) {
            return null;
        }
        LendBankContractCreatedV2Req v2Req = this.convertV2Req(req, lendTransBo);
        return v2Req;
    }

    /**
     * 协议V3版本空跑
     *
     * @param req
     * @param lendTransBo
     * @param dryRun
     * @return
     */
    public void buildV3DryRun(BankContractCreatedReq req, LendTransBo lendTransBo, boolean dryRun) {
        try {
            boolean dryRunFlag = dryRun || checkDryRun(req);
            if (!dryRunFlag) {
                return;
            }
            LendBankContractCreatedV2Req v2Req = this.convertV2Req(req, lendTransBo);
            log.info("ContractCallService-V3协议空跑生成请求参数,{}", JSONObject.toJSONString(v2Req));
            contractFeignClient.dryRunBankContractCreated(v2Req);
        } catch (Exception e) {
            log.warn("ContractCallService,协议迁移空跑验证异常,{},{}", JSONObject.toJSONString(lendTransBo.getStageOrderNo()), e);
        }
    }

    private LendBankContractCreatedV2Req convertV2Req(BankContractCreatedReq req, LendTransBo lendTransBo) {
        LendBankContractCreatedV2Req v2Req = new LendBankContractCreatedV2Req();
        v2Req.setReqSerial(req.getReqSerial());
        v2Req.setContractSerial(lendTransBo.getStageOrderNo());
        v2Req.setBizSerial(lendTransBo.getBizSerial());
        v2Req.setChannel(req.getChannel());
        v2Req.setBanks(Arrays.asList(req.getBank()));
        v2Req.setAssetIds(Arrays.asList(req.getAssetId()));
        v2Req.setBusinessModels(Arrays.asList(req.getBusinessModel()));
        v2Req.setGuaranteeModels(Arrays.asList(req.getGuaranteeModel()));
        v2Req.setBusinessType(req.getBusinessType());
        v2Req.setProductCd(req.getProductCd());
        v2Req.setSceneType(req.getSceneType());
        String scene = req.getScenePeriods().stream().filter(v -> !REMOVE_SCENE.contains(v)).findFirst().orElse(req.getScenePeriods().get(0));
        v2Req.setScenePeriod(scene);
        v2Req.setUid(req.getUid());
        v2Req.setSignDate(req.getSignDate());
        if (lendTransBo.isContractMigrate()) {
            v2Req.setGrayScale(true);
        }

        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(lendTransBo.getStageOrderNo());
        if (req.getCreditInfo() != null) {
            LendBankContractCreatedV2Req.CreditInfo creditInfo = new LendBankContractCreatedV2Req.CreditInfo();
            BeanUtils.copyProperties(req.getCreditInfo(), creditInfo);
            v2Req.setCreditInfo(creditInfo);
        }

        if (req.getLendInfo() != null) {
            LendBankContractCreatedV2Req.LendInfo lendInfo = new LendBankContractCreatedV2Req.LendInfo();
            BeanUtils.copyProperties(req.getLendInfo(), lendInfo);
            BankContractCreatedReq.LendInfo oldLendInfo = req.getLendInfo();
            if (oldLendInfo.getFeeRateInfo() != null) {
                LendBankContractCreatedV2Req.FeeRateInfo feeRateInfo = new LendBankContractCreatedV2Req.FeeRateInfo();
                BeanUtils.copyProperties(oldLendInfo.getFeeRateInfo(), feeRateInfo);
                BigDecimal irrFeeRate = new BigDecimal(feeRateInfo.getIrrFeeRate());
                BigDecimal irrFeeRate24 = new BigDecimal("23.99");
                feeRateInfo.setIrrFeeRate24(irrFeeRate.compareTo(irrFeeRate24) > 0 ? "23.99" : feeRateInfo.getIrrFeeRate());
                // 需要先判断资金配置中心的对客利率上限不为空，再走新的逻辑
                if (lendTransBo.getMaxFundInterestRate() != null) {
                    BigDecimal annualFeeRate = lendTransBo.getLendForm().getAnnualFeeRate();
                    annualFeeRate = annualFeeRate.compareTo(lendTransBo.getMaxFundInterestRate()) > 0 ? lendTransBo.getMaxFundInterestRate() : annualFeeRate;
                    feeRateInfo.setIrrFeeRateCap(annualFeeRate.setScale(2, RoundingMode.HALF_EVEN).toPlainString());
                    if (stageOrder.getGuaranteeFeePointcut() != null) {
                        feeRateInfo.setGuaranteeRateCap(annualFeeRate.subtract(stageOrder.getGuaranteeFeePointcut()).setScale(2, RoundingMode.HALF_EVEN).toPlainString());
                    }
                }
                //日罚息利率: 资金成本*1.5/360
                if (StringUtils.isNotEmpty(feeRateInfo.getFeeRate())) {
                    feeRateInfo.setPenaltyDailyRate(new BigDecimal(feeRateInfo.getFeeRate()).multiply(new BigDecimal("1.5")).divide(new BigDecimal("360"), 5, RoundingMode.DOWN).toString());
                }
                //新增对客担保费率协议参数
                if (StringUtils.isNotEmpty(oldLendInfo.getFeeRateInfo().getGuaranteeCutRate())) {
                    feeRateInfo.setGuaranteeRatePremium(String.valueOf(lendTransBo.getLendForm().getAnnualFeeRate().subtract(new BigDecimal(oldLendInfo.getFeeRateInfo().getGuaranteeCutRate())).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                    feeRateInfo.setGuaranteeRatePremium24(String.valueOf(lendTransBo.getLendForm().getAnnualFeeRate().subtract(new BigDecimal(oldLendInfo.getFeeRateInfo().getGuaranteeCutRate())).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                    if (lendTransBo.getLendForm().getAnnualFeeRate().compareTo(new BigDecimal(23.99)) > 0) {
                        feeRateInfo.setGuaranteeRatePremium24(String.valueOf(new BigDecimal(23.99).subtract(new BigDecimal(oldLendInfo.getFeeRateInfo().getGuaranteeCutRate())).setScale(2, BigDecimal.ROUND_HALF_EVEN)));
                    }
                }
                // 展示为数字，如对客利率23.99%、LPR利率3.85%，则基点=（35.99%-3.85%）/0.01%=3214"
                feeRateInfo.setIrrFeeRateFloatPoint24(irrFeeRate24.subtract(new BigDecimal(feeRateInfo.getLPRValue())).multiply(BigDecimal.valueOf(100)).setScale(0, BigDecimal.ROUND_HALF_UP).toString());

                if(stageOrder != null && stageOrder.getGuaranteeFeePointcut() != null){
                    //保费切割点月利率
                    feeRateInfo.setGuaranteeCutMonthlyRate(stageOrder.getGuaranteeFeePointcut().divide(new BigDecimal(12), 4, BigDecimal.ROUND_HALF_EVEN).toString());
                    //保费切割点日利率
                    feeRateInfo.setGuaranteeCutDailyRate(stageOrder.getGuaranteeFeePointcut().divide(new BigDecimal(360), 4, BigDecimal.ROUND_HALF_EVEN).toString());
                }

                // 违约金/罚息 年化与日化、资方对应费率（取数复用 queryProtocolParams，仅作用于V2协议请求）
                fillProtocolFeeRate(feeRateInfo, lendTransBo);

                lendInfo.setFeeRateInfo(feeRateInfo);
            }
            if (CollectionUtils.isNotEmpty(oldLendInfo.getStagePlanInfoList())) {
                List<LendBankContractCreatedV2Req.StagePlanInfo> stagePlanInfoList = new ArrayList<>();
                Integer repayAmountAll = 0;
                for (BankContractCreatedReq.StagePlanInfo oldStagePlanInfo : oldLendInfo.getStagePlanInfoList()) {
                    LendBankContractCreatedV2Req.StagePlanInfo stagePlanInfoV2 = new LendBankContractCreatedV2Req.StagePlanInfo();
                    BeanUtils.copyProperties(oldStagePlanInfo, stagePlanInfoV2);
                    if(Objects.nonNull(oldStagePlanInfo.getBankPlanTotalAmount())){
                        repayAmountAll += oldStagePlanInfo.getBankPlanTotalAmount();
                    }
                    stagePlanInfoList.add(stagePlanInfoV2);
                }
                //资方回灌的还款计划本息和，资金传参repayAmount，协议系统自行封装成参数repayAmountAll
                if(repayAmountAll > 0){
                    lendInfo.setRepayAmount(repayAmountAll);
                }
                lendInfo.setStagePlanInfoList(stagePlanInfoList);
            }
            if (lendInfo.getLoanStartDate() != null && lendInfo.getLoanEndDate() != null) {
                int daysBetween = DateUtils.getIntervalDays(lendInfo.getLoanStartDate(), lendInfo.getLoanEndDate());
                lendInfo.setLoanDurationDay(String.valueOf(daysBetween));
            }
            // 判断是否双担保
            FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(lendTransBo.getBank(), lendTransBo.getAssetId());
            FundBasicConfigModule fundBasicConfigModule = lendConfig.getFundBasicConfigModule();
            int lendAmount = oldLendInfo.getPrinciple() + oldLendInfo.getBankPlanInterestAll();
            int guaranteeFee24;
            int shuhefuwufeiall;
            if (Boolean.TRUE.equals(fundBasicConfigModule.getUseDoubleGuarantee())) {
                guaranteeFee24 = oldLendInfo.getGuaranteeFee24() != null ? oldLendInfo.getGuaranteeFee24() : 0;
                lendInfo.setLendAmountAndGuaranteeFee24(lendAmount + guaranteeFee24);
            } else {
                shuhefuwufeiall = oldLendInfo.getShuhefuwufeiall() != null ? oldLendInfo.getShuhefuwufeiall() : 0;
                lendInfo.setLendAmountAndGuaranteeFee24(lendAmount + shuhefuwufeiall);
            }
            //新增masterGuaranteeFee和unionGuaranteeFee
            if (oldLendInfo.getShuhefuwufeiall() != null && BankEnum.ZGCBANK.name().equals(lendTransBo.getBank())) {
                lendInfo.setMasterGuaranteeFee(new BigDecimal(String.valueOf(oldLendInfo.getShuhefuwufeiall())).multiply(new BigDecimal("0.2")).setScale(0, RoundingMode.HALF_UP).intValue());
                lendInfo.setUnionGuaranteeFee(oldLendInfo.getShuhefuwufeiall() - lendInfo.getMasterGuaranteeFee());
            }
            String bankLendContractNo = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getLendResult).map(QuotaHandleResult::getContractNo).orElse(null);
            if (bankLendContractNo != null) {
                lendInfo.setBankLendContractNo(bankLendContractNo);
            }

            if (BankEnum.FMBANK.name().equals(lendTransBo.getBank()) || BankEnum.FMXWDBANK.name().equals(lendTransBo.getBank())) {
                lendInfo.setBankLendContractNo(Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getLendResult).map(QuotaHandleResult::getLoanBizNo).orElse(null));
            }
            lendInfo.setAssetConsultingFee(getAmcFee(lendTransBo,stageOrder));

            v2Req.setLendInfo(lendInfo);
            BankContractCreatedReq.CardInfo cardInfo = req.getLendInfo().getCardInfo();
            if (cardInfo != null) {
                v2Req.setLendCardId(cardInfo.getLendCardId());
                v2Req.setRepayCardId(cardInfo.getRepayCardId());
                v2Req.setBindTime(cardInfo.getBindTime());
                v2Req.setBankSubAcctNo(cardInfo.getBankSubAcctNo());
            }
        }
        buildFundDefinedV2(v2Req, lendTransBo);

        LendForm lendForm = lendTransBo.getLendForm();

        // 联合贷处理模式
        jointLoanProcess(lendTransBo, lendForm, v2Req, scene);

        v2Req.setEquityModel(equityOrderService.ifUserEquity(lendTransBo) ? EquityModelEnum.HAS_EQUITY.toString() : EquityModelEnum.NO_EQUITY.toString());

        return v2Req;
    }

    /**
     * 填充协议费率参数：违约金/罚息 的年化与日化、资方对应费率。
     * <p>
     * 取数逻辑复用 {@link FundConfigService#queryProtocolParams}，BigDecimal 转 String 透传到协议系统。
     * 仅作用于 V2 协议请求，任何异常都不阻断协议生成，避免影响老流程。
     *
     * @param feeRateInfo V2 费率信息
     * @param lendTransBo  放款上下文
     */
    private void fillProtocolFeeRate(LendBankContractCreatedV2Req.FeeRateInfo feeRateInfo, LendTransBo lendTransBo) {
        try {
            ProtocolParamReq paramReq = new ProtocolParamReq();
            paramReq.setBank(lendTransBo.getBank());
            paramReq.setAssetId(lendTransBo.getAssetId());
            ProtocolParamResp resp = fundConfigService.queryProtocolParams(paramReq);
            if (resp == null) {
                return;
            }
            feeRateInfo.setDefaultFeeRuleYear(toPlainString(resp.getDefaultFeeRuleYear()));
            feeRateInfo.setDefaultFeeRuleDay(toPlainString(resp.getDefaultFeeRuleDay()));
            feeRateInfo.setPenaltyInterestRateYear(toPlainString(resp.getPenaltyInterestRateYear()));
            feeRateInfo.setPenaltyInterestRateDay(toPlainString(resp.getPenaltyInterestRateDay()));
            feeRateInfo.setFundDefaultFeeRuleYear(toPlainString(resp.getFundDefaultFeeRuleYear()));
            feeRateInfo.setFundPenaltyInterestRateYear(toPlainString(resp.getFundPenaltyInterestRateYear()));
            feeRateInfo.setFundMisusePenaltyInterestRateYear(toPlainString(resp.getFundMisusePenaltyInterestRateYear()));
        } catch (Exception e) {
            log.warn("ContractCallService,填充协议费率参数异常,bank:{},assetId:{}", lendTransBo.getBank(), lendTransBo.getAssetId(), e);
        }
    }

    private String toPlainString(BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }

    /**
     * 获取amc费用
     * @param lendTransBo 放款上下文
     * @param stageOrder 订单信息
     * @return
     */
    private Integer getAmcFee(LendTransBo lendTransBo,StageOrder stageOrder) {
        if (!ifAmc(stageOrder)) {
            return null;
        }
        if (stageOrder.getHbStatus().equals(StageOrderStatus.UNKNOWN.name())) {
            LendForm lendForm = Optional.ofNullable(lendTransBo.getLendForm()).orElse(new LendForm());
            List<StagePlanBo> planList = Optional.ofNullable(lendForm.getPlanList()).orElse(new ArrayList<>());
            return planList.stream().mapToInt(stagePlanBo -> Optional.ofNullable(stagePlanBo.getOrigAmcFee())
                    .orElse(0)).sum();
        }

        //amc费用
        if (stageOrder.getHbStatus().equals(StageOrderStatus.LENDING.name()) || stageOrder.getHbStatus().equals(StageOrderStatus.PAY_OFF.name())) {
            return resourceMappingTool.getAmcFee(lendTransBo.getUid(), lendTransBo.getStageOrderNo());

        }
        return null;
    }


    /**
     * 是否AMC
     *
     * @param stageOrder 订单
     * @return 返回是否
     **/
    private boolean ifAmc(StageOrder stageOrder) {
        try {
            if (stageOrder != null && StringUtils.isNotBlank(stageOrder.getExtend())) {
                OrderExtendBo orderExtendBo = JSONObject.parseObject(stageOrder.getExtend(), OrderExtendBo.class);
                return orderExtendBo.isWhetherAMC();
            }
            return false;
        } catch (Exception e) {
            log.warn("ContractCallService,ifAmc,异常,{}", JSONObject.toJSONString(stageOrder));
            return false;
        }
    }

    /**
     * 处理联合贷协议场景
     *
     * @param lendTransBo
     * @param lendForm
     * @param v2Req
     * @param scene
     */
    private void jointLoanProcess(LendTransBo lendTransBo, LendForm lendForm, LendBankContractCreatedV2Req v2Req, String scene) {
        // 判断是否联合贷
        v2Req.setJointModel(jointLoanService.isJointLoan(lendTransBo.getLendProcess(), lendForm) ? JointModelEnum.JOINT.name() : JointModelEnum.NOT_JOINT.name());
        if (JointModelEnum.JOINT.name().equals(v2Req.getJointModel()) && ScenePeriodsEnum.LEND_BANK_AS.name().equals(scene)) {
            // 放款成功后取子资方借据金额
            List<SubLoanReceipt> subLoanReceiptList = jointLoanService.querySubLoanReceipt(lendForm.getStageOrderNo(), lendForm.getBank());
            // 联合贷子资方的实际放款金额
            subLoanReceiptList.forEach(subLoanReceipt -> {
                if (BooleanUtils.isTrue(subLoanReceipt.getIsLeadBank())) {
                    v2Req.getLendInfo().setLeadBankPrincipal(subLoanReceipt.getSubFundLoanAmount());
                } else {
                    v2Req.getLendInfo().setJointBankPrincipal(subLoanReceipt.getSubFundLoanAmount());
                }
            });
        }
    }

    /**
     * 针对资方参数定制化逻辑
     *
     * @param
     * @param lendTransBo
     */
    private void buildFundDefinedV2(LendBankContractCreatedV2Req v2Req, LendTransBo lendTransBo) {
        // 后续如果有资方需要以资方个性化参数来作为协议参数，则以此该标准进行处理
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        if (lendResult == null || lendResult.getLendExtParam() == null) {
            return;
        }
        Map<String, String> lendExtParam = lendResult.getLendExtParam();
        if (lendExtParam.containsKey(LendQueryContractPropertiesConst.IRR_DAILY_FEE_RATE_24)) {
            LendBankContractCreatedV2Req.LendInfo lendInfo = v2Req.getLendInfo();
            LendBankContractCreatedV2Req.FeeRateInfo feeRateInfo = lendInfo.getFeeRateInfo();
            feeRateInfo.setIrrDailyFeeRate24(lendExtParam.get(LendQueryContractPropertiesConst.IRR_DAILY_FEE_RATE_24));
            lendInfo.setFeeRateInfo(feeRateInfo);
            v2Req.setLendInfo(lendInfo);
            return;
        }
    }

    /**
     * 校验 是否命中灰度
     *
     * @param req
     * @return
     */
    private boolean checkGray(BankContractCreatedReq req, LendTransBo lendTransBo) {
        try {
            Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
            if (!businessGrayBanks.containsKey(StandardBusinessTypeEnum.CONTRACT_MIGRATION.name())) {
                return false;
            }
            JSONObject jsonObject = businessGrayBanks.get(StandardBusinessTypeEnum.CONTRACT_MIGRATION.name());
            if (jsonObject == null) {
                return false;
            }
            if (jsonObject.containsKey(ALL)) {
                return true;
            }
            // 是否包含bank/assetId
            if (jsonObject.containsKey(req.getBank())) {
                // 取灰度的uid
                List<String> businessBankByUid = jsonObject.getJSONArray(req.getBank()).toJavaList(String.class);
                if (businessBankByUid.stream().anyMatch(v -> req.getUid().indexOf(v) == 0)) {
                    lendTransBo.setContractMigrate(true);
                }
                // uid为空，或者匹配上，在灰度内
                return CollectionUtils.isEmpty(businessBankByUid) || businessBankByUid.stream().anyMatch(v -> req.getUid().indexOf(v) == 0);
            }
        } catch (Exception e) {
            log.warn("ContractCallService,灰度协议迁移验证异常,{}", JSONObject.toJSONString(req), e);
        }
        return false;
    }


    /**
     * 校验是否需要空跑
     *
     * @param req
     * @return
     */
    private boolean checkDryRun(BankContractCreatedReq req) {
        JSONObject jsonObject = Optional.ofNullable(configs.getBusinessGrayBanks())
                .map(v -> v.get(StandardBusinessTypeEnum.CONTRACT_DRYRUN.name()))
                .orElse(null);
        if (jsonObject == null) {
            return false;
        }
        if (jsonObject.containsKey(req.getBank())) {
            // 取灰度的uid
            List<String> businessBankByUid = jsonObject.getJSONArray(req.getBank()).toJavaList(String.class);
            // uid不为空&&匹配上
            if (!CollectionUtils.isEmpty(businessBankByUid) && businessBankByUid.stream().anyMatch(v -> req.getUid().indexOf(v) == 0)) {
                return true;
            }
        }
        return false;
    }


    public ContractCreatedResp commonContractV2(CommonContractCreatedV2Req commonContractCreatedV2Req) {
        try {
            log.info("ContractCallService,资方绑卡协议迁移验证请求,{}", JSONObject.toJSONString(commonContractCreatedV2Req));
            ContractCreatedRespV2 respV2 = contractFeignClient.commonContractV2(commonContractCreatedV2Req);
            log.info("ContractCallService,资方绑卡协议迁移验证响应,{}", JSONObject.toJSONString(respV2));
            ContractCreatedResp contractCreatedResp = new ContractCreatedResp();
            contractCreatedResp.setReqSerial(respV2.getReqSerial());
            if (CollectionUtils.isNotEmpty(respV2.getSnapshotRespList())) {
                contractCreatedResp.setResCode(SUCCESS_CODE);
                contractCreatedResp.setContractList(respV2.getSnapshotRespList().stream().map(v -> {
                    ContractCreatedResp.ContractInfo contractInfo = new ContractCreatedResp.ContractInfo();
                    contractInfo.setBizSerial(v.getBizSerial());
                    contractInfo.setTemplateCode(v.getTemplateCode());
                    contractInfo.setContractPath(v.getContractPath());
                    contractInfo.setContractStatus(v.getStatus());
                    return contractInfo;
                }).collect(Collectors.toList()));
            }
            ;
            return contractCreatedResp;
        } catch (Exception e) {
            log.warn("ContractCallService,灰度协议迁移验证异常,{}", JSONObject.toJSONString(commonContractCreatedV2Req), e);
        }
        return null;
    }


}
