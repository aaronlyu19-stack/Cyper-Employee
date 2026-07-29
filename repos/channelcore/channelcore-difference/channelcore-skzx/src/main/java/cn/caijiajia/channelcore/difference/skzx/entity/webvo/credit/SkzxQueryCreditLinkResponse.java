package cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;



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
public class SkzxQueryCreditLinkResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -8773198356771241568L;
    /**
     * 生成状态
     * @see CommonResult
     */
    private String status;
    /**
     * 审核链接
     */
    private String link;

}
