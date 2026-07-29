package cn.caijiajia.fundcore.service.duesettlement;

import cn.caijiajia.accountingconfig.workshop.AccountBillClient;
import cn.caijiajia.accountingconfig.workshop.req.fund.FundAccountConfigReq;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.FundAccountConfigElementObject;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.bo.duesettlement.DueSettlementBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.amazonaws.util.StringInputStream;
import com.google.common.base.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengxiaojie
 */
@Service
public class GetAndUploadDueSettlementDataService {

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private DueSettlementService dueSettlementService;

    @Autowired
    private OssService ossService;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    @Autowired
    private AccountBillClient accountBillClient;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    private static final String FOCUS_ASSETID_PREFIX = "FOCUS_ASSETID_";

    private Logger logger = LoggerFactory.getLogger(getClass());

    public void getAndUploadDueSettlementDataToOSS(DueSettlementRequest dueSettlementRequest) {

        if (Strings.isNullOrEmpty(dueSettlementRequest.getOssPath())) {
            dueSettlementRequest.setOssPath("fundwall/compensatory_buyback_plan_data/file/%s");
        }


        // 可以使用多线程遍历
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(dueSettlementRequest.getBank());
            DueSettlementBo dueSettlementBo = new DueSettlementBo();
            dueSettlementBo.setBank(dueSettlementRequest.getBank());
            if (dueSettlementRequest.getExecDate() == null) {
                dueSettlementBo.setExecDate(DateUtils.addDay(DateUtils.atZeroOfDay(new Date()), -1));
            } else {
                dueSettlementBo.setExecDate(DateUtils.stringToDate(dueSettlementRequest.getExecDate(), DateStyle.YYYY_MM_DD));
            }

            // 设置文件路径
            String filePath = String.format(dueSettlementRequest.getOssPath(), DateUtils.dateToString(dueSettlementBo.getExecDate(), DateStyle.YYYYMMDD));

            // 读取资金配置中心新还款环节
            FundsPartner fundsPartner = fundConfigService.getEffectiveFundsPartner(dueSettlementRequest.getBank());

            String assetId = fundsPartner.getAssetId();
            if (bankInfoConfigs.getDueSettleEffectiveDateConfig() != null && bankInfoConfigs.getDueSettleEffectiveDateConfig().containsKey(FOCUS_ASSETID_PREFIX + dueSettlementRequest.getBank())) {
                assetId = bankInfoConfigs.getDueSettleEffectiveDateConfig().get(FOCUS_ASSETID_PREFIX + dueSettlementRequest.getBank()).get(0);
            }
            logger.info("查询资金配置中心资方与assetId是{},{}，根据bank取assetId得到的是{}", dueSettlementRequest.getBank(), assetId, fundsPartner.getAssetId());
            FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(dueSettlementRequest.getBank(), assetId);
            if (fundConfigFundRepayRule == null) {
                logger.warn("获取新还款环节配置为空", String.join("-", dueSettlementRequest.getBank(), assetId));
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "获取资金配置为空");
            }

            // 推送时间
            String incomePushDeadlineTime = fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineTime();
            dueSettlementBo.setPushNotifyEndTime(incomePushDeadlineTime);

            // 如果特殊资方配置中包含当前资方，则根据账务规则生效日，按【分期创建时间区间】分段查询多次。
            // 配置 dueSettleEffectiveDateConfig.get(bank) = 生效日列表（内部会去重+升序）[D0, D1, ... D(n-1)]，切成 n+1 段：
            //   段0：created_at <  D0           → 取生效日(D0-1)版本（首次变更前的老版本，可能是最初上线版）
            //   段i：D(i-1) <= created_at < Di  → 取生效日(D(i-1))版本
            //   段n：created_at >= D(n-1)       → 取生效日(D(n-1))版本（最新版本）
            // 账务车间按"生效日 ≤ 传入日期 的最近版本"取版，故段0用 D0-1 把时点卡在首次变更之前；其余段用左边界生效日。
            // 注：边界 SQL 为左闭右开（created_at >= 下界 and created_at < 上界），多段拼接天然不重不漏；n=1 时与旧的两段逻辑等价。
            List<String> effectiveDateList = bankInfoConfigs.getDueSettleEffectiveDateConfig() == null ? null
                    : bankInfoConfigs.getDueSettleEffectiveDateConfig().get(dueSettlementRequest.getBank());
            if (effectiveDateList != null && !effectiveDateList.isEmpty()) {
                List<Date> boundaries = effectiveDateList.stream()
                        .map(s -> DateUtils.stringToDate(s, DateStyle.YYYY_MM_DD))
                        .distinct().sorted().collect(Collectors.toList());
                int n = boundaries.size();
                for (int i = 0; i <= n; i++) {
                    Date lower = i == 0 ? null : boundaries.get(i - 1);   // created_at >= lower（首段无下界）
                    Date upper = i == n ? null : boundaries.get(i);       // created_at <  upper（末段无上界）
                    Date versionDate = i == 0 ? DateUtils.addDay(boundaries.get(0), -1) : boundaries.get(i - 1);
                    dueSettlementBo.setStagePlanCreatAtGreaterThan(lower);
                    dueSettlementBo.setStagePlanCreatAtLessThan(upper);
                    generateDateAndFile(dueSettlementBo, dueSettlementRequest.getBank(), assetId, versionDate, filePath);
                }
            } else {
                generateDateAndFile(dueSettlementBo, dueSettlementRequest.getBank(), assetId, null, filePath);
            }

        } catch (Exception e) {
            logger.error("生成资方应代偿应回购文件出错", e);
        }

}

    private void generateDateAndFile(DueSettlementBo dueSettlementBo, String bank, String assetId, Date effectiveDate, String filePath) throws Exception {
        // 读取账务中心，获取代偿、回购的天数
        dueSettlementBo.setTriggerDays(getTriggerDays(bank, assetId, effectiveDate));

        // 从数据库查询可用数据 将配置转换为时间，方便底层mysql数据查询
        dueSettlementBo.setStartRepayDate(DateUtils.addDay(dueSettlementBo.getExecDate(), -(dueSettlementBo.getTriggerDays() + 1)));
        dueSettlementBo.setEndRepayDate(DateUtils.addDay(dueSettlementBo.getExecDate(), -dueSettlementBo.getTriggerDays()));

        // 获取用户未还款的分期计划
        List<StagePlan> dueSettlementPlans = dueSettlementService.getDueSettlementPlan(dueSettlementBo);
        logger.info("查询资方应结待计算分期，条件是【{}】，结果是【{}】", JSON.toJSONString(dueSettlementBo), JSON.toJSONString(dueSettlementPlans));
        // 根据分期计划生成文件
        String content = generateFileRecord(dueSettlementPlans);
        // 传至OSS
        InputStream is = new StringInputStream(content);
        ossService.uploadFile(bucketName, filePath + "/" + bank + System.currentTimeMillis(), is, "text/csv");
        logger.info("应结待计算分期文件上传成功, 资方{}，笔数：{}", bank, dueSettlementPlans.size());
    }

    /**
     * 获取代偿、回购 触发的天数
     * @param bank
     * @param assetId
     * @param effectiveDate
     * @return
     */
    private Integer getTriggerDays(String bank, String assetId, Date effectiveDate) {
        FundAccountConfigReq fundAccountConfigReq = FundAccountConfigReq.builder()
                .bank(bank).assetId(assetId)
                .build();
        if (effectiveDate != null) {
            fundAccountConfigReq.setEffectiveDate(effectiveDate);
        }
        logger.info("调用账务车间查询参数{},{}", JSON.toJSONString(fundAccountConfigReq), DateUtils.dateToString(effectiveDate, DateStyle.YYYY_MM_DD));
        FundAccountConfigElementObject fundAccountConfigElementObject = accountBillClient.queryFundAccountConfig(fundAccountConfigReq);
        if (fundAccountConfigElementObject == null) {
            logger.warn("获取账务配置为空", String.join("-", bank, assetId, effectiveDate != null ? DateUtils.dateToString(effectiveDate, DateStyle.YYYY_MM_DD) : ""));
            // 如果为空走一个兜底的配置，不传时间
            fundAccountConfigElementObject = accountBillClient.queryFundAccountConfig(FundAccountConfigReq.builder()
                    .bank(bank).assetId(assetId)
                    .build());
            if (fundAccountConfigElementObject == null) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "获取账务配置为空");
            }
        }

        if (Boolean.TRUE.equals(fundAccountConfigElementObject.getSupportOverdueCompensation())) {
            return Integer.parseInt(fundAccountConfigElementObject.getCompensationTime().getOverDueTime());
        } else {
            return Integer.parseInt(fundAccountConfigElementObject.getBuyBackTimeOverDue().getOverDueTime());
        }
    }

    private String generateFileRecord(List<StagePlan> stagePlanList) {
        StringBuilder content = new StringBuilder();
        for (StagePlan stagePlan : stagePlanList) {
            content.append(stagePlan.getStageOrderNo())
                    .append(",")
                    .append(stagePlan.getStageNo())
                    .append(",")
                    .append(stagePlan.getStagePlanNo())
                    .append(",")
                    .append(stagePlan.getFund())
                    .append(",")
                    .append(stagePlan.getAssetId())
                    .append(",")
                    .append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD))
                    .append(",")
                    .append(DateUtils.betweenDays(new Date(), stagePlan.getRepayDate()))
                    .append("\n")
            ;
        }

        return content.toString();
    }
}
