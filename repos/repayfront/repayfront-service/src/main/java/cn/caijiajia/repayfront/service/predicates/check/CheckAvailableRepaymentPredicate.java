package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.ServiceUnAvailability;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.DateUtil;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * Created by zengxiaojie on 2019/07/07.
 * 检查是否停机维护
 */
@Slf4j
@Component
public class CheckAvailableRepaymentPredicate implements Predicate<List<RepayOrderBo>> {

    @Autowired
    private Configs configs;

    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderBo) {
        if (configs.getUnavailableRepayTime() == null) {
            return true;
        }

        ServiceUnAvailability unavailableRepayTime = configs.getUnavailableRepayTime();
        Date startDate = DateUtil.parseToDate(unavailableRepayTime.getStartTime(), DateUtil.FULL_FORMAT);
        Date endDate = DateUtil.parseToDate(unavailableRepayTime.getEndTime(), DateUtil.FULL_FORMAT);
        Date today = new Date();
        if (today.after(startDate) && today.before(endDate)) {
            throw new RepayFrontBizException(ErrorResponseConstants.REPAYMENT_TIME_ERROR.getCode(), unavailableRepayTime.getGuideWords());
        }

        return true;
    }
}
