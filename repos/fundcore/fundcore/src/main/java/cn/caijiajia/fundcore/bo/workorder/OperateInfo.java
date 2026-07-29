package cn.caijiajia.fundcore.bo.workorder;

import lombok.*;

import java.util.List;

/**
 * 工单操作日志 operate_info 字段实体。
 * 统一承载 work_order_operate_log.operate_info 的结构，替代各处用字符串 key 手搓 JSON 的写法。
 * 不同操作类型按需填充字段，未填充字段序列化时省略（fastjson 默认不输出 null），保持与历史报文兼容。
 *
 * @Author fuxiaofei
 * @Date 2026-06-03
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperateInfo {

    /** 我方工单号：operate_log 仅有 channelWorkOrderNo 列，回退场景同号对应多工单，靠此字段精确区分具体工单 */
    private String workOrderNo;

    /** 资方工单号 */
    private String channelWorkOrderNo;

    /** 资方原始文件信息（追加任务据此下载附件） */
    private String channelFileInfo;

    /** 追加内容（追加任务回写客服系统日志用） */
    private String content;

    /** 工单处理状态（客服系统回传的原始状态） */
    private String handleStatus;

    /** 处理内容 */
    private String handleContent;

    /** 处理方式（中文值，fundcore 据此映射 settlementResult） */
    private String handleMethod;

    /** 回传附件元信息（仅 bucket/folder/fileName/originalFileName，不含有时效的 url） */
    private List<HandleResultReq.FileInfo> downloadFiles;
}
