package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/06/29 09:57
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTotalComponentInfo {
    /**
     * 还款成分
     */
    private ComponentInfoEnum componentsEnum;

    /**
     * 本次还款金额
     */
    private Integer repayAmount;
}
