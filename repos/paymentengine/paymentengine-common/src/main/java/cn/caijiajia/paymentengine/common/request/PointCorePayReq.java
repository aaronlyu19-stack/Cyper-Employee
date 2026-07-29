package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.pointcore.constans.BusinessType;
import cn.caijiajia.pointcore.constans.TcCodeEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/12/16
 * Time:下午6:52
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class PointCorePayReq {
    /*
     * tcCode
     * */
    @ApiModelProperty(value = "tcCode/不能为空")
    private TcCodeEnum tcCode;
    /*
     * 业务类型
     * */
    @ApiModelProperty(value = "业务类型")
    private BusinessType businessType;
    /*
     * 子交易类型
     * */
    @ApiModelProperty(value = "子交易类型")
    private String subTradeType;
    /*
     * 子交易类型流水号
     * */
    @ApiModelProperty(value = "子交易类型流水号")
    private String subTradeTypeSerial;
    /*
     * 渠道
     * */
    @ApiModelProperty(value = "渠道")
    private String channel;
    /*
     * 活动名称
     * */
    @ApiModelProperty(value = "活动名称")
    private String campaignName;
    /*
     * 预留字段
     * */
    @ApiModelProperty(value = "预留字段")
    private JSONObject rsv;
    /*
     * 备注
     * */
    @ApiModelProperty(value = "备注")
    private String memo;
}
