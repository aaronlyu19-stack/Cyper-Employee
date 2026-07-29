package cn.caijiajia.channelcore.difference.fql.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/3/29 18:01
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlRepaySubmitResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 3478555569668924459L;
    /**
     * 合作方还款单号
     */
    private String partnerTransId;

    /**
     * 还款结果
     */
    private Integer repayResult;
}
