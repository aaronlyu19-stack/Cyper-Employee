package cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/10/28 10:38
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLendQueryResponse  extends RestFulResponseBody {
    private static final long serialVersionUID = 2278042393273453354L;

    /**
     * 状态
     * 0:放款成功
     * 1:放款失败
     * 2:放款中
     * 3：放款到存管账户（待二次提现）
     *
     * @see cn.caijiajia.channelcore.difference.tckj.constants.http.LendStatusEnum
     */
    private Integer status;


    /**
     *  综合年化利率
     *  “36.00%”
     */
    private String annualInterestRateValue;

    /**
     * 订单变更时间
     */
    private Long updateTime;

    /**
     * 失败原因
     */
    private String desc;



}
