package cn.caijiajia.fundcore.bo.cutline.pdfundcore;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 断直连放款查询结果参数
 *
 * @author chenyeting
 * @date 2022-11-21
 */
@Getter
@Setter
@Builder
public class LendQueryResultReq {
    /**
     * 资方
     */
    private String fund;
    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 资金包
     */
    private String assetId;
    /**
     * 放款业务流水号
     */
    private String bizSerial;
}
