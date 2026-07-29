package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizStageEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.NEED_CREDIT_APPLY;

/**
 * @Description: 笔笔授信和单次授信决策
 * @Author: zhanghua
 * @Date: 2021/3/25
 */
@Slf4j
@Component
public class CreditStatusToLendProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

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

    /**
     * 授信申请入库
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        lendTransBo.setCurStage(BizStageEnum.CREDIT);

        List<String> onceCreditApply = configs.getOnceCreditApply();
        if (CollectionUtils.isNotEmpty(onceCreditApply)
                && onceCreditApply.contains(lendForm.getBank())) {
            // 非笔笔授信
            return onceCreditApply(context, lendTransBo);
        } else {
            context.addFact(NEED_CREDIT_APPLY, "SUCCESS");
            return createSuccessProcessResult();
        }
    }


    /**
     * 非笔笔授信
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    private ProcessResult onceCreditApply(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();


        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo != null) {
            String creditStatus = creditInfo.getCreditStatus();
            // 处理中状态
            if (CREDIT_PROCESSING_STATUS.contains(creditStatus)) {
                context.addFact(NEED_CREDIT_APPLY, "SUCCESS");
                return createSuccessProcessResult();
                // 授信成功 或 授权
            } else if (CreditStatusEnum.SUCCESS.name().equals(creditStatus) || CreditStatusEnum.AUTHORIZED.name().equals(creditStatus)) {
                // 判断是否已失效
                if (!Strings.isNullOrEmpty(creditInfo.getRsv2())) {
                    Date creditEndDt = DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD);
                    // 授信失效日期早于当前日期，则需要重新授信(百信在授信截止日当天依然是有效状态)
                    if (BankEnum.AIBANK.toString().equals(lendForm.getBank()) ? DateUtils.compareDate(creditEndDt, new Date()) < 0 : creditEndDt.before(new Date())) {
                        context.addFact(NEED_CREDIT_APPLY, "SUCCESS");
                        return createSuccessProcessResult();
                    } else {
                        context.addFact(NEED_CREDIT_APPLY, "FAIL");
                        return createSuccessProcessResult();
                    }
                }

            }
        } else {
            context.addFact(NEED_CREDIT_APPLY, "SUCCESS");
            return createSuccessProcessResult();
        }
        return createSuccessProcessResult();
    }
}
