package cn.caijiajia.lendengine.common.bo.lendmgr;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Name: cn.caijiajia.lendengine.common.bo.lendmgr<br>
 * Date: 2020-04-13<br>
 * Time: 11:17<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("积压订单报表")
public class TotalStockOrderDataByBankBo {

    private String bank;

    private String bankName;

    private long totalStockAmount;

    private long totalStockCnt;

    private long riskStockCnt;

    private long riskStockAmount;

    private long fundCoreStockCnt;

    private long fundCoreStockAmount;

    private long leStockCnt;

    private long leStockAmount;
}
