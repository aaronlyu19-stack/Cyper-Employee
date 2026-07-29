package cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * @description: 交互信息
 * @author: xiajiyun
 * @createDate: 2022-11-30 2:06 下午
 */

@Setter
@Getter
public class ExtendMutualInfoReq extends RestFulRequestBody {

    private static final long serialVersionUID = 8022566026855355299L;
    /**
     * 申请授信时间
     */
    @JSONField(name = "mutual_apply_credit_time")
    @ApiModelProperty("申请授信时间")
    private Long applyCreditTime;

    /**
     * 各环节资料填写时长
     */
    @JSONField(name = "mutual_information_duration")
    @ApiModelProperty("各环节资料填写时长")
    private Integer informationDuration;

    /**
     * 申请交易时间
     */
    @JSONField(name = "mutual_apply_trade_time")
    @ApiModelProperty("申请交易时间")
    private Long applyTradeTime;
}
