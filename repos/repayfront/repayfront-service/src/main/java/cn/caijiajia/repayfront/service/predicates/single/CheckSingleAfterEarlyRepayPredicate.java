package cn.caijiajia.repayfront.service.predicates.single;

import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.DateUtil;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 提前还当期后，再提前还下期
 * key：singlePeriodInterTemporalEarlyRepay
 * value：支持（false）；不支持（true）
 * @description:
 * @author: wuqingwu
 * @create: 2024/07/11 15:32
 */
@Slf4j
@Component
public class CheckSingleAfterEarlyRepayPredicate implements Predicate<StagePlanBo> {

    @Autowired
    private Configs configs;


    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        if (stagePlanBo == null || stagePlanBo.getRepayRule() == null) {
            return true;
        }
        //开关未打开。不进行校验
        if(!Constants.OPEN.equals(configs.getNewCheckAccountConf())){
            return true;
        }
        RepayRuleBo repayRule = stagePlanBo.getRepayRule();
        // 提前还当期后，再提前还下期
        if (BooleanUtils.isTrue(repayRule.isSinglePeriodInterTemporalEarlyRepay())){
            Date repaymentDate = stagePlanBo.getRepaymentDate();
            //如果当前日期早于本次交易分期前一期还款日
            if(DateUtil.getStartDateTimeOfDay(DateUtil.getNowDate()).compareTo(DateUtil.addMonth(repaymentDate,-1)) < 0){
                throw new RepayFrontBizException(ErrorResponseConstants.SINGLE_EARLY_REPAY);
            }
        }
        return true;
    }
}
