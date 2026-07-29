package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

/**
 * <pre>
 * 授信申请审核结果查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/20
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryCredit {

    /**
     * 审核状态
     */
    private String status;
    /**
     * 拒绝原因
     */
    private String refuseReason;
}
