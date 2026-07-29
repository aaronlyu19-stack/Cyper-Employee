package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetWorkOrderRepayReverseReq {

    /**
     * 还款冲销工单号
     */
    @NotEmpty
    private String workOrderNo;

    @Min(value = 1, message = "page is not less than one!")
    private Integer pageNo = 1;

    @Min(value = 1, message = "size is not less than one!")
    private Integer pageSize = 10;

}
