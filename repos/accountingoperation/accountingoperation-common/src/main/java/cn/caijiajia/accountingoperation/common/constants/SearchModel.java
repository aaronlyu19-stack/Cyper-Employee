package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 搜索模式
 * @author xiayu
 */

@Getter
@AllArgsConstructor
public enum SearchModel {

    EXACT("精确"),
    FUZZY("模糊");

    private final String desc;

}
