package cn.caijiajia.loancore.component.task.base;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;


@Setter
@Getter
@Accessors(chain = true)
public class ShardingTaskBo {
    //数据源
    private String dsName;
    //表索引
    private List<String> tableIndexes;
    //批量处理
    private boolean batchProcess = true;
    //查询条数
    private int limitSize = 1000;
}
