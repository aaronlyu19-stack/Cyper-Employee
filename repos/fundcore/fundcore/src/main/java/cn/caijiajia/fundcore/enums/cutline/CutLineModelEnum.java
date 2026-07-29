package cn.caijiajia.fundcore.enums.cutline;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by huangshimin on 6/20/23.
 */
@Getter
@AllArgsConstructor
public enum CutLineModelEnum {

    CUT_LINE_MODE_UNION("UNION", "断直连联保模式"),
    CUT_LINE_MODE("INDEPENDENT", "断直连朴道模式"),
    NORMAL("INDEPENDENT", "正常放款模式/独立担保"),
    UNSECURED("UNSECURED", "无担保"),


    ;

    private String model;
    private String desc;
}
