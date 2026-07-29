package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.constant.RepayTrialTypeEnum;
import cn.caijiajia.feecalculator.service.repaytrial.impl.OrderRepayTrialServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhangxin
 * @date 2019-05-07 13:58
 */
@Service
public class RepayTrialMethodFactory {

    @Autowired
    private OrderRepayTrialServiceImpl orderRepayTrialService;


    /**
     * 根据试算类型获取对应的试算服务实现类
     *
     * @param repayTrialTypeEnum 还款试算类型
     * @return
     */
    public RepayTrialMethod getRepayTrialMethod(RepayTrialTypeEnum repayTrialTypeEnum) {
        switch (repayTrialTypeEnum) {
            case STAGE_ORDER:
                return orderRepayTrialService;
            default:
                return null;
        }
    }

}
