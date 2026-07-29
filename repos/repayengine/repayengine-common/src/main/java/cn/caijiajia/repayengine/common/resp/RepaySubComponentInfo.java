package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/06/29 10:48
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaySubComponentInfo {

    /**
     * 还款成分
     */
    private SubComponentsEnum componentsEnum;

    /**
     * 本次还款金额
     */
    private Integer repayAmount;
}
