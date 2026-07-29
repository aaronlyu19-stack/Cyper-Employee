package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

/**
 * 待还款账单查询请求
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrDueRepayBillQueryRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -4766078530420337626L;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 借款外部单号
     * 合作方无法从用户维度查询账单时使用，默认不传
     */
    private List<String> outOrderNo;

}
