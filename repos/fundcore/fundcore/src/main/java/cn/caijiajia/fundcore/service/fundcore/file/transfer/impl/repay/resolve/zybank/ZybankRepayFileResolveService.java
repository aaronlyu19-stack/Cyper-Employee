package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.zybank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
@SupportBank(BankEnum.ZYBANK)
public class ZybankRepayFileResolveService  implements IRepayFileResolveService {

    @Autowired
    private StagePlanService stagePlanService;
    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        List<StagePlan> repayStagePlan = stagePlanService.getRepayStageOrder(execDt);
        if (CollectionUtils.isEmpty(repayStagePlan)) {
            return Lists.newArrayList();
        }
        return repayStagePlan;
    }
}
