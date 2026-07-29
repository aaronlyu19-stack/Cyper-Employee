package cn.caijiajia.channelcore.service.bo.contract;


import cn.caijiajia.channelcore.enums.Indicator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by xun.wang on 2021/04/12.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContractVo {

    private String contractId;
    private String contractName;
    private String contractUrl;
    private String templateCode;
    /**
     * 是否强制弹出显示 1-是 0-否 默认0
     */
    private Integer forcePopup;

    private String ids;

    private Indicator equityIndicator;

}
