package cn.caijiajia.accountingoperation.bo.log;

import lombok.*;

/**
 * @description: 日志监控BO
 * @author: xiajiyun
 * @createDate: 2022-02-23 2:08 下午
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class AoLogMonitorBo {

    /**
     * 请求id
     */
    private String requestId;

    /**
     * 指标key
     */
    private String bizKey;

    /**
     * 指标描述
     */
    private String desc;

    /**
     * 扩展信息
     */
    private String ext;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 标签类型
     */
    private String tagType;

    /**
     * 耗时
     */
    private Long consumeTime;

}
