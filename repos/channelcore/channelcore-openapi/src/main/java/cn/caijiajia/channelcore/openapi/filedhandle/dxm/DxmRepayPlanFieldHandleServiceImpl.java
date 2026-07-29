package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.RepayPlanFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.sunline.cls.param.enums.TermStatus;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service
public class DxmRepayPlanFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
         return FiledHandleTypeEnum.REPAY_PLAN.name();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }


    /**
     * 1-正常
     * 2-逾期
     * 3-已冲正（撤销）
     * 4-已结清
     */
    public Integer convertPlanStatus(RepayPlanFieldHandleVo repayPlanFieldHandleVo){
        TermStatus termStatus = TermStatus.valueOf(repayPlanFieldHandleVo.getStatus());
        switch (termStatus) {
            case S:
                return 4;
            default:
                if ("M0".equals(repayPlanFieldHandleVo.getExceedStatus())) {
                    return 1;
                } else {
                    return 2;
                }
        }
    }


}
