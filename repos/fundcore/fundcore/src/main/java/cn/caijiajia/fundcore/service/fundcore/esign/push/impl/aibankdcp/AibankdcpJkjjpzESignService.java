package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.aibankdcp;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.FundConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.StageOrderExtendInfoMapper;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ESignSourceEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 个人借款借据凭证 bxyhdcp.jkjjpz
 */
@Slf4j
@Service
public class AibankdcpJkjjpzESignService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private Configs configs;

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;

    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private StageOrderExtendInfoMapper stageOrderExtendInfoMapper;
    @Autowired
    private FundConfigs fundConfigs;

    @Autowired
    private ObtainCardService obtainCardService;
    /**
     * 借款用途
     */
    public static Map<String, String> LOAN_USE = Maps.newHashMap();

    static {
        LOAN_USE.put("1", "装修");
        LOAN_USE.put("2", "婚庆");
        LOAN_USE.put("3", "旅游");
        LOAN_USE.put("4", "教育");
        LOAN_USE.put("5", "租房");
        LOAN_USE.put("6", "购车");
        LOAN_USE.put("7", "家电数码");
        LOAN_USE.put("8", "医疗");
    }

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        log.info("AibankdcpJkjjpzESignService请求参数:{}",JSONObject.toJSONString(lendTransBo));
        LendForm lendForm = lendTransBo.getLendForm();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo co = obtainCardService.getCardInfo(order.getLendCardNo());
        List<StagePlan> sp = stagePlanService.getStagePlanByStageOrderNo(lendForm.getStageOrderNo());

        Map<String, Object> params = Maps.newHashMap();
        // 期限
        params.put("stage", order.getTotalStage());
        // 每期还款日
        params.put("repaymentDay", DateUtils.getDay(sp.get(0).getRepayDate()));
        // 收款账户
        params.put("lendCardNo", co.getCardNo());
        // 开户行
        params.put("lendCardName", co.getBankName());
        // 签署日期
        params.put("signDay", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));

        // 用信流水号
        params.put("bizSerial", !Strings.isNullOrEmpty(lendTransBo.getLendApplyNo()) ? lendTransBo.getLendApplyNo() : order.getTransSerial());
        params.put("contractNoNew",!Strings.isNullOrEmpty(lendTransBo.getLendApplyNo()) ? lendTransBo.getLendApplyNo() : order.getTransSerial());
        // 借款人姓名
        params.put("userName", userInfo.getName());
        // 借款人身份证号
        params.put("userIdNo", userInfo.getIdentificationNo());

        // 贷款本金
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        // 大写金额
        params.put("capitalPrinciple", FeeToMaxUtils.change(Double.parseDouble(MoneyUtil.fen2YuanString(order.getAmount()))));
        // 小写金额
        params.put("principle",amount);

        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        // 实际放款日期
        Date actualLendDt = lendResult.getActualLendDt();
        // 实际放款日期
        params.put("loanStartDate", new SimpleDateFormat("yyyy年MM月dd日").format(actualLendDt));
        // 贷款到期日期，取分期计划中最后一期还款日
        if (CollectionUtils.isEmpty(lendForm.getPlanList())) {
            // LE 没传分期计划
            log.info("百信DCP协议没有传入分期计划，订单号 {}，流水号 {}", order.getStageOrderNo(), order.getBizSerial());
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
            StagePlan stagePlan = stagePlans.stream().max(Comparator.comparing(StagePlan::getRepayDate)).get();
            params.put("loanEndDate", new SimpleDateFormat("yyyy年MM月dd日").format(stagePlan.getRepayDate()));
        } else {
            StagePlanBo stagePlanBo = lendForm.getPlanList().stream().max(Comparator.comparing(StagePlanBo::getRepayDate)).get();
            params.put("loanEndDate", new SimpleDateFormat("yyyy年MM月dd日").format(stagePlanBo.getRepayDate()));
        }

        params.put("firstRepayDate",getFirstRepayDate(lendForm));

        String comUseType = lendForm.getComUseType();
        if (StringUtils.isBlank(comUseType)) {
            params.put("loanuse", "其他");
            params.put("loanUsage","其他");
        } else {
            String loanUse = LOAN_USE.get(comUseType);
            if (StringUtils.isBlank(loanUse)) {
                params.put("loanuse", "其他");
                params.put("loanUsage","其他");
            } else {
                params.put("loanuse", loanUse);
                params.put("loanUsage",loanUse);
            }
        }
        CardVo card = resourceMappingTool.getCardNo(lendForm.getDebitCardNo(), Lists.newArrayList(ESignSourceEnum.LEND_CARD));
        // 卡号
        params.put("cardNo", lendForm.getDebitCardNo());
        // 银行名称
        params.put("bankName", card.getBankName());
        // 放款卡号
        params.put("lendCardNo", lendForm.getDebitCardNo());

        Map<String, String> lprSwitch = configs.getLprSwitch();
        String aibankSwitch = lprSwitch.get("AIBANK");
        if (StringUtils.isNotBlank(aibankSwitch)
                && "1".equals(aibankSwitch)) {
            String interestRate = this.configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId());
            if(order!=null&&order.getFundInterestRate()!=null){
                interestRate=order.getFundInterestRate().toString();
            }
            params.put("feeRate", interestRate);
            // LPR浮动费率信息
            LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo("AIBANK");
            // 如果协议对账值表有值，取值表LPR信息
            if(commonConfigs.getOrderExtendSupport().contains(lendTransBo.getBank())) {
                StageOrderExtendInfo stageOrderExtendInfo = stageOrderExtendInfoMapper.getLprStageOrderExtendInfo(lendTransBo.getStageOrderNo());
                if(stageOrderExtendInfo!=null){
                    if(stageOrderExtendInfo.getBaseRate()!=null){
                        lprResult.setBaseRate(stageOrderExtendInfo.getBaseRate());
                    }
                    if(stageOrderExtendInfo.getPublishDate()!=null){
                        lprResult.setPublishDate(stageOrderExtendInfo.getPublishDate());
                    }
                }
            }
            // 发布日期
            String publishDate = lprResult.getPublishDate();
            params.put("publishDate", publishDate);
            // 基础费率
            String baseRateStr = lprResult.getBaseRate();
            BigDecimal baseRate = new BigDecimal(baseRateStr).multiply(new BigDecimal("100"));
            params.put("quotationrate", baseRate);
            // 浮动费率
            BigDecimal floatRate = new BigDecimal(interestRate).subtract(baseRate);
            params.put("interestrate", floatRate);
        }
        //对客利率
        params.put("irrFeeRate",String.valueOf(lendForm.getAnnualFeeRate()));
        // 新增货款利率
        String zjrcRate = order.getFundInterestRate().toPlainString();
        params.put("feeRate", zjrcRate);

        //担保公司
        LendRule lendRule = getLendRule(getConfigKey(lendTransBo.getBank(), lendTransBo.getAssetId()));
        params.put("guaranteeCpy", lendRule.getGuaranteeCompany());
        params.put("masterGuaranteeCpy",lendRule.getGuaranteeCompany());
        eSignMsg.setParam(params);
        return eSignMsg;
    }

    private String getFirstRepayDate(LendForm lendForm) {
        List<StagePlanBo> planList = lendForm.getPlanList();
        if (CollectionUtils.isEmpty(planList)) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(lendForm.getStageOrderNo());
            StagePlan stagePlan = stagePlans.stream().min(Comparator.comparing(StagePlan::getStageNo)).get();
            return DateUtils.convertDate(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD.getValue());
        }

        StagePlanBo stagePlanBo = planList.stream().min(Comparator.comparing(StagePlanBo::getStage)).get();
        return DateUtils.convertDate(stagePlanBo.getRepayDate(), DateStyle.YYYY_MM_DD.getValue());
    }


    //查询资金配置中心
    protected LendRule getLendRule(String key) {
        try {
            return this.fundConfigs.getLendRule().get(key);
        } catch (Exception e) {
            log.warn("查询资金配置中心异常,{}", key, e);
            return null;
        }
    }

    protected static String getConfigKey(String bank, String assetId) {
        if (StringUtils.isBlank(bank)) {
            log.warn("获取配置缺失bank字段");
            return null;
        }
        return new StringBuilder(bank).append("-").append(Optional.ofNullable(assetId).orElse(bank)).toString();
    }


}