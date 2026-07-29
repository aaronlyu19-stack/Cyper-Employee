package cn.caijiajia.channelcore.difference.tckj.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 工作性质
 * 1公司员工
 * 2个体工商户
 * 3自由职业者
 * 4农民
 * 11国家机关、党群组织/企事业单位负责人
 * 12专业技术人员
 * 13办事人员和有关人员
 * 15 其他
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum Nature {

    /**
     * 1公司员工
     */
    SALARYMAN("1", "工薪族"),
    /**
     * 2个体工商户
     */
    SELF_EMPLOYED("2", "个体户"),
    /**
     * 3自由职业者
     */
    LIBERAL_PROFESSIONS("3", "自由职业"),
    /**
     * 4农民
     */
    FARMER("4", "其他"),
    /**
     * 11国家机关、党群组织/企事业单位负责人
     */
    CIVIL_SERVANT("11", "其他"),
    /**
     * 12专业技术人员
     */
    PROFESSIONAL_TECHNICIANS("12", "其他"),
    /**
     * 13办事人员和有关人员
     */
    CLERK("13", "其他"),
    /**
     * 其他
     */
    OTHER("15", "其他"),

    ;
    private final String code;
    private final String workTyp;

    public static Nature valueFrom(String code) {
        return Arrays.stream(Nature.values())
                .filter(nature -> nature.getCode().equals(code))
                .findFirst()
                .orElse(OTHER);
    }

}
