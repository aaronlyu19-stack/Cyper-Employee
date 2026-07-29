package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.FirstLoanTagService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author wangyue
 */
@Slf4j
@Service
public class FenqileOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Resource
    private RedisSerivce redisSerivce;

    private static final String UNDERLINE = "_";

    private static final String FENQILE_FUND = "FENQILEFUND";

    @Autowired
    private FirstLoanTagService firstLoanTagService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();
        String redisKey = lendForm.getUid() + UNDERLINE + FENQILE_FUND;
        log.info("删除用户的可用额度缓存redisKey=[{}]", redisKey);
        redisSerivce.delete(new String[]{redisKey});

        this.firstLoanTagService.pasteFirstLoanTag(lendForm.getBank(), lendForm.getUid(), lendForm.getStageOrderNo());
    }

    @Override
    public String getBank() {
        return BankEnum.FENQILEFUND.name();
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
    }
}
