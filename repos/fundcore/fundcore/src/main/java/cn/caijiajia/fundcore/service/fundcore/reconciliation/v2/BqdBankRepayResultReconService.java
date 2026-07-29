package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 青岛银行新系统还款对账Service
 * @author wangyue
 */
@Slf4j
@Service
public class BqdBankRepayResultReconService extends RepayResultReconService {

    /**
     * 检测还呗掉单
     *
     * @param reconCounts
     * @param orderDate
     * @return
     */
    @Override
    protected StagePlanExample getBankCheckExample(ReconCounts reconCounts, Date orderDate) {
        Date endDt = new DateTime(orderDate).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbRepaidTimeLessThan(endDt)
                .andRepayDateLessThanOrEqualTo(endDt)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {

    }
}
