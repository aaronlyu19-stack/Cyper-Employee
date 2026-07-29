package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.bo.SignLogBo;
import cn.caijiajia.payment.common.resp.paging.BasePagingResultResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author wuxiaoxing
 * @create 2019-05-08 10:07
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "签约记录响应")
public class SignLogResp extends BasePagingResultResp {
    @ApiModelProperty(value = "签约记录列表")
    private List<SignLogBo> records;
}
