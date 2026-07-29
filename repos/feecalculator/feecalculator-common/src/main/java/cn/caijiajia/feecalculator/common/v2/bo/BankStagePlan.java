package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yinjiaqi
 * @Date 2020/5/9 11:13
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("资方还款计划")
public class BankStagePlan {

    private Integer stageNo;

    private Date repaymentDate;

    private Integer principal;

    private Integer interest;

    private Integer warrantyFee;

}
