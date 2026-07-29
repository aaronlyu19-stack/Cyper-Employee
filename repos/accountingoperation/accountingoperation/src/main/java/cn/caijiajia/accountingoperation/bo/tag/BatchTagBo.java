package cn.caijiajia.accountingoperation.bo.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.*;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 批量打标处理对象
 * @Date:Create: in 2024/5/20 13:49
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BatchTagBo {

    @ApiModelProperty("订单号列表")
    private List<String> orderNos;

    @ApiModelProperty("标签类型")
    @NotNull
    private TagTypeEnum tagType;

    @ApiModelProperty("打标时间")
    private Date tagDate;

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("打标批次号")
    private String batchNo;

    @ApiModelProperty("诉讼机构")
    private String litigationCompany;

    @ApiModelProperty("出让机构")
    private String soldTo;

    @ApiModelProperty("打标渠道")
    private TagSourceEnum tagSourceEnum;

    @ApiModelProperty("打标组")
    private TagGroupEnum tagGroupEnum;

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

    @ApiModelProperty("请求类型")
    private TagRequestTypeEnum tagRequestTypeEnum;
}
