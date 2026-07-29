package cn.caijiajia.fundcore.bo.prelend;

import cn.caijiajia.bankgateway.common.bo.LendFundBo;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 胡彪
 * @date 2020-03-17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LendFundQueryResp implements IBaseResult {
    /**
     * 状态
     */
    private StatusEnum status;


    /**
     * 返回码
     */
    private String retCode;


    /**
     * 返回描述
     */
    private String retMsg;

    /**
     * 放款资方
     */
    private LendFundBo fund;
}
