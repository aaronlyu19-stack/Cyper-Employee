package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.credit.CreditApplyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * Created by huangshimin on 2020-08-05.
 */
@Slf4j
@Service
public class CreditLimitQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditApplyServiceFactory creditApplyServiceFactory;
    @Autowired
    private CommonService commonService;



    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();

        if (commonService.isDarkness(lendForm.getBank())) {
            return createPausedProcessResult(lendForm.getBank() + "资方黑暗期，暂停业务");
        }

        String bankSupport = lendForm.getBank();
        String uid = lendForm.getUid();
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();

        ICreditApplyService creditApplyService = creditApplyServiceFactory.getService(bankSupport);

        CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                .uid(uid).bank(bankSupport).lendProcessParam(lendTransBo.getLendProcess())
                .applyNo(creditApplyNo)
                .build();

        CreditApplyResult result = creditApplyService.queryCreditLimit(creditApplyInfo);

        if (result != null && (StatusEnum.SUCCESS == result.getStatus() || StatusEnum.FAIL == result.getStatus())) {
            if(BankEnum.QHJT.name().equals(lendForm.getBank()) && result.getRespJson() != null){
                context.addFact(DecisionInputConstant.FACT_IS_VALID_CONTACT, result.getRespJson().get("isValidContact"));
            }else{
                context.addFact(DecisionInputConstant.FACT_IS_VALID_CONTACT, "F");
            }
            result.setUid(uid);
            result.setBank(bankSupport);
            result.setApplyNo(creditApplyNo);
            // 将查询的额度结果存储到上下文中
            lendTransBo.getLendProcess().setCreditResult(result);
            // 设置输入项，进入成功或失败路线
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, result.getStatus());
            return createSuccessProcessResult();
        }

        return createPausedProcessResult("额度查询未明");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
