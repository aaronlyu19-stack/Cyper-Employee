package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmChangeType;
import cn.caijiajia.channelcore.service.difference.lend.ILendOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @date 2023/2/14 17:10
 */
@Slf4j
@Service
public class DxmLendOrderServiceImpl implements ILendOrderService {

    @Autowired
    private DxmRepayPlanListChangeNotifyService dxmRepayPlanListChangeNotifyService;

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    @Override
    public void notifyExceed(LendOrder lendOrder) {
        dxmRepayPlanListChangeNotifyService.repayPlanListChangeNotify(lendOrder, DxmChangeType.OVERDUE);
    }

    @Override
    public void notifyPayOff(LendOrder lendOrder) {
        return;
    }

}
