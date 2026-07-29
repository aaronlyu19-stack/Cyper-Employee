package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionQueryBo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(description = Constants.Service.DEDUCTION_QUERY_RESPONSE)
public class ManualDeductionQueryResp {

    /*
     * API document message
     */
    private static final String API_MSG_PAGE_NO = "当前页";
    private static final String API_MSG_PAGE_SIZE = "每页记录数";
    private static final String API_MSG_RECORDS = "扣款记录列表";
    private static final String API_MSG_TOTAL = "总记录数";

    @ApiModelProperty(API_MSG_PAGE_NO)
    private Integer currentPage;

    @ApiModelProperty(API_MSG_PAGE_SIZE)
    private Integer pageSize;

    @ApiModelProperty(API_MSG_TOTAL)
    private Long total;

    @ApiModelProperty(API_MSG_RECORDS)
    private List<ManualDeductionQueryBo> manualDeductionQueryBoList;

}