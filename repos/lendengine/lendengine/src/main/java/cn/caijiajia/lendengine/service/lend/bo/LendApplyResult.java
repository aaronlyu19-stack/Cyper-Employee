package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.bo.CardDom;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.constant.VcodeTemplate;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/18 12:35
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendApplyResult {

    /**
     * 借款卡信息
     */
    private CardDom lendCard;
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款方产品
     */
    private String assetProductId;
    /**
     * vcode模板
     */
    private VcodeTemplate vcodeTemplate;
    /**
     * 动码手机号
     */
    private String vcodeMobile;

    private UserInfo userInfo;

    /**
     * 是否勾选协议
     */
    private Boolean needSelectContract = true;
    /**
     * 是否显示放款方
     */
    private Boolean needShowAssetBank = true;

    /**
     * 真实账户类型 accountype
     */
    private String accountType;

    private List<AssetBank> assetBanks;

    /**
     * 网络代理编码
     */
    private NetworkProxyCodeResp networkProxy;

    /**
     * 后置阻断 + 补件
     */
    private LendRiskBlockOutputForLendSubmit lendRiskBlockOutput;

    public NetworkProxyCodeResp fetchNetworkProxy() {
        if (networkProxy == null) {
            networkProxy = new NetworkProxyCodeResp();
        }
        return networkProxy;
    }
}

