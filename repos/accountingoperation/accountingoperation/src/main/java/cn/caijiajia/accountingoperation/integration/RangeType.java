package cn.caijiajia.accountingoperation.integration;

public enum RangeType {
  C("合同明细"), L("借据明细"), T("期供明细"), B("余额成分明细");
  private String message;

  RangeType(String message) {
    this.message = message;
  }

}
