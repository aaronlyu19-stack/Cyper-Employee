package cn.caijiajia.channelcore.difference.yqg.entity.access;

import cn.caijiajia.channelcore.difference.yqg.constants.access.AccessRejectReason;
import cn.caijiajia.channelcore.difference.yqg.constants.access.AccessStatus;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * <pre>
 * 洋钱罐撞库响应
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
public class YqgAccessResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -2866673742860999732L;
    /**
     * 状态
     *
     * @see AccessStatus
     */
    @JSONField(name = "can_loan")
    private Integer canLoan;
    /**
     * 用户现状
     * status=1时必传
     *
     * @see AccessRejectReason
     */
    @JSONField(name = "reject_reason")
    private Integer rejectReason;
}
