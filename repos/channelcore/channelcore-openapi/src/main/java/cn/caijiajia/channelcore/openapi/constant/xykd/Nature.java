package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 工作性质
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum Nature {

    /**
     * 公务员或企事业单位负责人
     */
    CIVIL_SERVANT("10000", "EXECUTIVES"),
    /**
     * 专业技术人员
     */
    PROFESSIONAL_TECHNICIANS("20000", "PROFESSIONALS"),
    /**
     * 公司员工
     */
    SALARYMAN("30000", "PROFESSIONALS"),
    /**
     * 办事人员和有关人员
     */
    CLERK("40000", "SALES_OR_SERVICE_WORKERS"),
    /**
     * 农民
     */
    FARMER("50000", "AGRICULTURAL_WORKERS"),
    /**
     * 生产制造及有关人员
     */
    MANUFACTURING("60000", "OPERATORS_OR_DRIVERS"),
    /**
     * 军人
     */
    MILITARY("70000", "MILITARY"),
    /**
     * 其他
     */
    OTHER("80000", "OTHERS"),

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
