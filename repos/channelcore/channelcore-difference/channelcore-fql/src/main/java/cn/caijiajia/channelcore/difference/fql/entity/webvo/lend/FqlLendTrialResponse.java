package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 16:31
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendTrialResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 5107096872777811655L;
    /**
     * 可分期列表
     * 入参传了优惠券，则只返回优惠券可用的分期数列表
     */
    private List<LendTrialResp> fqList;

}
