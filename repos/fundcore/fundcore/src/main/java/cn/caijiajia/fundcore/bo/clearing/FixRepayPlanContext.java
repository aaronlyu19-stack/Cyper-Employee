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
public class FixRepayPlanContext <T>{

    private String bank;

    private T  bizData;

    /**
     * 指定修复还款计划的场景
     */
    private FixRepayPlanScene fixRepayPlanScene;
}
