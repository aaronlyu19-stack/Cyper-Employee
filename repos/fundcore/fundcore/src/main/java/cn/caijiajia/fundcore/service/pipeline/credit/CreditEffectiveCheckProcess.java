package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.SUPPORT_SECOND_CREDIT;
import static cn.caijiajia.fundcore.enums.TransCodeEnum.CREDIT_APPLY;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.DENIED;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.SUCCESS;

/**
 * 授信有效期检查-适用于一次授信多次用信场景
 *
 * @author GengZhuozhuo
 * @date 2019-06-28
 */
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class CreditEffectiveCheckProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private Configs configs;

    /**
     * 处理中状态
     */
    private static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList();

    static {
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.CREATED.name());
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.PROCESSING.name());

    }

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        if (lendTransBo != null) {
            lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        } else {
            lendTransBo = LendTransBo.builder()
                    .bizSupport(BizSupportEnum.CREDIT)
                    .build();
        }

        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String bankSupport = lendForm.getBank();

        // 当前资方不支持此放款卡，直接放款失败
        if (!supportCardBin(lendForm.getCreditCardNo(), lendForm.getBank())) {
            String retMsg = "当前资方不支持此放款卡cardNo=" + lendForm.getCreditCardNo();
            log.warn("bank={}，uid={}, retMsg={}", lendForm.getBank(), uid, retMsg);
            buildQuotaFailResult(lendTransBo, retMsg);
            context.addFact(SUPPORT_SECOND_CREDIT, YesNoEnum.NO);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        // 未做过授信，走授信流程
        if (creditInfo == null) {
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }

        // 有卡在非终态的授信记录，重试
        if (CREDIT_PROCESSING_STATUS.contains(creditInfo.getCreditStatus())) {
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }

        // 第一次授信失败，再次授信也是失败
        if (DENIED.name().equals(creditInfo.getCreditStatus())) {
            String retMsg = "第一次授信失败，则后续授信直接失败";
            buildQuotaFailResult(lendTransBo, retMsg);
            context.addFact(SUPPORT_SECOND_CREDIT, YesNoEnum.NO);
        }

         // 授信成功
        if (SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            // 授信成功时间
            Date creditSuccAt = creditInfo.getCreditAt() == null ? creditInfo.getCreatedAt() : creditInfo.getCreditAt();
            // 授信截止日期（截止日期当天依然有效）
            Date creditEndDate = DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD);
            // true:有效；false：失效（包含临界值）
            boolean isNotInvalid = creditInfo.getRsv2() != null ? DateUtils.compareDate(creditEndDate,new Date()) >=0 : singleCreditValid(creditSuccAt, bankSupport, configs);
            log.info("用户:{}在百信的授信日期有效结果为:{}",lendTransBo.getUid(),isNotInvalid);
            // 授信有效期内
            if (isNotInvalid) {
                String creditApplyNo = creditInfo.getRsv1();
                LendProcessParam param = lendTransBo.getLendProcess();
                if (param == null) {
                    param = LendProcessParam.builder()
                            .creditApplyNo(creditApplyNo)
                            .stageOrder(lendForm.getStageOrderNo())
                            .build();
                    lendTransBo.setLendProcess(param);
                } else {
                    param.setCreditApplyNo(creditApplyNo);
                }
                context.addFact(CREDIT_APPLY.getObtainDataTemp(), YesNoEnum.NO.name());
            } else {
                log.info("用户:{}授信有效期已过，重新走授信流程",lendTransBo.getUid());
                context.addFact(CREDIT_APPLY.getObtainDataTemp(), YesNoEnum.YES.name());
            }
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 单次授信时间有效
     * 资方授信有效期为：creditAt+1的凌晨失效
     * @param creditAt 授信时间
     * @return true 授信有效期内  false 授信已过期
     * @throws ParseException
     */
    public static boolean singleCreditValid(Date creditAt, String bank, Configs configs) {
        // 授信有效期365
        Integer effectiveDay = configs.getSingleCreditEffectiveDay().get(bank);
        DateTime creditEndTime = new DateTime(creditAt).plusDays(effectiveDay + 2);
        return DateUtils.compareDate(creditEndTime.toDate(), new Date()) >=0;
    }

    /**
     * 构建放款失败结果
     * @param lendTransBo
     */
    private void buildQuotaFailResult(LendTransBo lendTransBo, String retMsg) {
        QuotaHandleResult lendResult = QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg(retMsg)
                .build();
        if (lendTransBo.getLendProcess() != null) {
            lendTransBo.getLendProcess().setLendResult(lendResult);
        } else {
            LendProcessParam lendProcessParam = LendProcessParam.builder()
                    .lendResult(lendResult)
                    .build();
            lendTransBo.setLendProcess(lendProcessParam);
        }

    }

    /**
     * 当前资方是否支持此放款卡
     * @param creditCardNo
     * @param bank
     * @return true：支持
     */
    private boolean supportCardBin(String creditCardNo, String bank) {

        if (StringUtils.isBlank(creditCardNo)) {
            return false;
        }

        // 放款卡限制
        Map<String, List<String>> supportLendCardBin = configs.getSupportLendCardBin();

        boolean supportCardFlag = false;
        if (MapUtils.isNotEmpty(supportLendCardBin)
                && CollectionUtils.isNotEmpty(supportLendCardBin.get(bank))) {
            // 资方支持的放款卡bin
            List<String> supportBankLendCardBin = supportLendCardBin.get(bank);

            for (String cardBin : supportBankLendCardBin) {
                if (creditCardNo.startsWith(cardBin)) {
                    supportCardFlag = true;
                    break;
                }
            }
        }

        return supportCardFlag;
    }
}
