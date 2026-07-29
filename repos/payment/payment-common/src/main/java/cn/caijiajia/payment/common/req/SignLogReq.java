package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.req.paging.BasePagingWithTimeReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @create 2019-05-08 10:06
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "签约查询请求")
public class SignLogReq extends BasePagingWithTimeReq {

    /**
     * uid
     */
    @NotNull
    @ApiModelProperty(value = "用户uid")
    private String uid;

    @ApiModelProperty(value = "业务流水号")
    private String bizSerial;

    /**
     * 协议验卡类型
     */
    @NotNull
    @ApiModelProperty(value = "协议验卡类型",example = "AGREEMENT")
    private SignCardTypeEnum type;

    /**
     * 排序字段
     */
    @ApiModelProperty(value = "排序字段",example = "id")
    private String orderColumn;

    /**
     * 排序顺序
     */
    @ApiModelProperty(value = "排序顺序",example = "desc")
    private String sort;
}
