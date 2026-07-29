package cn.sunline.feignclient.model.tnq.bill;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;


/**
 * 合同详情查询返回体
 *
 * @author wangtaotao
 * 2021年8月17日
 */
@ApiModel("新合同详情查询响应对象")
public class TnqBillRespFeignV2 extends RespInfo {
    private static final long serialVersionUID = 1L;

    /**
     * 借据数量
     */
    @ApiModelProperty(value = "借据数量")
    @JsonProperty
    private Long loanCount;

    /**
     * 借据信息
     */
    @ApiModelProperty(value = "借据信息")
    @JsonProperty
    private List<LoanInfoNewItemFeignV2> loanList;

    public Long getLoanCount() {
        return loanCount;
    }

    public void setLoanCount(Long loanCount) {
        this.loanCount = loanCount;
    }

    public List<LoanInfoNewItemFeignV2> getLoanList() {
        return loanList;
    }

    public void setLoanList(List<LoanInfoNewItemFeignV2> loanList) {
        this.loanList = loanList;
    }
}
