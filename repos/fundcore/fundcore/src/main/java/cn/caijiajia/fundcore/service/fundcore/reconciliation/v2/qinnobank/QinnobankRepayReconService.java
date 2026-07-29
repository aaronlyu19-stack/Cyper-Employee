package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.qinnobank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayResultReconService;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
public class QinnobankRepayReconService extends RepayResultReconService {
    @Override
    protected StagePlanExample getBankCheckExample(ReconCounts reconCounts, Date orderDate) {
        Date startDt = new DateTime(orderDate).minusDays(1).withTimeAtStartOfDay().toDate();
        Date endDt = new DateTime(orderDate).withTimeAtStartOfDay().toDate();

        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
                .andFundRepaidTimeBetween(startDt, endDt)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

}
