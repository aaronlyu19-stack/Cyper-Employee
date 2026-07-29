package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 还款结果推送网关响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/8/21
 */
@Getter
@Setter
@ToString
public class RepayResultNotifyGwResponse extends BaseChannelGwResult {

    /**
     * 返回信息
     */
    private Indicator onlineRepayConvertOfflineResultNotify;
}
