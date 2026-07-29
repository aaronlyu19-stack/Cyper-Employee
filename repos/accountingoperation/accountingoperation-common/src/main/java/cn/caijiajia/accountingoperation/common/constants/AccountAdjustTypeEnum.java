package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/6/10
 * time 下午1:56
 *
 * @author lilongsheng
 */

@Getter
@AllArgsConstructor
public enum AccountAdjustTypeEnum {
    UP("001","调增","UP"),
    DOWN("002","调减","DOWN");

    private String code;
    private String name;
    private String bizName;
}
