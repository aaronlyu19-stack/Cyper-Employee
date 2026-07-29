package cn.caijiajia.channelcore.difference.skzx.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 0-国家机关、党群组织、企业、事业单位负责人；
 1-专业技术人员；
 3-办事人员和有关人员；
 4-商业、服务业人员；
 5-农、林、牧、渔、水利业生产人员；
 6-生产、运输设备操作人员及有关人员；
 X- 军人；
 Y-不便分类的其他从业人员；
 Z- 未知。
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum Nature {

    /**
     * 国家机关、党群组织/企事业单位负责人
     */
    CIVIL_SERVANT("0", "EXECUTIVES"),
    /**
     * 专业技术人员
     */
    PROFESSIONAL_TECHNICIANS("1", "PROFESSIONALS"),
    /**
     * 办事人员和有关人员
     */
    CLERK("3", "CLERICA_STAFF"),
    /**
     * 商业、服务业人员
     */
    SALES_OR_SERVICE_WORKERS("4", "SALES_OR_SERVICE_WORKERS"),
    /**
     * 农民
     */
    FARMER("5", "AGRICULTURAL_WORKERS"),
    /**
     * 生产、运输设备操作人员及有关人员
     */
    OPERATORS_OR_DRIVERS("6", "OPERATORS_OR_DRIVERS"),
    /**
     * 军人
     */
    soldier("X", "MILITARY"),
    /**
     * 不便分类的其他从业人员
     */
    OTHER("Y", "OTHERS"),
    /**
     * 未知
     */
    OTHER_1("Z", "OTHERS"),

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
