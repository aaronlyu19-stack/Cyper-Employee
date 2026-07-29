package cn.sunline.feignclient.model.tfc;

/**
 * @Author: Qin Ling
 * @Description: 结清期供集合实体
 * @Date:Create：in 2020/5/6 10:49
 */
public class SettleTermFeign {
    /**
     * 期供
     */
    private Integer termNo;
    /**
     * 期供流水号
     */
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
