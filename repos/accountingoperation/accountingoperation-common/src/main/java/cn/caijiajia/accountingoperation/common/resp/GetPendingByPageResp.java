package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Date:2018/11/20
 * Time:下午1:53
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class GetPendingByPageResp {
    /*
     * 临时挂账表
     * */
    private List<ChargeUpPendingLogResp> chargeUpPendingLogResps;
    /*
     * 总共条数
     * */
    @ApiModelProperty("总条数")
    private Integer totalSize;
    /*
     * 异常条数
     * */
    @ApiModelProperty("错误条数")
    private Integer totalErrorSize;

    @ApiModelProperty("总金额")
    private Integer totalAmount;
}
