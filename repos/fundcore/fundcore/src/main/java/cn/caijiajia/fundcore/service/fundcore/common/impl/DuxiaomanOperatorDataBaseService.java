package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.FirstLoanTagService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author liuchenglong
 * @date 2021/09/23 下午6:18
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DuxiaomanOperatorDataBaseService extends OperatorDataBaseAdapter {

    private final FirstLoanTagService firstLoanTagService;

    private final CreditInfoService creditInfoService;

    @Override
    public String getBank() {
        return BankEnum.DUXIAOMAN.name();
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();
        this.firstLoanTagService.pasteFirstLoanTag(lendForm.getBank(), lendForm.getUid(), lendForm.getStageOrderNo());
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
    }
}
