package cn.caijiajia.fundcore.service.standard.repay.bank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * @author huchen
 */
@SupportBank(value = BankEnum.YILLION, supportBanks = BankEnum.YLYXBANK)
@Service
public class YillionRepayTrialAmountCheckServiceImpl implements IRepayTrialCheckService {

    @Override
    public boolean repayTrialCheck(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        if (repayTransBo.getRepayReq().getRepayTotal() < repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE扣款总金额小于资方试算金额");
            return false;
        }
        return true;
    }
}
