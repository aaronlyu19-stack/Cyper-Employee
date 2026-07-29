package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * 还款提交还款引擎响应
 *
 * @author wuqingwu
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayApplyResultBO {

    @ApiModelProperty("流水号「原始请求」")
    private String bizSeries;

    @ApiModelProperty("流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("还款提交状态")
    private RepayStatusEnum repayStatus;

    @ApiModelProperty("描述信息")
    private String desc;

    /**
     * 还款提交总金额，单位为分。
     */
    private Integer repayAmount;
    /**
     * 还款成功金额，单位为分。记录该笔还款中成功还款的具体金额。
     */
    private Integer repaySuccessAmount;
    /**
     * 还款失败金额，单位为分。记录该笔还款中失败还款的具体金额。
     */
    private Integer repayFailedAmount;
    /**
     * 返现金额，单位为分。在还款过程中获得的返现金额。
     */
    private Integer rebackAmount;
    /**
     * 减免金额，单位为分。在还款过程中获得的减免金额。
     */
    private Integer reduceAmount;
    /**
     * 场景码
     */
    private String sceneCode;

    /**
     * 是否部分扣款
     * <ul>
     *     <li>Y：是</li>
     *     <li>N：否</li>
     * </ul>
     */
    private String partDeduct;
    /**
     * 还款成功明细列表，包含了每一笔还款成功的详细信息。
     */
    private List<RepayIncomeDetailBO> repayDetailList;

    /**
     * repayengine 还款申请更新时间
     */
    private Date updateAt;

}
