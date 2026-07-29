package cn.caijiajia.fundcore.service.fundcore.lend.check;

import cn.caijiajia.fundcore.bo.common.CustomerInfoBo;
import cn.caijiajia.fundcore.bo.common.PreLendCheckBo;
import cn.caijiajia.fundcore.bo.common.PreLendCheckResult;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PreLendCheckFactory {
    @Autowired
    private CommonPreLendCheckService commonPreLendCheckService;
    @Autowired
    private List<IPreLendCheckService> services;

    public PreLendCheckResult preLendCheckEnable(PreLendCheckBo preLendCheckBo) {
        BankEnum bankEnum = BankEnum.valueOf(preLendCheckBo.getBank());
        return ServiceSupportUtils.getAnalysisService(services, bankEnum, commonPreLendCheckService).preLendCheckEnable(preLendCheckBo);
    }
}
