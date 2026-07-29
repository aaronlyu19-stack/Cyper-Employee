package cn.caijiajia.hbloandeal.repay.req;

import cn.caijiajia.hbloandeal.common.bo.repay.RepayInfoBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5还款提交req
 *
 * @author hh～～
 * @date 2022/3/8 下午2:28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5RepaySubmitResultReq {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("还款token，服务端生成，在校验接口返回")
    private String repayToken;

    @ApiModelProperty("储蓄卡还款cardId")
    private String debitCardId;

    @ApiModelProperty("动码场景")
    private String scene;

    @ApiModelProperty("动码流水号")
    private String seqNo;

    @ApiModelProperty("动码")
    private String vCode;

    @ApiModelProperty("选择的还款信息")
    private List<RepayInfoBo> repayInfoBoList;

}
