package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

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
@ApiModel("大额贷案件注记")
public class MarkReq {

    @ApiModelProperty("案件标注类型")
    private String lawTaggedType;

    @ApiModelProperty("推广地点")
    private String promoLocation;

    @ApiModelProperty("推广方式")
    private String promoMethod;

    @ApiModelProperty("核实信息")
    private List<String> verifyInfo;

    @ApiModelProperty("调查方式")
    private List<String> investigateMethod;

    @ApiModelProperty("推广注记")
    private String promoMemo;

    @ApiModelProperty("客户经理")
    private String dsEmployeeNo;

    @ApiModelProperty("推广主任")
    private String mgrEmployeeNo;
}
