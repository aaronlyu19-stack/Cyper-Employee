package cn.caijiajia.payment.common.req.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 账户交易查询请求
 *
 * @author: wuqingwu
 * @create: 2025/08/22 11:17
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户交易查询请求")
public class QueryAccountTransListReq{

    /**
     * 账户编号
     */
    @ApiModelProperty("账户编号")
    @NotBlank(message = "账户编号不能为空")
    private String accountId;

    /**
     * 交易开始日期
     */
    @ApiModelProperty(value = "交易开始日期")
    @NotNull(message = "交易开始日期")
    private Date startDate;

    /**
     * 交易结束日期
     */
    @ApiModelProperty(value = "交易结束日期")
    @NotNull(message = "交易结束日期")
    private Date endDate;

    /**
     * 账户交易类型
     */
    @ApiModelProperty("账户交易类型")
    private String transType;

}
