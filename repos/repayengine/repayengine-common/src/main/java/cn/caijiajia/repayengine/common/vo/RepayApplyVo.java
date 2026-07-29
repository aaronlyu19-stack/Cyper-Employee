package cn.caijiajia.repayengine.common.vo;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-04-14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApplyVo {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("提交流⽔号「还款申请传入」")
    private String bizSerial;

    @ApiModelProperty("还款申请流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("应还金额")
    private Integer repayAmount;

    @ApiModelProperty("还款类型")
    @Deprecated
    private RepayType repayType;

    @ApiModelProperty("还款类型")
    private RepayCategory repayCategory;

    @ApiModelProperty("当前还款状态")
    private RepayStatus repayStatus;

    @ApiModelProperty("还款状态描述")
    private String statusDesc;

    @ApiModelProperty("请求来源")
    private String requestSource;

    @ApiModelProperty("还款途径")
    private RepayWay repayWay;

    @ApiModelProperty("还款成功金额")
    private Integer repaySuccessAmount;

    @ApiModelProperty("还款失败金额")
    private Integer repayFailureAmount;

    @ApiModelProperty("还款申请时间")
    private Date createAt;

    @ApiModelProperty("还款申请更新时间")
    private Date updateAt;

    @ApiModelProperty("扩展信息，该字段不可随意传值，必须和repayengine进行业务约定")
    private Map<String, String> extInfoMap;
}
