package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *  @desc  ：修复还款计划job bo
 *  @auth  ：majc
 *  @date  ：2023/4/17
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class FixRepayPlanBo {

    private String bank;
    /**
     * 业务日期 YYYYMMDD
     */
    private String bizDate;

    private List<String> orderNos;

    /**
     * 指定修复还款计划的场景
     */
    private FixRepayPlanScene fixRepayPlanScene;
}
