package cn.caijiajia.loancore.component.task.base;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.annotation.Nullable;

@Setter
@Getter
@Accessors(chain = true)
public class ShardingTaskFetchBo<T> {
    @Nullable
    private String tableIndex;
    private int limitSize = 1000;
    private T preMax;
}
