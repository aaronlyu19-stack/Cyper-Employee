package cn.caijiajia.lendengine.service.lendenginelog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendengineLog {

    public static final String BIZ_LEND_APPLY = "lend_apply";
    public static final String BIZ_LEND_RECORD = "lend_record";
    public static final String BIZ_LEND_TRANS = "lend_trans";
    public static final String BIZ_LEND = "lend";

    private String biz;
    private String bizNo;
    private String action;
    private String actionMsg;
    private String extField;
}
