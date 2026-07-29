package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 支持路由的资金列表元素（即「大列表」元素，REQ-34839 息费明细改造）。
 *
 * <p>支持路由的资金列表 = (可排序资金列表 ∪ 暂无头寸资金列表) − {ZYB}，按 assetId 去重、当前路出资金包置首。
 * 前端按 {@link #inSortableFundList} 标记优先取可排序资金列表，不足时从暂无头寸资金列表补足，并按资方维度去重聚合。
 *
 * @author 付晓飞
 * @date 2026-06-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("支持路由的资金列表元素")
public class RoutableFundBo {

    /**
     * 资金包ID（去重主键）
     */
    @ApiModelProperty(value = "资金包ID")
    private String assetId;

    /**
     * 资方编码
     */
    @ApiModelProperty(value = "资方编码")
    private String bankCode;

    /**
     * 是否在可排序资金列表（列表1，排序命中、可放款）中；前端优先取 true
     */
    @ApiModelProperty(value = "是否在可排序资金列表中")
    private Boolean inSortableFundList;

    /**
     * 优先级序号（从 0 开始，当前路出资金包为 0/首位）
     */
    @ApiModelProperty(value = "优先级序号(当前路出资金包为0)")
    private Integer priority;

    /**
     * 资方担保模式（语义同 {@link cn.caijiajia.lendengine.common.resp.LendRouteV3Resp#getFundGuaranteeMode()}，
     * 取值见 {@link cn.caijiajia.lendengine.common.constant.FundGuaranteeModel}）。
     *
     * <p>按资金包维度推出（口径对齐借款路由 AssemblyV3Service#buildFundGuaranteeMode）：
     * 资方放款模式为断直连联保（CUT_LINE_MODE_UNION）→ UNION（联合担保）；
     * 否则由该包资方担保开关推出：guarantee=true → INDEPENDENT（独立担保），否则 UNSECURED（无担保）；
     * 配置缺失/取数失败时为 null。
     */
    @ApiModelProperty(value = "资方担保模式(INDEPENDENT/UNSECURED/UNION)")
    private String fundGuaranteeMode;

    /**
     * 资方放款模式（取值见 {@link cn.caijiajia.lendengine.common.constant.FundLendModeEnum}）。
     *
     * <p>按资金包维度取资金配置中心默认断直连放款模式
     * （{@code FundConfigService#buildDefaultFundLendMode(bank, assetId)}，内部走 BasicConfig 本地缓存并自带异常兜底）；
     * bankCode/assetId 缺失时为 null。
     */
    @ApiModelProperty(value = "资方放款模式")
    private String fundLendMode;

    /**
     * 资方利率：取资金配置中心放款配置的 rate（资方利率）字段，配置缺失/取数失败时为 null。
     */
    @ApiModelProperty(value = "资方利率")
    private BigDecimal feeRate;
}
