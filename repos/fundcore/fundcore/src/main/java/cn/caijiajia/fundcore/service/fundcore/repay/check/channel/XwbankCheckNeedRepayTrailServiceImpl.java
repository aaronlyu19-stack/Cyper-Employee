package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

/**
 * 新网银行检验是否需要试算
 */
@Service
@SupportBank(value = BankEnum.XWBANK)
public class XwbankCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {

    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        // 所有场景都需要试算
        return true;
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {

    }
}
