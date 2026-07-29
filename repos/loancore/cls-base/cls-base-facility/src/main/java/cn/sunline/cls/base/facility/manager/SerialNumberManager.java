package cn.sunline.cls.base.facility.manager;

import org.springframework.stereotype.Component;

@Component
public class SerialNumberManager {

    /**
     * 生成子单编号
     *
     * @param mainBillNo 主单编号
     * @param number     序列号
     * @return 子单编号
     */
    public String generateSubBillNo(String mainBillNo, int number) {
        return mainBillNo + (String.valueOf(number).length() == 1 ? "0" + number : number);
    }

    /**
     * 获取子期ID
     *
     * @param subBillNo 子借据编号
     * @param loanTerm  贷款期数
     * @param termNo    子期编号
     * @return 子期ID
     */
    public String getTermId(String subBillNo, Integer loanTerm, Integer termNo) {
        return subBillNo
                + (String.valueOf(loanTerm).length() == 1 ? "0" + loanTerm : loanTerm)
                + (String.valueOf(termNo).length() == 1 ? "0" + termNo : termNo);
    }
}
