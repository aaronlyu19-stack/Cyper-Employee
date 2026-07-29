package cn.caijiajia.accountingoperation.common.resp.tag;

import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagSourceEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 查询打标结果
 * @Date:Create: in 2024/5/16 15:07
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "查询打标结果")
public  class TagQueryResultResponse {


    @ApiModelProperty("打标明细")
    private List<TagDetail> tagDetails;



    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "打标明细结果")
    public static class TagDetail {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("打标状态")
        private TagBatchDetailStatusEnum statusEnum;

        @ApiModelProperty("状态")
        private String statusDesc;
    }
}
