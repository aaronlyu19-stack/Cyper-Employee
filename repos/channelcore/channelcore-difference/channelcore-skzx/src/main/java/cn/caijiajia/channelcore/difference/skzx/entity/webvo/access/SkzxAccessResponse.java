package cn.caijiajia.channelcore.difference.skzx.entity.webvo.access;

import cn.caijiajia.channelcore.difference.skzx.constants.access.AccessResult;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBaseResponse;
import lombok.*;

/**
 * <pre>
 * 360数科智信撞库响应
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
public class SkzxAccessResponse extends SkzxBaseResponse {

    private static final long serialVersionUID = -7636992133900225562L;
    /**
     * 撞库结果
     *
     * @see AccessResult
     */
    private String result;
    /**
     * 原因码
     */
    private String reasonCode;
    /**
     * 原因
     */
    private String reasonMsg;
}
