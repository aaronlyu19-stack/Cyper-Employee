package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P20003")
public class RepayTrialBizFlowP20003Service extends BaseBillRepayTrialBizFlowProcess {
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
        long stTim = System.currentTimeMillis();
        BizFlowRepaymentTrialBo originalRepaymentTrialBo = repayBizFlowContext.getOriginalRepaymentTrialBo();

        //复制
        BizFlowRepaymentTrialBo repaymentTrialBo = BeanCopyUtil.depthCopy(originalRepaymentTrialBo, BizFlowRepaymentTrialBo.class);

        repayBizFlowContext.setRepaymentTrialBo(repaymentTrialBo);

        //bizflow耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, "P20003-循环节点", stTim);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "P20003-循环节点";
    }

    @Override
    protected void initFacts(ProcessContext<BillRepayBizFlowContext> processContext, BillRepayBizFlowContext repayBizFlowContext) {
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getOriginalRepaymentTrialBo();

        List<RepayCoupon> coupons = repaymentTrialBo.getCoupons();
        Integer index = ObjectUtils.defaultIfNull(repayBizFlowContext.getCouponIndex(), 0);

        int couponSize = CollectionUtils.isNotEmpty(coupons) ? coupons.size() : 1;

        if (index < couponSize) {
            processContext.getFacts().put("haveNotTrialCoupon", Boolean.TRUE);
            if(CollectionUtils.isNotEmpty(coupons)) {
                repayBizFlowContext.setRepayCoupon(coupons.get(index));
            }
            repayBizFlowContext.setCouponIndex(index + 1);
        } else {
            processContext.getFacts().put("haveNotTrialCoupon", Boolean.FALSE);
        }

        processContext.addFact("sparklFlag", Boolean.TRUE);

    }
}
