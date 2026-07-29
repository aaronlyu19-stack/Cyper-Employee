package cn.caijiajia.loancore.loancorebatch.datamigrate.bo;

import lombok.*;

/**
 * <pre>
 * 数据修复通用bo
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/30
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DataBatchHandleExternalData {

    /**
     * 总分区数
     */
    private Integer shardingTotal = 1;
    /**
     * 当前分区
     */
    private Integer shardingItem = 0;
    /**
     * 每次异步处理线程数
     */
    private Integer nThread = 5;
    /**
     * 每次执行数据量
     */
    private Integer limit = 500;
    /**
     * 数据修复类型
     */
    private String taskType;
}
