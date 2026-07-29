package cn.caijiajia.channelcore.service.util;

import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @description: 订单状态工具类
 * @author: xiajiyun
 * @createDate: 2023-02-21 9:50 上午
 */
@Component
public class OrderStatusUtils {

    @Autowired
    private ConfigsUtil configsUtil;

    /**
     * 订单出让状态
     */
    private static final List<String> SOLD_ORDER_STATUS = Lists.newArrayList(StageOrderStatus.WRITING_OFF.name(),
            StageOrderStatus.WRITE_OFF.name(),
            StageOrderStatus.SOLD.name());

    /**
     * 订单是否出让
     * @return
     */
    public boolean isOrderStatusSold(String channel, SwitchEnum key, String lendStatus){
        boolean channelCoreSwitch = configsUtil.getChannelCoreSwitch(channel, key);
        // 开关：开启
        if(channelCoreSwitch){
            return SOLD_ORDER_STATUS.contains(lendStatus);
        }
        return false;
    }

}
