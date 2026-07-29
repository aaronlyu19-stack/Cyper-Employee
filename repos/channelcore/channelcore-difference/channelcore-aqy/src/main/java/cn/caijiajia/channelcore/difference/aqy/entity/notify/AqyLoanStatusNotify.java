package cn.caijiajia.channelcore.difference.aqy.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/8 20:26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyLoanStatusNotify extends RestFulRequestBody {
    private static final long serialVersionUID = 4775478710761695319L;
    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    private String thirdOrderNo;
    /**
     * 状态
     */
    private String orderStatus;
    /**
     * 合作方用户ID
     */
    private String userId;

}
