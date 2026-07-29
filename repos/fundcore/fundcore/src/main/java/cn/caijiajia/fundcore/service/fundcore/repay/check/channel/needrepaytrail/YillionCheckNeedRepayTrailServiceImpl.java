package cn.caijiajia.fundcore.service.fundcore.repay.check.channel.needrepaytrail;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SupportBank(value = BankEnum.YILLION, supportBanks = BankEnum.YLYXBANK)
public class YillionCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {
    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        return true;
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {

    }
}
