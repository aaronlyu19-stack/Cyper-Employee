package cn.caijiajia.channelcore.difference.yqg.entity.Lend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 调额调价回调通知
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgEquityChangeNotify implements Serializable {

    private static final long serialVersionUID = 5556999411186512744L;
    /**
     * 权益订单
     */
    private YqgRightInfoResponse privilegeOrder;


}
