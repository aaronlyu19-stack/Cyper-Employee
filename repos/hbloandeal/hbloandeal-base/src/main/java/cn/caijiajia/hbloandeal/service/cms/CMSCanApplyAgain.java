package cn.caijiajia.hbloandeal.service.cms;

import cn.caijiajia.hbloandeal.bo.constant.CreditStatus;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.memoization.CreditApplyInfoMemoizationService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.raisecredit.common.bo.creditapply.CreditApplyInfoBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class CMSCanApplyAgain {

    @Autowired
    private CreditApplyInfoMemoizationService creditApplyInfoService;

    @Autowired
    private Configs configs;

    private static final String CAN_APPLY_AGAIN = "waiting";

    private static final String CAN_APPLY = "now";

    public String canAgainApply(String uid) {
        CreditApplyInfoBo creditApplyInfo = creditApplyInfoService.get(uid);
        if (creditApplyInfo == null) {
            return null;
        }
        if (CreditStatus.DENIED.equals(creditApplyInfo.getStatus())) {
            Integer cantRaiseLimitDays = configs.getCantRaiseLimitDays();
            Integer diffDays = DateUtil.getDiffDays(creditApplyInfo.getAuditFinishedAt(), new Date());
            int showDays = cantRaiseLimitDays - diffDays;

            if (showDays <= 0) {
                return configs.getCmsCanApplyAgainConfig().get(CAN_APPLY);
            }
            return String.format(configs.getCmsCanApplyAgainConfig().get(CAN_APPLY_AGAIN), showDays);
        }
        return null;
    }
}
