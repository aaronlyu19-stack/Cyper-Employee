package cn.caijiajia.accountingoperation.bo.tag;

import cn.caijiajia.accountingoperation.domain.TagDataRecord;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;

import java.util.List;

public class TagDataRecordBo extends TagDataRecord {

    /**
     * 诉讼机构
     */
    private String litigationCompany;

    //回购/受让金额
    private String transAmountObj;

    //对价比例
    private String considerationRate;

    private List<LoanTermNewItemFeignV2> stagePlanList;

    public String getLitigationCompany() {
        return litigationCompany;
    }

    public void setLitigationCompany(String litigationCompany) {
        this.litigationCompany = litigationCompany;
    }

    public String getTransAmountObj() {
        return transAmountObj;
    }

    public void setTransAmountObj(String transAmountObj) {
        this.transAmountObj = transAmountObj;
    }

    public String getConsiderationRate() {
        return considerationRate;
    }

    public void setConsiderationRate(String considerationRate) {
        this.considerationRate = considerationRate;
    }

    public List<LoanTermNewItemFeignV2> getStagePlanList() {
        return stagePlanList;
    }

    public void setStagePlanList(List<LoanTermNewItemFeignV2> stagePlanList) {
        this.stagePlanList = stagePlanList;
    }
}