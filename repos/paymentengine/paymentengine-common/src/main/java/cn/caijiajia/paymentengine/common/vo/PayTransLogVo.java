package cn.caijiajia.paymentengine.common.vo;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 卡交易记录对象
 * @author: wuqingwu
 * @create: 2024/06/14 17:01
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayTransLogVo {

    @ApiModelProperty("唯一流水号")
    private String bizSerial;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("交易类型")
    private String payType;

    @ApiModelProperty("支付参数,同提交时payInfo")
    private JSONObject payInfo;

    @ApiModelProperty("金额,单位分")
    private Integer amount;

    @ApiModelProperty("支付流水号")
    private String payId;

    @ApiModelProperty("状态:INIT 初始化 DONE 已完成 CANCEL 已取消")
    private String status;

    @ApiModelProperty("支付结果： INIT(受理成功),ABORT(提交失败),PROCESSING(处理中),SUCCESS(支付成功),FAILURE(支付失败)")
    private String result;

    @ApiModelProperty("结果描述")
    private String message;

    @ApiModelProperty("账户号")
    private String payAccount;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
