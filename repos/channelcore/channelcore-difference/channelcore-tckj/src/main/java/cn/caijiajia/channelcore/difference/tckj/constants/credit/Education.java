package cn.caijiajia.channelcore.difference.tckj.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 学历
 * 0初中及以下
 * 1高中或中专
 * 2大学专科
 * 3大学本科(含双学历)
 * 4研究生及以上
 * 5其他
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum Education {

    /**
     * 0初中及以下
     */
    JUNIOR_SCHOOL("0",ApplyEducationEnum.JUNIOR_SCHOOL),
    /**
     * 1高中或中专
     */
    SENIOR_SCHOOL("1",ApplyEducationEnum.SENIOR_SCHOOL),
    /**
     * 2大学专科
     */
    JUNIOR_COLLEGE("2",ApplyEducationEnum.JUNIOR_COLLEGE),
    /**
     * 3大学本科(含双学历)
     */
    UNDERGRADUATE("3",ApplyEducationEnum.UNDERGRADUATE),
    /**
     * 4研究生及以上
     */
    POSTGRADUATE("4",ApplyEducationEnum.POSTGRADUATE),
    /**
     * 5其他,当小学处理
     */
    PRIMARY_SCHOOL("5",ApplyEducationEnum.PRIMARY_SCHOOL),

    ;

    private final String code;
    private final ApplyEducationEnum educationEnum;

    public static Education valueFrom(String code) {
        return Arrays.stream(Education.values())
                .filter(education -> education.getCode().equals(code))
                .findFirst()
                .orElse(PRIMARY_SCHOOL);
    }
}
