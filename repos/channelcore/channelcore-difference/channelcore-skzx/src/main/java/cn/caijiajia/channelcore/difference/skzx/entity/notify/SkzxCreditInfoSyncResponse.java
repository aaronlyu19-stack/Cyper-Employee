package cn.caijiajia.channelcore.difference.skzx.entity.notify;

import cn.caijiajia.channelcore.difference.skzx.constants.CommonResult;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;


/**
 * <pre>
 * 360数科智信审核信息同步响应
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
public class SkzxCreditInfoSyncResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -8773198356771241568L;
    /**
     * 生成状态
     * @see CommonResult
     */
    private String status;
    /**
     * 结果码
     */
    private String resultCode;
    /**
     * 结果描述
     */
    private String resultMsg;

}
