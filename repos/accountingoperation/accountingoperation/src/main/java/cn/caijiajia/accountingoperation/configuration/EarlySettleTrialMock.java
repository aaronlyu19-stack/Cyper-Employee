package cn.caijiajia.accountingoperation.configuration;

import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author GengZhuozhuo
 * @date 2019-05-10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EarlySettleTrialMock {

    /**
     * 海尔提前结清mock开关，1-打开，0-关闭
     */
    private Integer mockSwitch = 0;

    /**
     * 海尔试算返回的结果数据
     */
    private PreRepayResp preRepayResp;
}
