package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 还款结果对账
 * <p>
 * 针对汇总式文件，计划实扣金额未明确
 *
 * @Author wangjingyuan
 * @Date 2019-09-02 16:43
 * @Version 1.0
 **/
@Slf4j
@Service
public class YillionRepayResultReconService extends RepayResultReconService {

    @Autowired
    private CreditLimitService creditLimitService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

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
                .andRepayDateLessThanOrEqualTo(endDt)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }
}
