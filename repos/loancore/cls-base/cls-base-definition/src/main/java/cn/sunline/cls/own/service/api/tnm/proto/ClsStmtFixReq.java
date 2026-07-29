package cn.sunline.cls.own.service.api.tnm.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 账期状态修复
 * </pre>
 *
 * @author zhangfulong
 * @date 2022/12/26
 */
@ApiModel("账期状态修数请求")
public class ClsStmtFixReq extends ReqInfo{

    private static final long serialVersionUID = 1565403860944019405L;

    /**
     * 订单号
     */
    @ApiModelProperty("借款账户编号")
    @NotBlank(message = "借款账户编号不能为空")
    @JsonProperty
    private String loanAcctNo;
    /**
     * 分期号
     */
    @ApiModelProperty(" 账期")
    @JsonProperty
    private String stmtNo;

    public String getLoanAcctNo() {
        return loanAcctNo;
    }

    public void setLoanAcctNo(String loanAcctNo) {
        this.loanAcctNo = loanAcctNo;
    }

    public String getStmtNo() {
        return stmtNo;
    }

    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }
}
