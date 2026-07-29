package cn.caijiajia.channelcore.openapi.constant.htjr;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 学历
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum HtjrEducation {

    /**
     * 中专/高中及以下
     */
    EDUCATION_01("1",ApplyEducationEnum.SENIOR_SCHOOL),

    /**
     * 大学专科
     */
    EDUCATION_02("2",ApplyEducationEnum.JUNIOR_COLLEGE),

    /**
     * 大学本科
     */
    EDUCATION_03("3",ApplyEducationEnum.UNDERGRADUATE),

    /**
     * 硕士及以上
     */
    EDUCATION_04("4",ApplyEducationEnum.POSTGRADUATE),





    ;

    private final String code;
    private final ApplyEducationEnum educationEnum;

    /**
     * 根据代码值获取对应的教育程度枚举项。
     * <p>
     * 该方法通过遍历所有可能的教育程度枚举值，找到与输入代码匹配的枚举项。
     * 如果没有找到匹配的枚举项，则返回默认的教育程度枚举项EDUCATION_01。
     * 这种方法的使用避免了直接通过代码值进行硬编码比较，增加了代码的可维护性和扩展性。
     *
     * @param code 教育程度的代码值
     * @return 对应的教育程度枚举项，如果没有匹配项则返回默认值EDUCATION_01
     */
    public static HtjrEducation valueFrom(String code) {
        // 使用流操作遍历所有HtjrEducation枚举值
        return Arrays.stream(HtjrEducation.values())
                // 筛选出代码值与输入参数code相等的枚举项
                .filter(education -> education.getCode().equals(code))
                // 获取第一个匹配的枚举项，如果不存在则返回默认值EDUCATION_01
                .findFirst()
                .orElse(EDUCATION_01);
    }
}
