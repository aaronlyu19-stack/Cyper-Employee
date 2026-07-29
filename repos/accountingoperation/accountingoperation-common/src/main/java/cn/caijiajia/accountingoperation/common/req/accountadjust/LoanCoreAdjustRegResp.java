package cn.caijiajia.accountingoperation.common.req.accountadjust;

import cn.caijiajia.accountingoperation.common.resp.loancore.BaseLoanCoreResp;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/1/18 16:21
 */
public class LoanCoreAdjustRegResp extends BaseLoanCoreResp implements Serializable {
    private static final long serialVersionUID = -3169111827621444769L;

    @JsonProperty
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
