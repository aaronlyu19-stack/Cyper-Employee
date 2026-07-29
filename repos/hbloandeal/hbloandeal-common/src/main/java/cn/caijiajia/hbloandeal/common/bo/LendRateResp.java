package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;


/**
 * 借款利率新对客格式
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateResp {

    @ApiModelProperty("借款金额栏位-利率信息")
    private String amountRateTemplate;

    @ApiModelProperty("还款方式栏位-利率信息:仅灵活还款2期灵活还款方式下栏位展示")
    private String repayWayRateTemplate;

    @ApiModelProperty("借款利率栏位-利率信息")
    private String rateTemplate;

    @ApiModelProperty("借款利率映射信息")
    private LendRateMappingResp lendRateMappingInfo;

    @ApiModelProperty("介绍详情")
    private TryLendResp.ConfirmInfo dialog;

    @ApiModelProperty("对客利率信息，X+权益中给前端，传给权益系统获取权益方案")
    private BigDecimal customerIRRPreposition;

    @ApiModelProperty("借款利率栏位扩展信息-竞品计划需要改造点")
    private List<LendRateExtendInfo> rateExtendInfoList;

}
