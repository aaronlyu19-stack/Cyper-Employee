package cn.caijiajia.feecalculator.common.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangxin
 * @date 2020-05-15 10:28
 */
@Getter
@AllArgsConstructor
public enum AdjustTypeEnum {

    /**
     * 调账类型
     */
    BY_FINAL_PLAN("根据最终分期调账")
    ;


    private String desc;
}
