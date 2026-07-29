package cn.caijiajia.accountingoperation.constant;

import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;
import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/19 10:23
 */
public enum BelongTagEnum {
    /**
     *
     */
    ZHONGHEXIN("中禾信"),
    SHUHE("数禾"),
    FOCUS_LOAN("小贷"),
    XIAODAI("小贷"),
    SHUJI("数极"),
    ZHIHE("智禾");

    private String description;

    BelongTagEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public static List<String> getBelongTagList() {
        return Arrays.asList(ArrayUtils.toStringArray(BelongTagEnum.values()));
    }
}
