package cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit;

import cn.caijiajia.lendengine.lendapply.util.valextend.IValueExtend;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum LeLoanAuditStatusEnum implements IValueExtend {

    /**
     * contextLoanAuditStatusEnum
     */
    PASS("通过"),
    REJECT("拒绝"),
    ;

    @Getter
    private final String caption;

    LeLoanAuditStatusEnum(String caption) {
        this.caption = caption;
    }

    @Override
    public String fetchVal() {
        return name();
    }

    @Override
    public String fetchDesc() {
        return getCaption();
    }

}
