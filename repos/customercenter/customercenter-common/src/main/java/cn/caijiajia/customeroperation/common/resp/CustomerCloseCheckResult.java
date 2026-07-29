package cn.caijiajia.customeroperation.common.resp;

import cn.caijiajia.customeroperation.common.enums.CheckTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("客户注销校验报告")
public class CustomerCloseCheckResult {

    @ApiModelProperty("注销校验是否通过")
    private Boolean closeCheckPassed;

    @ApiModelProperty("注销校验项列表")
    private List<CloseCheckItem> closeCheckItems;

    @ApiModelProperty("校验详情")
    private CloseCheckDetail closeCheckDetail;

    @Data
    @ApiModel("注销校验项")
    public static class CloseCheckItem {
        @ApiModelProperty("校验类型")
        private CheckTypeEnum closeCheckType;

        @ApiModelProperty("校验是否通过")
        private Boolean passed = false;

        @ApiModelProperty("是否强校验")
        private Boolean forceCheck = true;
    }
}