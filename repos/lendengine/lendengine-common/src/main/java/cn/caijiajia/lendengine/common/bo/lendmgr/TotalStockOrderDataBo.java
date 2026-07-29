package cn.caijiajia.lendengine.common.bo.lendmgr;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Name: cn.caijiajia.lendengine.common.bo<br>
 * Date: 2020-04-13<br>
 * Time: 11:09<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("总积压数据")
public class TotalStockOrderDataBo {

    private String totalStockAmount;

    private String totalStockCnt;

    private String riskStockCnt;

    private String riskStockAmount;

    private String fundCoreStockCnt;

    private String fundCoreStockAmount;

    private String leStockCnt;

    private String leStockAmount;
}

