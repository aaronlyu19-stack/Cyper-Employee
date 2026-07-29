package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/14 10:31
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel("授信结果同步响应对象")
public class ApplyAuditResponse extends BaseResp implements Serializable {

    private static final long serialVersionUID = -6888444133367328374L;

    @ApiModelProperty("授信申请号")
    private String applyNo;

    @ApiModelProperty("授信状态")
    private String creditStatus;

    @ApiModelProperty("小贷uid")
    private String uid;

    /**
     * 授信额度
     */
    private List<CreditLimit> creditLimitList;

    @NoArgsConstructor
    @Data
    @ApiModel("授信额度对象")
    public static class CreditLimit implements Serializable {

        @ApiModelProperty("产品")
        private String product;
        /**
         * 授信额度
         */
        @ApiModelProperty("授信额度")
        private Integer limit;
        /**
         * 额度生效日期
         */
        @ApiModelProperty("额度生效日期")
        private String effectiveDate;
        /**
         * 额度失效日期
         */
        @ApiModelProperty("额度失效日期")
        private String expireDate;
    }
}
