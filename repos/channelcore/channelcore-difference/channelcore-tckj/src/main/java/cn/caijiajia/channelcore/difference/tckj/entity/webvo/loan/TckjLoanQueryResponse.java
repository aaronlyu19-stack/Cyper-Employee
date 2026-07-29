package cn.caijiajia.channelcore.difference.tckj.entity.webvo.loan;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLoanQueryResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -516170879565128759L;
    /**
     * 状态
     * 0:账单还款中
     * 1:账单结清
     * 2:账单逾期
     * 3:账单关闭
     */
    private Integer status;

    /**
     * 订单变更时间
     * 单位：毫秒；长度：13。时间戳。
     */
    private Long updateTime;

    /**
     * 失败原因
     */
    private String desc;
}
