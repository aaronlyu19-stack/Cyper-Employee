package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 还享花我的账单
 * @author wangtingting
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyBillDetailResp {

    /** 应还账单*/
    RepayBillDetail repayBillDetail;

    /** 待还账单*/
    RepayBillDetail toRepayBillDetail;

    /** 历史账单*/
    HisBill hisBillDetail;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayBillDetail {

        /** 标签*/
        String topTitle;

        /** 账单卡片*/
        BillGeneralCard billGeneralCard;

        /** 商品详情*/
        List<GoodsInfo> goodsInfoList;

        /** 页码*/
        Integer pageNo;

        /** 底部按钮*/
        BottomBar bottomBar;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HisBill {

        /** 标签*/
        String topTitle;

        /** 账单卡片*/
        BillGeneralCard billGeneralCard;

        /** 月账单详情*/
        List<MonthBillInfo> monthBillInfoList;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class MonthBillInfo {

            /** 年份*/
            String billYearStr;

            /** 月份*/
            String billMonthStr;

            /** 账单状态描述*/
            String statusDesc;

            /**月账单金额描述*/
            String billRepayAmountDesc;

            /** 账单详情跳转路径*/
            String billDetailJumpUrl;
        }

        /** 页码*/
        Integer pageNo;

        /** 底部按钮*/
        BottomBar bottomBar;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class GoodsInfo {

        /** 消费日期*/
        String occurDateStr;

        /** 商品描述*/
        String goodsDesc;

        /** 商品金额*/
        String goodsAmountDesc;

        /** 商品订单号*/
        String goodsOrderNo;

        /** 商品详情跳转路径*/
        String goodsDetailJumpUrl;

        /** 消费日期，埋点*/
        String occurDate;

        /** 消费金额，埋点*/
        String goodsAmount;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BillGeneralCard {
        /** 账单卡片title */
        String cardTitle;

        /** 账单卡片最后还款日信息*/
        String repayDateDesc;

        /** 账单卡片待还金额*/
        String repayAmountDesc;

        /** 账单卡片未出账标记*/
        String cardTag;

        /** 出账标记颜色*/
        String cardTagColor;

        /** 账单是否结清*/
        boolean billCleared;

        /** 账单金额描述项目 已过时*/
        List<BillAmountExtItem> billAmountExtItemList;

        /** 账单金额描述项目-富文本*/
        String billAmountExtItemRichText;

        /** 账单金额详情描述-富文本*/
        BillAmountDetailInfo billAmountDetailInfo;

        /** 结清标题*/
        String billClearTitle;

        /** 结清描述*/
        String billClearDesc;


    }
}

