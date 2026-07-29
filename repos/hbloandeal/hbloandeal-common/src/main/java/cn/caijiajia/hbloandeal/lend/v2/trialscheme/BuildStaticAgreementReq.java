package cn.caijiajia.hbloandeal.lend.v2.trialscheme;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 构建静态协议req
 *
 * @author chenyeting
 * @date 2023/6/08 2:58 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BuildStaticAgreementReq {

    @NotBlank(message = "借款生命周期不能为空")
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("用户id（客户端不用传）")
    private String uid;

    @ApiModelProperty("用户还款卡id")
    private String repayCardId;

    @ApiModelProperty("用户借款卡id")
    private String lendCardId;

    @ApiModelProperty("期数")
    private Integer stage;

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("用户是否勾选权益")
    private Boolean hasSelectedEquity = false;

    @ApiModelProperty("异步协议缓存keys")
    private List<String> asyncAgreementListKey;

    @ApiModelProperty("资方编码（REQ-34839 息费明细弹窗场景由协议链接回传，用于按资方实时查询协议）")
    private String assetBank;

    @ApiModelProperty("资金包编码（REQ-34839 息费明细弹窗场景由协议链接回传，用于按资方实时查询协议）")
    private String assetId;
}
