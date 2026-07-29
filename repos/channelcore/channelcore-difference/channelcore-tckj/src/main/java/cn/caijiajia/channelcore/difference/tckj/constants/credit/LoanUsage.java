package cn.caijiajia.channelcore.difference.tckj.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 借款用途
 * 0: 个人日常消费（默认选中）
 * 2: 装修
 * 3: 旅游
 * 4: 教育
 * 5: 医疗
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum LoanUsage {
    /**
     * 个人日常消费
     */
    PERSONAL_CONSUMPTION(0),
    /**
     * 装修
     */
    RENOVATION(2),
    /**
     * 旅游
     */
    TRAVEL(3),
    /**
     * 教育
     */
    EDUCATION(4),
    /**
     * 医疗
     */
    MEDICAL_CARE(5),
    ;
    private final Integer code;
}
