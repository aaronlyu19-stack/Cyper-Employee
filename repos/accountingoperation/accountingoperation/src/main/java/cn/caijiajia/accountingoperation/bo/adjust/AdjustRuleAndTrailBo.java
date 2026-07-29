package cn.caijiajia.accountingoperation.bo.adjust;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2023-01-11 11:07 上午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdjustRuleAndTrailBo implements Serializable {

    private static final long serialVersionUID = 3311599980415493631L;

    /**
     * 操作人
     */
    private String operatorId;

    /**
     * 调整总金额, 不调用算费接口的时候可以为空
     */
    private Integer totalAmount;

    /**
     * uid最大逾期天数
     */
    private Integer maxOverDueDays;

    /**
     * 调账方向
     */
    private DirectionEnum directionEnum;

    /**
     * 调整分类
     */
    private String adjustType;

}
