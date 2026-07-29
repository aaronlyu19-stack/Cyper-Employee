package cn.sunline.cls.own.batch.datafix.bo;

/**
 * 调账修复
 * @author zfl
 * @date 2025/5/17 07:10
 */
public class TxnAdjustFixData {
    private String uid;

    private String billNo;

    private Integer termNo;

    private String termId;

    public Integer getTermNo() {
        return termNo;
    }

    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getTermId() {
        return termId;
    }

    public void setTermId(String termId) {
        this.termId = termId;
    }

    public int getPreSchdTotalPen() {
        return preSchdTotalPen;
    }

    public void setPreSchdTotalPen(int preSchdTotalPen) {
        this.preSchdTotalPen = preSchdTotalPen;
    }

    public int getPostSchdTotalPen() {
        return postSchdTotalPen;
    }

    public void setPostSchdTotalPen(int postSchdTotalPen) {
        this.postSchdTotalPen = postSchdTotalPen;
    }

    private int preSchdTotalPen;

    private int postSchdTotalPen;
}
