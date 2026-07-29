package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 展期信息查询返回
 *
 * @author 陈烨婷
 * @date 2023/11/28 3:27 下午
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReductionInfoQueryResp {

    @ApiModelProperty("跳转步骤")
    private String jumpStep;
    @ApiModelProperty("赋强公正确认页 & 申请步骤失败页")
    private ReductionPageBo reductionPageBo;
    @ApiModelProperty("订单列表")
    private List<OrderBo> orderBoList;
    @ApiModelProperty("协议code列表(每份订单都一样)")
    private List<String> contractCodeList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ReductionPageBo {
        @ApiModelProperty("图片url")
        private String imageUrl;

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("提示")
        private String promptContent;

    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderBo {
        @ApiModelProperty("文本描述")
        private String text;

        @ApiModelProperty("订单号")
        private String orderNo;
    }


}
