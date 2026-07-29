package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 职业烈性
 * @author wuxiaoxing
 * @date 2023/7/27 14:45
 */
@Getter
@AllArgsConstructor
public enum HtjrCareerType {
    CAREER_01("1", "工人(生产、加工运输操作人员等)"),
    CAREER_02("2", "销售/中介/业务代表/促销"),
    CAREER_03("3", "保安/防损"),
    CAREER_04("4", "个体工商户"),
    CAREER_05("5", "军人"),
    CAREER_06("6", "公务员和有关人员"),
    CAREER_07("7", "国家机关、企事业单位负责人"),
    CAREER_08("8", "行政机构、企事业单位管理人员"),
    CAREER_09("9", "专业技术人员"),
    CAREER_10("10", "商业、服务业人员"),
    CAREER_11("11", "农、林、牧、渔、水利业生产人员"),
    CAREER_12("12", "经济、金融、法律、教育从业人员"),
    CAREER_13("13", "其他从业人员");

    private final String code;
    private final String workTyp;

    /**
     * 根据代码值获取相应的职业类型。
     * 该方法通过遍历所有可能的职业类型，找到与输入代码匹配的职业类型。如果找不到匹配的类型，
     * 则默认返回 CAREER_13 职业类型。
     * 这种方法的设计允许在不修改代码的情况下，轻松添加新的职业类型，只需保证代码的唯一性。
     *
     * @param code 职业类型的代码，用于查找对应的职业类型。
     * @return 对应于输入代码的职业类型，如果找不到，则返回默认的职业类型 CAREER_13。
     */
    public static HtjrCareerType valueFrom(String code) {
        // 使用流式编程遍历所有职业类型
        return Arrays.stream(HtjrCareerType.values())
                // 筛选出代码与输入参数匹配的职业类型
                .filter(careerType -> careerType.getCode().equals(code))
                // 获取第一个匹配的职业类型，如果不存在则返回默认值
                .findFirst()
                .orElse(CAREER_13);
    }

}

