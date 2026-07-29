package cn.caijiajia.channelcore.difference.skzx.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 360数科智信信用分评估申请
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/23
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxQficoApplyResponse extends RestFulRequestBody {

    private static final long serialVersionUID = -7066241637483550767L;
    /**
     * 申请单号
     */
    private String qficoApplyNo;
    /**
     * F:申请失败
     * P:评估中
     * C:评估取消
     */
    private String assessResult;

}
