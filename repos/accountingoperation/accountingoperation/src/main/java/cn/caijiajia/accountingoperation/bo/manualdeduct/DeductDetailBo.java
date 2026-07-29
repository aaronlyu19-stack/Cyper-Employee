package cn.caijiajia.accountingoperation.bo.manualdeduct;

import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfoOutResult;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


/**
 * @author xiayu
 */
@Getter
@Setter
public class DeductDetailBo {

    /**
     * 扣款类型
     */
    private DeductTagEnum deductType;

    /**
     * 订单信息
     */
    private List<OrderInfo> orderInfos;

    /**
     * 账单信息
     */
    private List<StmtInfo> stmtInfos;

    /**
     * 卡组信息
     */
    private List<CardInfoOutResult.ManualDeductGroup> manualDeductGroupList;


    /**
     * 订单信息
     */
    @Getter
    @Setter
    public static class OrderInfo {

        private String orderNo;

        private List<String> terms;
    }

    /**
     * 订单信息
     */
    @Getter
    @Setter
    public static class StmtInfo {

        private String stmtNo;

        private List<OrderInfo> terms;
    }

}
