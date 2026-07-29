package cn.caijiajia.hbloandeal.common.req.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/3/2 上午10:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5SureLendReq extends H5BaseReq {

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("收款卡id")
    private String lendCardId;

    @ApiModelProperty("借款期数")
    private Integer stage;

    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("收款账户信息")
    private String collectionAccount;

    @ApiModelProperty("借款用途")
    private String lendPurpose;

    @ApiModelProperty("借款用途")
    private Map<String, String> lendPurposeMap;

    @ApiModelProperty("用户职业")
    private Map<String, String> userProfessionMap;
}
