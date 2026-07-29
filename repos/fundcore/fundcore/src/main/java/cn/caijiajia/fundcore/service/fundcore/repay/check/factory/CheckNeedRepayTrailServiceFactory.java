package cn.caijiajia.fundcore.service.fundcore.repay.check.factory;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CheckNeedRepayTrailServiceImpl;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author liuchenglong
 * @date 2022/02/23/3:54 PM
 */
@Component
public class CheckNeedRepayTrailServiceFactory {

    @Autowired
    private List<ICheckNeedRepayTrailService> serviceList;
    @Autowired
    private CheckNeedRepayTrailServiceImpl defaultService;

    public boolean checkNeedRepayTrail(RepayTransBo repayTransBo) {
        BankEnum bankEnum = BankEnum.valueOf(repayTransBo.getBank());
        ICheckNeedRepayTrailService service = ServiceSupportUtils.getAnalysisService(serviceList, bankEnum, defaultService);
        return service.needRepayTrail(repayTransBo);
    }

}
