package cn.caijiajia.repayengine.common.req;

import cn.caijiajia.repayengine.common.req.base.BaseArchiveQueryReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 扣款处理记录查询请求，承载还款申请编号和分页归档查询条件。
 *
 * @author liMingLiang
 * @date 2019-04-10
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ApiModel(description = "扣款处理记录查询请求定义")
@NoArgsConstructor
@AllArgsConstructor
public class QueryDeductBillReq extends BaseArchiveQueryReq {

    @ApiModelProperty("流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("流水号list，repayApplyNo参数为空时有效，有效时分页相关参数无效")
    private List<String> repayApplyNoList;

}
