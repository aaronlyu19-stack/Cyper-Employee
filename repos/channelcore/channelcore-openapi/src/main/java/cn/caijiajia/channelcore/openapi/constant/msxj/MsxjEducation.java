package cn.caijiajia.channelcore.openapi.constant.msxj;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 学历
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjEducation {

    EDUCATION_LE05("LE05",	"大学专科/专科学院", ApplyEducationEnum.JUNIOR_COLLEGE),
    EDUCATION_LE06("LE06",	"大学本科", ApplyEducationEnum.UNDERGRADUATE),
    EDUCATION_LE07("LE07",	"硕士", ApplyEducationEnum.POSTGRADUATE),
    EDUCATION_LE08("LE08",	"博士及以上", ApplyEducationEnum.DOCTOR),
    EDUCATION_LE09("LE09",	"高中/中专/技校", ApplyEducationEnum.SENIOR_SCHOOL),
    EDUCATION_LE10("LE10",	"初中", ApplyEducationEnum.JUNIOR_SCHOOL),
    EDUCATION_LE11("LE11",	"初中以下", ApplyEducationEnum.PRIMARY_SCHOOL);

    private final String code;
    private final String msg;
    private final ApplyEducationEnum applyEducation;
}
