package cn.caijiajia.fundcore.bo.workorder;

import lombok.*;

/**
 * 查询工单进度请求 DTO
 *
 * @Author fuxiaofei
 * @Date 2026-05-14
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueryProgressReq {

    /** 资方编码 */
    private String channel;

    /** 资方工单编号（与bizNo二选一） */
    private String channelWorkOrderNo;

    /** 还呗内部工单编号（与channelWorkOrderNo二选一） */
    private String workOrderNo;
}
