package cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.skzx.constants.credit.CreditResult;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxCreditInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxProductInfo;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;


/**
 * <pre>
 * 360数科智信授信查询响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxQueryCreditLimitResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -574133217663168513L;
    /**
     * 审核状态
     * @see CreditResult
     */
    private String result;
    /**
     * 最后变更时间，如无则用机器时间
     * yyyyMMddHHmmss
     */
    private String changeTime;
    /**
     * 授信信息
     */
    private SkzxCreditInfo creditInfo;
    /**
     * 产品信息列表
     */
    private List<SkzxProductInfo> productInfoList;
}
