package cn.caijiajia.channelcore.openapi.constant.xykd;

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
public enum Education {

    /**
     * 初中及以下
     */
    JUNIOR_SCHOOL("1",ApplyEducationEnum.JUNIOR_SCHOOL),
    /**
     * 高中或中专
     */
    SENIOR_SCHOOL("2",ApplyEducationEnum.SENIOR_SCHOOL),
    /**
     * 大学专科
     */
    JUNIOR_COLLEGE("3",ApplyEducationEnum.JUNIOR_COLLEGE),
    /**
     * 大学本科(含双学历)
     */
    UNDERGRADUATE("4",ApplyEducationEnum.UNDERGRADUATE),
    /**
     * 研究生
     */
    POSTGRADUATE("6",ApplyEducationEnum.POSTGRADUATE),
    /**
     * 博士
     */
    DOCTOR("7",ApplyEducationEnum.POSTGRADUATE),

    ;

    private final String code;
    private final ApplyEducationEnum educationEnum;

    public static Education valueFrom(String code) {
        return Arrays.stream(Education.values())
                .filter(education -> education.getCode().equals(code))
                .findFirst()
                .orElse(JUNIOR_SCHOOL);
    }
}
