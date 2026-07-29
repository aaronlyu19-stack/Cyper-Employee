package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description: 担保模式
 * @Date:Create: in 2023/11/21 15:25
 */
@AllArgsConstructor
@Getter
public enum FundGuaranteeModelEnum {
    INDEPENDENT("独立担保"),
    UNION("联合担保"),
    NONE("无担保"),
    ;

    private final String desc;

}
