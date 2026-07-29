package cn.caijiajia.accountingoperation.common.resp.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:41
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveRepayPageQueryResp implements Serializable {
    private static final long serialVersionUID = 4258607975395935229L;

    @ApiModelProperty("页码")
    protected Integer pageNo;
    @ApiModelProperty("总分页数")
    protected Integer totalPageNum;
    @ApiModelProperty("总预约条数")
    protected Integer totalRecord;

    @ApiModelProperty("总预约条数")
    private List<OfflineReserveRepayQueryResp.ReserveRepayDetail> details;

    private String respCode;
    private String respDesc;

}
