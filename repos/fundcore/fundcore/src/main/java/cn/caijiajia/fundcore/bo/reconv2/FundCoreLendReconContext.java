package cn.caijiajia.fundcore.bo.reconv2;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundCoreLendReconContext {

    private String bank;

    private String assetId;

    /**
     * 订单表
     */
    private StageOrder stageOrder;

    private Integer firstLoanTag;


    /**
     * 子订单表
     */
    private SubLoanReceipt subLoanReceipt;
}
