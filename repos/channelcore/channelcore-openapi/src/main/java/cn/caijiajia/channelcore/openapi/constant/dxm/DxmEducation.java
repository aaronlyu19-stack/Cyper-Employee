package cn.caijiajia.channelcore.openapi.constant.dxm;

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
public enum DxmEducation {

    /**
     * 博士及以上
     */
    EDUCATION_01("01",ApplyEducationEnum.DOCTOR),
    /**
     * 硕士
     */
    EDUCATION_02("02",ApplyEducationEnum.POSTGRADUATE),

    /**
     * 硕士及以上
     */
    EDUCATION_03("03",ApplyEducationEnum.POSTGRADUATE),

    /**
     * 大学本科
     */
    EDUCATION_04("04",ApplyEducationEnum.UNDERGRADUATE),

    /**
     * 大学专科
     */
    EDUCATION_05("05",ApplyEducationEnum.JUNIOR_COLLEGE),

    /**
     * 中专/中等技校
     */
    EDUCATION_06("06",ApplyEducationEnum.SECONDARY),

    /**
     * 技术学校
     */
    EDUCATION_07("07",ApplyEducationEnum.SECONDARY),

    /**
     * 高中/中专
     */
    EDUCATION_08("08",ApplyEducationEnum.SENIOR_SCHOOL),

    /**
     * 初中及以下
     */
    EDUCATION_09("09",ApplyEducationEnum.JUNIOR_SCHOOL),

    /**
     * 小学
     */
    EDUCATION_10("10",ApplyEducationEnum.PRIMARY_SCHOOL),

    /**
     * 文盲或半文盲
     */
    EDUCATION_11("11",ApplyEducationEnum.PRIMARY_SCHOOL),

    ;

    private final String code;
    private final ApplyEducationEnum educationEnum;

    public static DxmEducation valueFrom(String code) {
        return Arrays.stream(DxmEducation.values())
                .filter(education -> education.getCode().equals(code))
                .findFirst()
                .orElse(EDUCATION_11);
    }
}
