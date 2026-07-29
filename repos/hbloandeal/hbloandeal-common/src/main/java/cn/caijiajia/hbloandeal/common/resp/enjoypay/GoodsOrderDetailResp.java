package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 还享花 商品账单详情
 * @author wangtingting
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoodsOrderDetailResp {

    /** 交易金额*/
    String transAmountDesc;

    /** 交易描述*/
    String transStatusInfo;

    /** 商品描述条目*/
    List<GoodsOrderDescribeItem> goodsOrderDescribeItemList;

    /** 关联订单*/
    List<RelationGoodsOrder> relationBillList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RelationGoodsOrder {

        /** 账单描述*/
        String orderDesc;

        /** 账单日期*/
        String transDateStr;

        /**月账单金额描述*/
        String transAmountDesc;

        /** 关联订单号*/
        String relationOrderNo;

        /** 关联订单查询路径*/
        String relationOrderUrl;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class  GoodsOrderDescribeItem {

        /** 账单项目说明*/
        String itemCaption;

        /** 账单项目内容*/
        String itemContent;
    }

}

