package cn.caijiajia.fundcore.service.fundcore.repay.check.channel.needrepaytrail;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 检验是否需要试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZRTRUST)
public class ZrTrustCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {



    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        return false;
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {

    }
}
