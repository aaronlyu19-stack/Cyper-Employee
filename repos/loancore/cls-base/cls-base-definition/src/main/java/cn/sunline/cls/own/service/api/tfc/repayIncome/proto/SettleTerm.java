package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 结清期供集合实体
 * @Date:Create：in 2020/5/6 10:49
 */
@ApiModel("结清期供集合")
public class SettleTerm {
    /**
     * 期供
     */
	@ApiModelProperty("期供")
    private Integer termNo;
    /**
     * 期供流水号
     */
	@ApiModelProperty("期供流水号")
    private String termId;

    public Integer getTermNo() {
        return termNo;
    }

    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
    }

    public String getTermId() {
        return termId;
    }

    public void setTermId(String termId) {
        this.termId = termId;
    }
}
