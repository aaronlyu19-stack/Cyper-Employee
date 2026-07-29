package cn.caijiajia.channelcore.openapi.entity.lxj;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 借据列表信息查询
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LxjOrderListQueryResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -1937120806862890041L;

    //借据欠款信息列表
    private List<LendQueryResponse> loanInfoList;

}
