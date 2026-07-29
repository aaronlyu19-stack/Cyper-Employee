package cn.caijiajia.repayengine.common.req;

import cn.caijiajia.repayengine.common.vo.PlanVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("preRepay请求对象")
public class PreRepayReq {

    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;


    @ApiModelProperty(value = "还款金额")
    private Integer repayAmount;

    @ApiModelProperty(value = "UID")
    private String uid;

    @ApiModelProperty(value = "分期信息")
    private List<PlanVo> stagePlans;

}
