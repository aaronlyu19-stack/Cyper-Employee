package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2019-08-28.
 */
@Slf4j
@Service
@SupportBank(BankEnum.MUCFC)
public class MucfcRepayDetailResolveService implements IRepayDetailResolveService {

    private static final String SPLIT_SYMBOL = "#";

    @Autowired
    private CommonService commonService;


    @Override
    public List<String> getStagePlans(Date execDt) {
        List<StagePlan> stagePlans = commonService.getZhaolianPlans(execDt);

        return stagePlans.stream().map(stagePlan ->
                new StringBuilder(stagePlan.getStageOrderNo()).append(SPLIT_SYMBOL).append(stagePlan.getStageNo()).toString())
                .collect(toList());
    }
}
