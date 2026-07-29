package cn.sunline.cls.base.facility.message.consumer.bo;

/**
 * desc:归档捞回消息体
 *
 * @author 1+7
 * @date 2025/9/11 6:14 PM
 */
public class LoanArchRollbackMsg {

    private String uid;

    private String orderNo;


    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
}
