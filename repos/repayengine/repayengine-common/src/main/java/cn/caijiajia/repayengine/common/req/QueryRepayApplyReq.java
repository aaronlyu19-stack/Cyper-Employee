package cn.caijiajia.repayengine.common.req;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.base.BaseArchiveQueryReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 还款申请记录查询请求，承载订单、还款类型、还款状态、还款方式、请求来源和分页归档查询条件。
 *
 * @author liMingLiang
 * @date 2019-04-10
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ApiModel(description = "还款申请记录查询请求定义")
public class QueryRepayApplyReq extends BaseArchiveQueryReq {

    @ApiModelProperty("还款类型")
    @Deprecated
    private RepayType repayType;

    @ApiModelProperty("还款类型,如果传此参数，则repayType入参不在使用。无此参数repayType有效")
    private List<RepayCategory> repayCategoryList;

    @ApiModelProperty("还款状态，目前取值：FAILURE，SUCCESS，PROCESSING或不传")
    private RepayStatus repayStatus;

    @ApiModelProperty("订单号")
    private String stageOrderNo;

    @ApiModelProperty("订单号列表,多订单查询时使用,当stageOrderNo参数不为空时该参数无效")
    private List<String> stageOrderNoList;

    /**
     * 还款方式list，还款全链路新增
     */
    @ApiModelProperty("还款方式")
    private List<RepayWay> repayWayList;

    /**
     * 还款状态list，还款全链路新增
     */
    @ApiModelProperty("还款状态list，repayStatus为空时此参数有效")
    private List<RepayStatus> repayStatusList;

    @ApiModelProperty("id,仅查询小于此id是数据")
    private Long lastId;

    @ApiModelProperty("排除请求来源list")
    private List<String> unRequestSourceList;

    @ApiModelProperty("请求来源list")
    private List<String> requestSourceList;

}
