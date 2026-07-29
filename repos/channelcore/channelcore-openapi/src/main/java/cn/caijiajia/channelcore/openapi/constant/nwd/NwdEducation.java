package cn.caijiajia.channelcore.openapi.constant.nwd;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 学历
 * 0：初中及以下，
 * 1：高中或中专，
 * 2：大学专科，
 * 3：大学本科（含双学历），
 * 4：研究生或以上
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum NwdEducation {

    /**
     * 初中及以下
     */
    JUNIOR_SCHOOL("0", ApplyEducationEnum.JUNIOR_SCHOOL),
    /**
     * 高中或中专
     */
    SENIOR_SCHOOL("1", ApplyEducationEnum.SENIOR_SCHOOL),
    /**
     * 大学专科
     */
    JUNIOR_COLLEGE("2", ApplyEducationEnum.JUNIOR_COLLEGE),
    /**
     * 大学本科(含双学历)
     */
    UNDERGRADUATE("3", ApplyEducationEnum.UNDERGRADUATE),
    /**
     * 研究生
     */
    POSTGRADUATE("4", ApplyEducationEnum.POSTGRADUATE),

    ;

    private final String code;
    private final ApplyEducationEnum educationEnum;

    /**
     * string转换为教育类型枚举
     * @param code code
     * @return NwdEducation
     */
    public static NwdEducation valueFrom(String code) {
        return Arrays.stream(NwdEducation.values())
                .filter(education -> education.getCode().equals(code))
                .findFirst()
                .orElse(JUNIOR_SCHOOL);
    }
}
