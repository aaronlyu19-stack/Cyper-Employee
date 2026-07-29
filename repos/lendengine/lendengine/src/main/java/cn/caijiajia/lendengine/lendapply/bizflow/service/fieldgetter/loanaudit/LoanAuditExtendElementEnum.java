package cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.loanaudit;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.Getter;

/**
 * @author limingliang
 */
public enum LoanAuditExtendElementEnum implements IElementProvided {

    /**
     * input
     */
    TE_FLAG("TE_FLAG", "风控降额标识"),
    PASS_REDUCE_LEND("IfpassReduce", "风险降额通过标识"),
    PASS_REDUCE_LIMIT("passReduceLimit", "风险降额通过目标金额"),
    API_REJECT_HL_OWNER("api_reject_hl_owner", "api风控审核外部渠道"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    LoanAuditExtendElementEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
