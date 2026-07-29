package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.file;

import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 还款计划减免科目
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/27
 */
@Getter
@Setter
public class ReduceSubject {

    /**
     * 减免类型
     * OVERDUE_REDUCE 催收减免
     * MAKETING_REDUCE 营销减免
     */
    private String reduceType = "OVERDUE_REDUCE";
    /**
     * 科目类型
     */
    private String subjectType;
    /**
     * 金额
     */
    private Integer amount;
}
