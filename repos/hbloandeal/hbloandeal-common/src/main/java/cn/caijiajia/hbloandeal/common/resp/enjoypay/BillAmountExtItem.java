package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 还享花 账单金额描述项目
 * @author wangtingting
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillAmountExtItem {

    /** 账单金额描述内容*/
    String content;

    /** 账单明细*/
    BillAmountDescribe billAmountDescribe;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BillAmountDescribe {

        /** 计算公式*/
        String content;

        /** 账单项目明细*/
        List<BillAmountDescribeItem> billAmountDescribeItemList;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class  BillAmountDescribeItem {

        /** 账单项目说明*/
        String itemCaption;

        /** 账单项目内容*/
        String itemContent;
    }
}

