package cn.caijiajia.loancore.common.type;

import lombok.Getter;

/**
 * 文件任务状态枚举
 *
 * @author wangzhicheng
 **/
@Getter
public enum FileTaskStatusEnum {
    INIT,
    SUCCESS,
    PROCESSING,
    READY,
    FAIL
}
