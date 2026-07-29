package cn.caijiajia.channelcore.difference.yqg.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 学历
 1-硕士及以上
 2-本科
 3-大专
 4-高中
 5-中专
 6-初中及以下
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
    JUNIOR_SCHOOL(6,ApplyEducationEnum.JUNIOR_SCHOOL),
    /**
     * 中专
     */
    POLYTECHNIC_SCHOOL(5,ApplyEducationEnum.SENIOR_SCHOOL),
    /**
     * 高中
     */
    SENIOR_SCHOOL(4,ApplyEducationEnum.SENIOR_SCHOOL),
    /**
     * 大学专科
     */
    JUNIOR_COLLEGE(3,ApplyEducationEnum.JUNIOR_COLLEGE),
    /**
     * 大学本科(含双学历)
     */
    UNDERGRADUATE(2,ApplyEducationEnum.UNDERGRADUATE),
    /**
     * 研究生及以上
     */
    POSTGRADUATE(1,ApplyEducationEnum.POSTGRADUATE)

    ;

    private final Integer code;
    private final ApplyEducationEnum educationEnum;

    public static Education valueFrom(Integer code) {
        return Arrays.stream(Education.values())
                .filter(education -> education.getCode().equals(code))
                .findFirst()
                .orElse(JUNIOR_SCHOOL);
    }
}
