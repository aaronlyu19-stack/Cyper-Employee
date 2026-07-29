package cn.sunline.cls.base.service.api.tnq.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/9/11 1:43 PM
 */
@ApiModel("用户注销校验接口入参")
public class UserCancellationCheckReq extends ReqInfo {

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
