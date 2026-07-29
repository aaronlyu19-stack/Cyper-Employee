package cn.caijiajia.accountingoperation.acl.loan;

import lombok.Data;

import java.util.List;

/**
 * @author wuyichao
 */
@Data
public class StageOrder {

    private String orderNo;

    private Integer principal;

    private String uid;

    private String accountNo;

    private String businessType;

    private LendStatus status;

    private Integer stage;

    private String channel;

    private Integer productId;

    private Integer groupId;

    private String product;

    private String lendCardId;

    private String assetId;

    private List<StagePlan> stagePlans;

    public enum LendStatus {
        /* 放款成功 */
        LENDING,
        /* 结清 */
        PAY_OFF,
        /* 放款失败 */
        LEND_FAIL,
        /* 未知 */
        UNKNOWN
    }

}
