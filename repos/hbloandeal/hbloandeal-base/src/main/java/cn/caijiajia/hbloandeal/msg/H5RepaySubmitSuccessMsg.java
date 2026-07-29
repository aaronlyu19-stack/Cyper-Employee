package cn.caijiajia.hbloandeal.msg;

import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * h5还款提交成功消息
 *
 * @author hh～～
 * @date 2022/3/8 下午5:56
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class H5RepaySubmitSuccessMsg {

    @ApiModelProperty("bizSerial")
    private String bizSerial;

    @ApiModelProperty("还款金额「单位分」")
    private Integer repayAmount;

    @ApiModelProperty("还款类型")
    private RepayType repayType;


    @ApiModelProperty("还款方式")
    private RepayWay repayWay;

    @ApiModelProperty("还款分期列表")
    private List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList;

    @NotNull(message = "uid 不能为空")
    private String uid;

}
