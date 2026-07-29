package cn.caijiajia.repayfront.common.resp.repaytool;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款工具检查响应")
public class RepayToolCheckResp {

    /**
     * 支付工具检查结果列表
     */
    @ApiModelProperty("支付工具检查结果列表")
    List<RepayToolCheckWrapper> repayToolCheckWrapperList;

}
