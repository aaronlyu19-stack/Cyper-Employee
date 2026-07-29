package cn.caijiajia.hbloandeal.bo.agreement;

import cn.caijiajia.contract.common.resp.show.ShowStaticContractsResp;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 组装借款协议链接相关的上下文参数信息（会放到缓存）
 *
 * @author: 黄昊
 * @date: 2025/4/15 3:35 PM
 */
@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class AgreementContextParamsBo {

    /**
     * 借款类型
     */
    private String lendType;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 借款流水号
     */
    private String loanLifeToken;

    /**
     * 借款资方信息
     */
    private String assetBank;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 期数
     */
    private Integer stage;

    /**
     * 借款卡号
     */
    private String lendCardNo;

    /**
     * 还款卡号
     */
    private String repayCardNo;

    /**
     * 用户还款卡id
     */
    private String repayCardId;

    /**
     * 用户借款卡id
     */
    private String lendCardId;

    /**
     * 资金包
     */
    private String assetId;


    /**
     * 是否勾选权益
     */
    private Boolean hasSelectedEquity;


    /**
     * 缓存的静态协议信息
     */
    private ShowStaticContractsResp showStaticContractsResp;

    /**
     * 是否弹出协议
     */
    private Boolean agreementPopup;

    /**
     * 是否为息费明细弹窗场景（REQ-34839）。
     * 仅该场景在协议链接上额外拼接 assetBank、assetId，避免影响其它共用 handleAgreementUrlParams 的流程。
     */
    private Boolean appendAssetParam;

    /**
     * 是否按资方从路由缓存取担保模式/费率（REQ-34839 息费明细点击查看协议场景）。
     * 仅该场景 buildStaticContractReq 的 guaranteeModel、feeRate 从 cacheCostDetailRouteAssetList 缓存的资方列表中
     * 按 assetBank + assetId 匹配取值，避免影响批量及 V1 共用流程。
     */
    private Boolean useRouteAssetCostInfo;

    /**
     * 是否来自试算主链路（试算同步链路触发的协议预缓存，REQ-35008）。
     * 试算主链路下借款级缓存试算结果即本次最新口径，协议参数构建时无需再次同步试算获取费率，
     * 故该场景 isCostDetailEquityScene 直接返回 false 走借款级缓存，避免试算中再次触发试算。
     * 仅作内存态透传，不写入协议参数缓存（{@link JSONField} 不序列化），以免影响后续点击查看/强弹协议场景。
     */
    @JSONField(serialize = false, deserialize = false)
    private Boolean fromTrialScheme;

}
