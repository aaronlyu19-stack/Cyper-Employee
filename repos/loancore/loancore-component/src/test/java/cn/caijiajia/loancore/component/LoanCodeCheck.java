package cn.caijiajia.loancore.component;

import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class LoanCodeCheck {
    public String code;
    public TermComponentType type;
    public Integer amount;
}
