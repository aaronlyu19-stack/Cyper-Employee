package cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/15 18:29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLendResultNotify extends RestFulRequestBody {
    private static final long serialVersionUID = -7277815808758629738L;
    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    private Long orderId;

    /**
     * 审核结果
     * 0：成功
     * 1：失败
     * 2 : 借款审核中
     * 3：需要增验信息（supplements、url、sms三项中只有一项有值）
     * 4: 重路由资方,需重新试算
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
