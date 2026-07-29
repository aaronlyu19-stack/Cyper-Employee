package cn.caijiajia.accountingoperation.common.resp.tag;

import lombok.Data;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2022-04-22.
 */
@Data
public class TagApplyResult {

    /**
     * 归属方
     */
    private String bank;
    /**
     * 剩余未还本金
     */
    private long leftPrincipal;
    /**
     * 剩余未还利息
     */
    private long leftFee;
    /**
     * 剩余未还担保费
     */
    private long leftWarrantyFee;
    /**
     * 剩余未还罚息
     */
    private long leftInterest;
    /**
     * 剩余未还违约金
     */
    private long leftLateFee;

}
