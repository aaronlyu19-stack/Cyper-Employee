package cn.caijiajia.fundcore.bo.contract;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractUrlResp implements IBaseResult {
    /**
     * 合同url
     */
    private String contractUrl;

    /**
     * 合同名
     */
    private String contractName;


    private StatusEnum status;

    private String retCode;

    private String retMsg;
}
