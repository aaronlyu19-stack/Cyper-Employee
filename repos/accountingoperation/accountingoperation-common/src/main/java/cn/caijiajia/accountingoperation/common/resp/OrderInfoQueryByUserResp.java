package cn.caijiajia.accountingoperation.common.resp;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderInfoQueryByUserResp {

    @ApiModelProperty("手机号")
    private String phoneNum;
    @ApiModelProperty("客户号")
    private String customerNo;
    @ApiModelProperty("用户名")
    private String userName;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("订单列表")
    private List<OrderSimpleInfo> orderSimpleInfos;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderSimpleInfo {

        @ApiModelProperty("订单号")
        private String orderNo;
        @ApiModelProperty("状态")
        private String status;
        @ApiModelProperty("资方")
        private String bank;
        @ApiModelProperty("资金包")
        private String assetId;
        @ApiModelProperty("逾期状态(M0-M7)")
        private String exceedStatus;
        @ApiModelProperty("剩余应还金额")
        private Integer leftAmount;
        @ApiModelProperty("是否置灰")
        private boolean setGray;
    }



}
