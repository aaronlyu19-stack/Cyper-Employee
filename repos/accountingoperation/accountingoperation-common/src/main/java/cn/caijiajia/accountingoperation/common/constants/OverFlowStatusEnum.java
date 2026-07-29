package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 溢缴款冻结状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/8
 */
@Getter
@AllArgsConstructor
public enum OverFlowStatusEnum {

    FREEZE("冻结"),
    UN_FREEZE("解冻"),
    ;

    private String bizKey;
}
