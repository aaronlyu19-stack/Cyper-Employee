package cn.caijiajia.accountingoperation.bo.point;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-10 11:06 上午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TradeQueryBo {

    @ApiModelProperty("交易开始日期")
    private Date tradeDateStart;

    @ApiModelProperty("交易结束日期")
    private Date tradeDateEnd;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("当前页面")
    private Integer pageNum = 1;

    @ApiModelProperty("当前页显示的条数")
    private Integer pageSize = 10;

}
