package cn.caijiajia.hbloandeal.bo.preloan.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预借款第一步请求
 *
 * @author gyk
 * @date 2022/8/25 2:31 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreTryLendReq {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    @ApiModelProperty("用户编码")
    private String uid;

    @ApiModelProperty("账户类型")
    private String accountType;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("产品编码")
    private String productCd;

    @ApiModelProperty("设备信息")
    private JSONObject deviceInfo;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    @ApiModelProperty("前端不需要传，后端生成")
    private String loanLifeToken;

    @ApiModelProperty("借款5.0标识")
    private Boolean lendV5Flag;

    @ApiModelProperty("补件流水号,用于额度重审后预借款")
    private String limitReview;
}
