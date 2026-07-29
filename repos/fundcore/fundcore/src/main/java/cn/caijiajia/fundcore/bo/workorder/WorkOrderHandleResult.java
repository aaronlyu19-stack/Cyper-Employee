package cn.caijiajia.fundcore.bo.workorder;

import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 工单回传资方请求 DTO
 * 字段与 {@link HandleResultReq} 保持一致，仅额外携带 fundcore 已映射好的 settlementResult。
 * settlementResult 依赖 fundcore 配置中心映射，故在 fundcore 构建后下发，fundgw 脚本层直接取用；
 * 其余资方字段（serno/bizNo/sts/finishTime/resultDesc 等）的名称转换由 fundgw 脚本层完成。
 *
 * @Author fuxiaofei
 * @Date 2026-05-14
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkOrderHandleResult {

    /** 资方编码 */
    private String channel;

    /** 客服系统工单号 */
    private String workOrderNo;

    /** 资方工单号 */
    private String channelWorkOrderNo;

    /** 处理状态 */
    private String handleStatus;

    /** 处理内容 */
    private String handleContent;

    /** 处理时间 */
    private Date handleTime;

    /** 反馈文件信息 */
    private List<HandleResultReq.FileInfo> files;

    /** 处理方式（中文值，如常规业务办理等） */
    private String handleMethod;

    /** 资方特殊化数据 */
    private JSONObject extendParams;

    /** fundcore 已映射的和解结果（枚举名：SETTLEMENT/NO_SETTLEMENT/UNKNOWN/LOST_CONTACT），资方码值由 fundgw 脚本层转换（仅完结时构建） */
    private String settlementResult;

    /** 跟进记录（工单进度查询时回传，工单结果回传场景为空） */
    private List<FollowRecord> followRecords;

    /**
     * 跟进记录
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FollowRecord {
        /** 跟进时间 */
        private String followTime;
        /** 跟进详情 */
        private String followDetail;
    }
}
