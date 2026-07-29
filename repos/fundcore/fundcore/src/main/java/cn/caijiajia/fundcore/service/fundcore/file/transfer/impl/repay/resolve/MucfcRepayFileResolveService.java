package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @Author huangshimin
 * @Date 2019-08-28 14:23
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.MUCFC)
public class MucfcRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private CommonService commonService;


    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        List<StagePlan> stagePlans = commonService.getZhaolianPlans(execDt);

        return stagePlans;
    }
}
