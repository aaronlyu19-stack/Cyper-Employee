package cn.caijiajia.channelcore.openapi.constant.ksqb;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 学历
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbDegree {
    PRIMARY_SCHOOL("小学",ApplyEducationEnum.PRIMARY_SCHOOL),
    JUNIOR_HIGH_SCHOOL("初中",ApplyEducationEnum.JUNIOR_SCHOOL),
    HIGHER_SCHOOL("高中",ApplyEducationEnum.SENIOR_SCHOOL),
    TECHNICAL_SECONDARY_SCHOOL("中专",ApplyEducationEnum.SECONDARY),
    JUNIOR_COLLEGE("大专",ApplyEducationEnum.JUNIOR_COLLEGE),
    UNIVERSITY("大学",ApplyEducationEnum.UNDERGRADUATE),
    MASTER("研究生",ApplyEducationEnum.POSTGRADUATE),
    DOCTORAL("博士",ApplyEducationEnum.DOCTOR),
    ;

    private String desc;
    private final ApplyEducationEnum educationEnum;

}
