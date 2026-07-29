package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 账单金额详情描述-富文本
 * @author gyk
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillAmountDetailInfo {

    List<BillAmountDescribeItem> darkInfo;

    List<BillAmountDescribeItem> brightInfo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class  BillAmountDescribeItem {

        /** 计算公式*/
        String content;

        /** 账单项目说明*/
        String itemCaption;

        /** 账单项目内容*/
        String itemContent;
    }
}

