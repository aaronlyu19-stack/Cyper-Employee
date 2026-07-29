package cn.caijiajia.channelcore.openapi.entity.lxj;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 调额调价回调通知
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LxjEquityChangeNotify implements Serializable {

    private static final long serialVersionUID = 5556999411186512744L;
    /**
     * 权益订单
     */
    private PrivilegeOrder privilegeOrder;


}
