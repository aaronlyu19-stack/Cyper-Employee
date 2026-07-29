package cn.caijiajia.channelcore.difference.fql.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 婚姻编码
 * @author: xiajiyun
 * @createDate: 2023-03-29 1:57 下午
 */
@Getter
@AllArgsConstructor
public enum FqlMaritalStatusEnum {

    MARRIED_WITH_CHILDREN("1", "已婚有子女", ApplyMarriageEnum.MARRIAGED),
    MARRIED_WITHOUT_CHILDREN("2", "已婚无子女", ApplyMarriageEnum.MARRIAGED),
    UNMARRIED("3", "未婚", ApplyMarriageEnum.UN_MARRIAGED),
    DIVORCE("4", "离异", ApplyMarriageEnum.OTHERS),
    OTHER("5", "其他", ApplyMarriageEnum.OTHERS),
    BEREAVEMENT_OF_A_SPOUSE("6", "丧偶", ApplyMarriageEnum.OTHERS),
    ;


    private String value;

    private String desc;

    private ApplyMarriageEnum marriageEnum;


    private static Map<String, FqlMaritalStatusEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(FqlMaritalStatusEnum.values())
                .forEach(anEnum -> mappings.put(anEnum.getValue(), anEnum));

    }

    public static FqlMaritalStatusEnum resolve(String businessCode) {
        return mappings.get(businessCode);
    }
}
