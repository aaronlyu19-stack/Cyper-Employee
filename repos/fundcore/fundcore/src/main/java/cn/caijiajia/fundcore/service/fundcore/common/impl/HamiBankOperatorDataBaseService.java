package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用于哈密人行返回失败后，没有在creditinfo表中存储rsv1 申请号
 * Created by huangshimin on 2020-05-20.
 */
@Component
public class HamiBankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public String getBank() {
        return BankEnum.HAMIBANK.name();
    }


    @Override
    public void doAfterCreditFail(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        if (lendTransBo.getLendProcess() != null && lendTransBo.getLendProcess().getCreditResult() != null && StringUtils.isNotBlank(lendTransBo.getLendProcess().getCreditResult().getApplyNo())) {
            String applyNo = lendTransBo.getLendProcess().getCreditResult().getApplyNo();
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            if (creditInfo != null) {
                CreditInfoWithBLOBs updateCreditInfo = new CreditInfoWithBLOBs();
                updateCreditInfo.setId(creditInfo.getId());
                updateCreditInfo.setRsv1(applyNo);
                creditInfoService.updateByPrimaryKeySelective(updateCreditInfo);
            }
        }
    }
}
