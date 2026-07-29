package cn.caijiajia.accountingoperation.common.req.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagSourceEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.InterfaceTypeEnum;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 资产打标提交请求体
 * @Date:Create: in 2023/12/28 18:31
 */
@ApiModel("资产打标提交请求体")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TagOrderReq {

    /**
     * @deprecated 单订单放到orderNos中
     */
    @ApiModelProperty("订单号")
    @Deprecated
    private String orderNo;

    @ApiModelProperty("订单号列表")
    private List<String> orderNos;

    @ApiModelProperty("标签类型")
    @NotNull
    private TagTypeEnum tagType;

    @ApiModelProperty("打标时间")
    private Date tagDate;

    @ApiModelProperty("业务流水号")
    @NotNull
    private String bizSerial;

    @ApiModelProperty("打标批次号")
    private String requestSerial;

    @ApiModelProperty("打标渠道")
    private TagSourceEnum tagSourceEnum;

    /**
     * litigationCompany: 诉讼机构
     */
    @ApiModelProperty("扩展字段")
    private JSONObject extend;

    /**
     * 默认同步接口：SYNC
     * 异步接口：ASYNC（保存请求便返回）
     */
    @ApiModelProperty("接口类型")
    private InterfaceTypeEnum interfaceTypeEnum;


}



