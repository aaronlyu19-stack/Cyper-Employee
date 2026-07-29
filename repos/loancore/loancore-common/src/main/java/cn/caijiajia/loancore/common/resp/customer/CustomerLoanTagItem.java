package cn.caijiajia.loancore.common.resp.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 出让记录对象
 *
 * @author: wuqingwu
 * @create: 2025/03/27 10:20
 */@Getter
@Setter
@ApiModel("出让记录")
@Accessors(chain = true)
public class CustomerLoanTagItem {

    @ApiModelProperty(value = "用户id")
    private String uid;
    @ApiModelProperty(value = "借据号")
    private String billNo;
    /**
     * @see cn.caijiajia.loancore.common.type.TagType
     */
    @ApiModelProperty(value = "过程标类型")
    private String processTagType;
    @ApiModelProperty(value = "过程标打标时间")
    private Date processTagTime;
    @ApiModelProperty(value = "过程表内容")
    private String processTagContent;
    @ApiModelProperty(value = "处理标类型")
    private String handleTagType;
    @ApiModelProperty(value = "处理标打标时间")
    private Date handleTagTime;
    @ApiModelProperty(value = "处理标内容")
    private String handleTagContent;

    @ApiModelProperty(value = "核销标类型")
    private String writeOffTagType;
    @ApiModelProperty(value = "核销标打标时间")
    private Date writeOffTagTime;
    @ApiModelProperty(value = "核销标内容")
    private String writeOffTagContent;
    @ApiModelProperty(value = "核销金额")
    private Integer writeOffTagAmt;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
    @ApiModelProperty(value = "更新时间")
    private Date updatedAt;
}
