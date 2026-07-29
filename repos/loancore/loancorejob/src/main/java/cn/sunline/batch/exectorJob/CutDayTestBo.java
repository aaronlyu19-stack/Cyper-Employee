package cn.sunline.batch.exectorJob;

import java.util.Date;
import java.util.List;

public class CutDayTestBo {
  private List<Long> loanIds;
  private Date day;
  private List<Long> stmtIds;

  private List<String> uids;

  private String ddbxBillNo;

  public List<Long> getLoanIds() {
    return loanIds;
  }

  public void setLoanIds(List<Long> loanIds) {
    this.loanIds = loanIds;
  }

  public List<Long> getStmtIds() {
    return stmtIds;
  }

  public void setStmtIds(List<Long> stmtIds) {
    this.stmtIds = stmtIds;
  }

  public Date getDay() {
    return day;
  }

  public void setDay(Date day) {
    this.day = day;
  }

  public List<String> getUids() {
    return uids;
  }

  public void setUids(List<String> uids) {
    this.uids = uids;
  }

  public String getDdbxBillNo() {
    return ddbxBillNo;
  }

  public void setDdbxBillNo(String ddbxBillNo) {
    this.ddbxBillNo = ddbxBillNo;
  }
}
