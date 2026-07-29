package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 期供处理类型
 *
 * @author huyc
 */
@Getter
@AllArgsConstructor
public enum TermDealType {


    /**
     * 逾期超限，停息停费
     */
    S(false),

    ;

    /**
     * 是否正常出息
     */
    private final boolean isAcruPen;


}
