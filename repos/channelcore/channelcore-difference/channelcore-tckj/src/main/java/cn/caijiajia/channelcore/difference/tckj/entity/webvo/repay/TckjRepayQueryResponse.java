package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 15:54
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TckjRepayQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 7842452210163862030L;
    /**
     * 还款结果
     * 0：还款成功，1：还款失败，2：处理中，
     */
    private Integer result;

    /**
     * 还款完成时间
     * 单位：毫秒；长度：13。时间戳
     */
    private Long finishTime;

    /**
     * 还款类型
     * 1：正常还款、2：提前结清
     */
    private Integer repayType;

    /**
     * 还款失败原因
     */
    private String reason;

    /**
     * 失败类型
     */
    private Integer failType;
}
