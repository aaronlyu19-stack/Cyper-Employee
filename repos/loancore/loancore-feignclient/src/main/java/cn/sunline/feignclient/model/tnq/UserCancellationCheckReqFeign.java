package cn.sunline.feignclient.model.tnq;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户注销校验响应对象
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class UserCancellationCheckReqFeign extends RespInfo {

    private static final long serialVersionUID = 1L;

    /**
     * 客户编号
     */
    @ApiModelProperty("客户id")
    @JsonProperty
    private String uid;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }
}
