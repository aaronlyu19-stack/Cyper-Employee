package cn.caijiajia.loancore.common.type;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 担保模式
 * @author wangtaotao
 */
@AllArgsConstructor
@Getter
public enum GuaranteeType {

    INDEPENDENT("独立担保"),
    INDEPENDENT_B("独立担保-B"),
    UNION("联合担保"),
    UNSECURED("无担保");

    private final String desc;

}
