package cn.caijiajia.lendengine.service.networkproxy.dto;

import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class NetworkProxyCodeReq {

    /**
     * 业务流水号，与业务关联
     */
    private String bizSerial;

    private String uid;

    private String bank;

    private String assetId;

    private LendTypeCode lendType;

    public static NetworkProxyCodeReq ofLendSubmitReq(LendApplyInput lendInput) {
        NetworkProxyCodeReq req = new NetworkProxyCodeReq();
        req.setBizSerial(lendInput.getBizSerial());
        req.setUid(lendInput.getUid());
        req.setBank(lendInput.getAssetBank());
        req.setAssetId(lendInput.getAssetProductId());
        req.setLendType(LendTypeCode.LOAN);
        return req;
    }
}
