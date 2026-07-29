package cn.sunline.cls.base.service.api.tfd.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * @author zfl
 * @date 2023/5/29 16:54
 */
@ApiModel("开户请求对象")
public class CreateAccountReq  extends ReqInfo {

    private static final long serialVersionUID = 1L;

    /**
     * 申请单编号
     */
    @ApiModelProperty("用户uid")
    @NotBlank(message="用户uid[uid]不能为空")
    @JsonProperty
    private String uid;

    /**
     * 业务类型
     */
    @ApiModelProperty(value="业务类型")
    @NotBlank(message="业务类型[businessType]不能为空")
    @JsonProperty
    private String businessType;

    @ApiModelProperty("产品组代码")
    @NotBlank(message="产品组代码[productGroupCd]不能为空")
    @JsonProperty
    private String productGroupCd;

    /**
     * 默认分期期数
     */
    @ApiModelProperty("默认分期期数")
    @JsonProperty
    private Integer defaultTerm;


    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    @JsonProperty
    private String channel;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public Integer getDefaultTerm() {
        return defaultTerm;
    }

    public void setDefaultTerm(Integer defaultTerm) {
        this.defaultTerm = defaultTerm;
    }

    public String getProductGroupCd() {
        return productGroupCd;
    }

    public void setProductGroupCd(String productGroupCd) {
        this.productGroupCd = productGroupCd;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }
}
