package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import lombok.*;

import java.util.List;

/**
 * 资方还款计划查询
 *
 * @Author 胡彪
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayPlanQueryResult implements IBaseResult {

    /**
     * 是否查询成功
     */
    private StatusEnum status;

    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回描述
     */
    private String retMsg;

    /**
     * 还款计划列表
     */
    private List<BankStagePlanBo> plans;

}
