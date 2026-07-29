package cn.caijiajia.repayfront.domain.dto;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayToolCheckInput {
    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty("借款订单信息列表")
    private List<RepayToolCheckStageOrderInfo> stageOrderInfoList;


    @ApiModelProperty("账期号列表，支持多账期还款，账期制必传")
    private List<String> billNoList;

    @ApiModelProperty(name = "还款类型")
    private RepayCategory repayCategory;

}
