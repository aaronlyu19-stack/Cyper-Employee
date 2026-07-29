package cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning;

import lombok.Data;

/**
 * <pre>
 * 苏宁银行线下还款查询请求
 * </pre>
 * Created by maxinyu on 2022-03-25.
 */
@Data
public class SuningOrderQueryReq {

    private String uid;
    /** 手机号 */
    private String mobileNo;
    /** 客户号 */
    private String customerNo;

}
