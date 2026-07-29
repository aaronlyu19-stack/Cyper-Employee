package cn.sunline.cls.own.batch.soldpayoff.bo;

import java.util.List;

/**
 * 出让后结清上报事件业务订单对象
 *
 * @author wangtaotao
 */
public class SoldPayoffLoanBO {

    /**
     * 用户Id
     */
    private String uid;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 银行
     */
    private String bank;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 订单状态：E（已出让）
     */
    private String loanStatus;
    /**
     * 分期列表,仅包含出让的分期
     */
    private List<SoldPayoffTermBO> termList;

    /**
     * 出让后结清上报事件业务分期对象
     *
     * @author wangtaotao
     */
    public static class SoldPayoffTermBO {
        /**
         * 期数
         */
        private Integer termNo;
        /**
         * 分期状态
         */
        private String termStatus;
        /**
         * 是的出让（Y：是，N：否）
         */
        private String sold;
        /**
         * 出让方
         */
        private String soldTo;
        /**
         * 出让时间-yyyy-MM-dd HH:mm:ss
         */
        private String soldTime;
        /**
         * 是否出让后结清（Y：是，N：否）
         */
        private String soldPayOff;
        /**
         * 出让后结清时间-yyyy-MM-dd HH:mm:ss
         */
        private String soldPayOffTime;

        public Integer getTermNo() {
            return termNo;
        }

        public void setTermNo(Integer termNo) {
            this.termNo = termNo;
        }

        public String getTermStatus() {
            return termStatus;
        }

        public void setTermStatus(String termStatus) {
            this.termStatus = termStatus;
        }

        public String getSold() {
            return sold;
        }

        public void setSold(String sold) {
            this.sold = sold;
        }

        public String getSoldTo() {
            return soldTo;
        }

        public void setSoldTo(String soldTo) {
            this.soldTo = soldTo;
        }

        public String getSoldTime() {
            return soldTime;
        }

        public void setSoldTime(String soldTime) {
            this.soldTime = soldTime;
        }

        public String getSoldPayOff() {
            return soldPayOff;
        }

        public void setSoldPayOff(String soldPayOff) {
            this.soldPayOff = soldPayOff;
        }

        public String getSoldPayOffTime() {
            return soldPayOffTime;
        }

        public void setSoldPayOffTime(String soldPayOffTime) {
            this.soldPayOffTime = soldPayOffTime;
        }

        @Override
        public String toString() {
            return "SoldPayoffTermBO{" +
                    "termNo=" + termNo +
                    ", termStatus='" + termStatus + '\'' +
                    ", sold='" + sold + '\'' +
                    ", soldTo='" + soldTo + '\'' +
                    ", soldTime='" + soldTime + '\'' +
                    ", soldPayOff='" + soldPayOff + '\'' +
                    ", soldPayOffTime='" + soldPayOffTime + '\'' +
                    '}';
        }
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

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public String getLoanStatus() {
        return loanStatus;
    }

    public void setLoanStatus(String loanStatus) {
        this.loanStatus = loanStatus;
    }

    public List<SoldPayoffTermBO> getTermList() {
        return termList;
    }

    public void setTermList(List<SoldPayoffTermBO> termList) {
        this.termList = termList;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    @Override
    public String toString() {
        return "SoldPayoffLoanBO{" +
                "uid='" + uid + '\'' +
                ", billNo='" + billNo + '\'' +
                ", channel='" + channel + '\'' +
                ", bank='" + bank + '\'' +
                ", assetId='" + assetId + '\'' +
                ", businessType='" + businessType + '\'' +
                ", loanStatus='" + loanStatus + '\'' +
                ", termList=" + termList.toString() +
                '}';
    }
}