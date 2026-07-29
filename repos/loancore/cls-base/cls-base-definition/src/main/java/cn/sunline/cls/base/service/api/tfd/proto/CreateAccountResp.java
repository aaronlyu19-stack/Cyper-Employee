package cn.sunline.cls.base.service.api.tfd.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author zfl
 * @date 2023/5/29 17:09
 */
@ApiModel("开户响应对象")
public class CreateAccountResp  extends RespInfo {

    private static final long serialVersionUID = 1L;
    /**
     * 客户唯一标识
     */
    @ApiModelProperty("客户唯一标识")
    @JsonProperty
    private String uid;

    @ApiModelProperty("业务类型")
    @JsonProperty
    private String businessType;

    @ApiModelProperty("渠道")
    @JsonProperty
    private String channel;

    /**
     * 合同编号
     */
    @ApiModelProperty("账户编号")
    @JsonProperty
    private String accountNo;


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

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }
}
