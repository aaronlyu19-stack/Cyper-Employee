package cn.caijiajia.fundcore.bo.contract;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ListContractUrlResp implements IBaseResult {
    /**
     * 合同url集合
     */
    private List<Contract> contractList;

    private StatusEnum status;

    private String retCode;

    private String retMsg;

    /**
     * 强弹协议链接地址
     */
    private String popupProtocolUrl;

    /**
     * 强弹协议名称
     */
    private String popupProtocolName;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Contract {
        private String url;
        private String contractName;

    }
}
