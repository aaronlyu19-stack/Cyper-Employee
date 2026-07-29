package cn.caijiajia.loancore.common.req.customer;

import cn.caijiajia.loancore.common.req.PaginationReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 出让记录查询请求
 *
 * @author: wuqingwu
 * @create: 2025/03/27 10:34
 */
@Getter
@Setter
@ApiModel("担保记录查询请求对象")
public class CustomerLoanTagQueryReq extends PaginationReq {

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @NotBlank(message = "用户uid不能为空")
    private String uid;

    /**
     * 借据号
     */
    @ApiModelProperty(value = "借据号")
    private String billNo;

    /**
     * 处置标
     */
    @ApiModelProperty(value = "处置标,转让记录时传SOLD")
    @Deprecated
    private String handleTagType = "SOLD";

    /**
     * 标识类型
     */
    @ApiModelProperty(value = "转让记录时传SOLD，核销记录请传OUT_TABLE")
    private String tagType = "SOLD";
    /**
     * 处置表类型 默认H 处置标
     * @see cn.caijiajia.loancore.common.type.TagKind
     */
    @ApiModelProperty(value = "处置标类型")
    private String tagKind = "H" ;

}
