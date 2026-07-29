package cn.caijiajia.channelcore.difference.fql.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 学历
 * @author: xiajiyun
 * @createDate: 2023-03-28 6:39 下午
 */
@Getter
@AllArgsConstructor
public enum FqlApplyEducationEnum {
    JUNIOR_SCHOOL("初中及初中以下", ApplyEducationEnum.JUNIOR_SCHOOL),
    SENIOR_SCHOOL("高中毕业", ApplyEducationEnum.SENIOR_SCHOOL),
    SECONDARY("中专毕业", ApplyEducationEnum.SECONDARY),
    JUNIOR_COLLEGE("大专毕业", ApplyEducationEnum.JUNIOR_COLLEGE),

    UNDERGRADUATE("本科毕业", ApplyEducationEnum.UNDERGRADUATE),
    POSTGRADUATE("硕士毕业", ApplyEducationEnum.POSTGRADUATE),
    DOCTOR("博士毕业", ApplyEducationEnum.DOCTOR);;

    private String value;

    private ApplyEducationEnum applyEducationEnum;


    private static Map<String, FqlApplyEducationEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(FqlApplyEducationEnum.values())
                .forEach(anEnum -> mappings.put(anEnum.getValue(), anEnum));

    }

    public static FqlApplyEducationEnum resolve(String businessCode) {
        return mappings.get(businessCode);
    }


}
