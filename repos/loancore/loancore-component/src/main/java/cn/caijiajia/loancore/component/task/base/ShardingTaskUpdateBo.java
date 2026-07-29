package cn.caijiajia.loancore.component.task.base;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.annotation.Nullable;

@Setter
@Getter
@Accessors(chain = true)
public class ShardingTaskUpdateBo<T> {
    @Nullable
    private String tableIndex;
    private T item;
    private Boolean success;
}
