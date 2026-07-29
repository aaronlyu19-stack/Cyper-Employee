package cn.caijiajia.lendengine.service.lend.v4.dto.bo;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class LendRouteUserPlan {

    /**
     * 金额
     */
    private Integer amount;

    /**
     * 期次
     */
    private Integer stage;

    /**
     * 还款方式
     */
    private String repayType;

    /**
     * productCd
     */
    private String productCd;

}
