package cn.caijiajia.channelcore.difference.skzx.constants.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 10-研究生；
 20-大学本科(简称“大学”)；
 30-大学专科和专科学校(简称“大 专”)
 60-高中；
 70-初中；
 80-小学；
 90-文盲或半文盲；
 99-未知。
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum Education {

    /**
     * 小学
     */
    PRIMARY_SCHOOL("80",ApplyEducationEnum.PRIMARY_SCHOOL),
    /**
     * 初中及以下
     */
    JUNIOR_SCHOOL("70",ApplyEducationEnum.JUNIOR_SCHOOL),
    /**
     * 1高中或中专
     */
    SENIOR_SCHOOL("60",ApplyEducationEnum.SENIOR_SCHOOL),
    /**
     * 2大学专科
     */
    JUNIOR_COLLEGE("30",ApplyEducationEnum.JUNIOR_COLLEGE),
    /**
     * 3大学本科(含双学历)
     */
    UNDERGRADUATE("20",ApplyEducationEnum.UNDERGRADUATE),
    /**
     * 4研究生及以上
     */
    POSTGRADUATE("10",ApplyEducationEnum.POSTGRADUATE),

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
