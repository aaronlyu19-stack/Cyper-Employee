package cn.caijiajia.repayengine.common.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RepayGrayConfig {

    /**
     * 接口版本号
     */
    private String grayVersion;
    /**
     * 灰度标识
     */
    private String grayTag;
    /**
     * 还款订单所属的资方，暂不支持多订单场景下的跨资方灰度
     */
    private String assetBank;
    /**
     * 还款订单所属的资金包
     */
    private String assetId;
    /**
     * 还款方式：主动还款、系统批扣、人工还款、线下还款
     */
    private List<String> repayWayList;
    /**
     * 资产类型：轻资产、重资产
     */
    private List<String> assetTypeList;
    /**
     * 资产标识：ENJOY_PAY,REPAY_ANY等，可自定义扩展
     */
    private List<String> assetTagList;
    /**
     * 还款申请信息来源
     */
    private List<String> reqSourceList;
    /**
     * 支持灰度的支付方式
     */
    private List<String> inPayTypeList;
    /**
     * 不支持灰度的支付方式
     */
    private List<String> exPayTypeList;
    /**
     * 用户ID前缀列表
     */
    private List<String> uidPrefixList;

    public RepayGrayConfig() {
    }
}
