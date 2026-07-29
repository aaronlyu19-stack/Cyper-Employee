package cn.caijiajia.channelcore.difference.fql.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 职业
 * @author: xiajiyun
 * @createDate: 2023-03-29 2:25 下午
 */
@Getter
@AllArgsConstructor
public enum FqlWorkTypeEnum {

    WORK_1("1", "国家机关、党群组织、企业、事业单位负责人"),
    WORK_2("2", "专业技术人员"),
    WORK_3("3", "办事人员和有关人员"),
    WORK_4("4", "商业、服务业人员"),
    WORK_5("5", "农、林、牧、渔、水利业生产人员"),
    WORK_6("6", "生产、运输设备操作人员及有关人员"),
    WORK_7("7", "军人"),
    WORK_8("8", "不便分类的其他从业人员"),
    WORK_9("9", "学生"),
    ;

    private String value;

    private String desc;


    private static Map<String, FqlWorkTypeEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(FqlWorkTypeEnum.values())
                .forEach(anEnum -> mappings.put(anEnum.getValue(), anEnum));

    }

    public static FqlWorkTypeEnum resolve(String businessCode) {
        return mappings.get(businessCode);
    }

}
