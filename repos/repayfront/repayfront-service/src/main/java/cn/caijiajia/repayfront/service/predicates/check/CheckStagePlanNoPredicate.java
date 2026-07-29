package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.Logger;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Created by zengxiaojie on 2019/07/07.
 * 检查是否有跨期还
 */
@Slf4j
@Component
public class CheckStagePlanNoPredicate implements Predicate<List<RepayOrderBo>> {

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClientProxy;

    @Autowired
    private IFundConfigGather fundConfigGather;

    private static final Logger logger = Logger.of(log);

    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderBos) {
        repayOrderBos.stream().forEach(repayOrderBo -> {
            // 轻资产不需要校验跨期还款
            if (fundConfigGather.isSeamlessV2(repayOrderBo.getAssetBank())) {
                return;
            }
            List<StagePlanBo> repayPlanBoList = repayOrderBo.getRepayPlanBoList();
            repayPlanBoList.sort(Comparator.comparingInt(StagePlanBo::getStageNo));

            // 遍历期数是否存在跨期
            for (int i = 0; i < repayPlanBoList.size(); i++) {
                if (i == repayPlanBoList.size() - 1) {
                    break;
                }

                if (repayPlanBoList.get(i).getStageNo() + 1 != repayPlanBoList.get(i + 1).getStageNo()) {
                    logger.info("未按顺序还款,orderNo:" + repayOrderBo.getOrderNo() + ",planNo:" + repayPlanBoList.get(0).getStageNo());
                    throw new RepayFrontBizException(ErrorResponseConstants.REPAYMENT_NUN_ORDER);
                }
            }

            // 获取指定分期前，未还款分期的数量。若该数量大于0，说明还有最早的分期未提交还款。故还款异常，需要按照顺序还款
            Integer count = (Integer) loanOrderFeignClientProxy.getAheadNotRepayPlanCount(repayOrderBo.getOrderNo(), repayPlanBoList.get(0).getStageNo());
            if (count != null && count > 0) {
                logger.info("未按顺序还款,orderNo:" + repayOrderBo.getOrderNo() + ",planNo:" + repayPlanBoList.get(0).getStageNo());
                throw new RepayFrontBizException(ErrorResponseConstants.REPAYMENT_NUN_ORDER);
            }
        });

        return true;
    }


}
