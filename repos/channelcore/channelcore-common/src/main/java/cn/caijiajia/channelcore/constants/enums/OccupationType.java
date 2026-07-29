package cn.caijiajia.channelcore.constants.enums;

import java.util.Arrays;
import java.util.Optional;

/**
 * 职业类别枚举类
 * 定义国家机关、各行业从业人员等职业分类
 *
 * @author wangtaotao
 */
public enum OccupationType {

    /**
     * 国家机关、党群组织、企业、事业单位负责人
     */
    EXECUTIVES("国家机关、党群组织、企业、事业单位负责人"),

    /**
     * 专业技术人员
     */
    PROFESSIONALS("专业技术人员"),

    /**
     * 办事人员和有关人员
     */
    CLERICA_STAFF("办事人员和有关人员"),

    /**
     * 商业、服务业人员
     */
    SALES_OR_SERVICE_WORKERS("商业、服务业人员"),

    /**
     * 农、林、牧、渔、水利业生产人员
     */
    AGRICULTURAL_WORKERS("农、林、牧、渔、水利业生产人员"),

    /**
     * 生产、运输设备操作人员及有关人员
     */
    OPERATORS_OR_DRIVERS("生产、运输设备操作人员及有关人员"),

    /**
     * 军人
     */
    MILITARY("军人"),

    /**
     * 不便分类的其他从业人员
     */
    OTHERS("不便分类的其他从业人员");

    /**
     * 职业类别描述（中文名称）
     */
    private final String description;

    /**
     * 构造方法
     *
     * @param description 职业类别描述
     */
    OccupationType(String description) {
        this.description = description;
    }

    /**
     * 根据描述查找对应的枚举值
     *
     * @param description 职业类别描述
     * @return 对应的枚举值（Optional包装，避免空指针）
     */
    public static Optional<OccupationType> getByDescription(String description) {
        return Arrays.stream(values())
                .filter(type -> type.description.equals(description))
                .findFirst();
    }

    /**
     * 获取职业类别描述
     *
     * @return 中文描述
     */
    public String getDescription() {
        return description;
    }
}