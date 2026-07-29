package cn.caijiajia.fundcore.service.fundcore.prelendcheck;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.domain.PreLendInfo;
import cn.caijiajia.fundcore.service.fundcore.common.PreLendInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author 胡彪
 * @date 2020-03-06
 */
@Component
@SupportBank(value = BankEnum.CCICBANK)
public class CcicPreLendCheckServiceImpl implements PreLendCheckService {

    @Autowired
    private PreLendInfoService preLendInfoService;

    @Override
    public CheckResult check(LendTransBo lendTransBo) {
        PreLendInfo userInitPreLendInfo = preLendInfoService.getUserPreLendInfoByBizSerial(lendTransBo.getLendForm().getBizSerial());
        if (userInitPreLendInfo == null || StringUtils.isBlank(userInitPreLendInfo.getApplyNo())) {
            return CheckResult.builder().result(false).msg("无用户投保信息").build();
        }
        if(!lendTransBo.getLendForm().getAmount().equals(userInitPreLendInfo.getAmount())){
            return CheckResult.builder().result(false).msg("放款金额与投保金额不一致").build();
        }
        lendTransBo.getLendProcess().setApplyNo(userInitPreLendInfo.getApplyNo());
        return CheckResult.builder().result(true).msg(SUCCESS).build();

    }
}
