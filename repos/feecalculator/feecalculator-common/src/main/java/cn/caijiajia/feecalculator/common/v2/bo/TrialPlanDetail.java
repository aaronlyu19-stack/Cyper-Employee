package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yinjiaqi
 * @Date 2020/5/9 15:00
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrialPlanDetail {

    @ApiModelProperty("本金")
    private Integer principal;

    @ApiModelProperty("实际利息")
    private Integer interest;

    @ApiModelProperty("期数")
    private Integer stageNo;

    @ApiModelProperty("应还款日")
    private Date repaymentDate;

    public Integer getAmount(){
        return IntegerUtil.add(principal, interest);
    }

}
