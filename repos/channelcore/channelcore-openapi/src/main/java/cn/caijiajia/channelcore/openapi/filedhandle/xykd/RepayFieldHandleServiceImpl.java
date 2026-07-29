package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.openapi.constant.xykd.RepayStatus;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service("xykdRepayFieldHandleServiceImpl")
public class RepayFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.XYKD_REPAY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    public String repayPeriodConvert(RepayFieldHandleVo repayFieldHandleVo) {
        if (Objects.nonNull(repayFieldHandleVo.getRepayType()) && 2 == repayFieldHandleVo.getRepayType()) {
            return "all";
        }
        if (repayFieldHandleVo.getRepayPeriod().contains("-1")) {
            return "all";
        } else {
            return repayFieldHandleVo.getRepayPeriod();
        }
    }

    public String repayStatusConvert(RepayFieldHandleVo repayFieldHandleVo) {
        RepayOrderStatusEnum repayOrderStatus = RepayOrderStatusEnum.valueOf(repayFieldHandleVo.getStatus());
        switch (repayOrderStatus) {
            case PROCESSING:
            case CREATED:
                return RepayStatus.REPAYING.name();
            case REPAY_SUCCESS:
                if ((Objects.isNull(repayFieldHandleVo.getSuccessAmount()) ? 0 : repayFieldHandleVo.getSuccessAmount()) <
                        (Objects.isNull(repayFieldHandleVo.getAmount()) ? 0 : repayFieldHandleVo.getAmount())) {
                    return RepayStatus.PART_PAID.name();
                }
                return RepayStatus.SUCCESS.name();
            case SUBMIT_FAIL:
                return RepayStatus.FAIL.name();
            default:
                if (0 < (Objects.isNull(repayFieldHandleVo.getSuccessAmount()) ? 0 : repayFieldHandleVo.getSuccessAmount())) {
                    return RepayStatus.PART_PAID.name();
                }
                return RepayStatus.FAIL.name();
        }
    }


}
