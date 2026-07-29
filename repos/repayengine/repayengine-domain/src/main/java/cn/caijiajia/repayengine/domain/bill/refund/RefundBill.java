package cn.caijiajia.repayengine.domain.bill.refund;

import cn.caijiajia.repayengine.common.enums.RefundStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;

import java.util.Date;
import java.util.Optional;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class RefundBill {
    /**
     * This field corresponds to the database column refund_bill.id
     *
     * @mbggenerated
     */
    private Long id;

    /**
     * This field corresponds to the database column refund_bill.repay_apply_no
     *
     * @mbggenerated
     */
    private String repayApplyNo;

    /**
     * This field corresponds to the database column refund_bill.repayent_bill_no
     *
     * @mbggenerated
     */
    private String repayentBillNo;

    /**
     * This field corresponds to the database column refund_bill.refund_bill_no
     *
     * @mbggenerated
     */
    private String refundBillNo;

    /**
     * This field corresponds to the database column refund_bill.uid
     *
     * @mbggenerated
     */
    private String uid;

    /**
     * This field corresponds to the database column refund_bill.stage_order_no
     *
     * @mbggenerated
     */
    private String stageOrderNo;

    /**
     * This field corresponds to the database column refund_bill.refund_type
     *
     * @mbggenerated
     */
    private String refundType;

    /**
     * This field corresponds to the database column refund_bill.refund_amount
     *
     * @mbggenerated
     */
    private Integer refundAmount;

    /**
     * This field corresponds to the database column refund_bill.refund_switch
     *
     * @mbggenerated
     */
    private String refundSwitch;

    /**
     * This field corresponds to the database column refund_bill.refund_status
     *
     * @mbggenerated
     */
    private RefundStatus refundStatus;

    /**
     * This field corresponds to the database column refund_bill.refund_desc
     *
     * @mbggenerated
     */
    private String refundDesc;

    /**
     * This field corresponds to the database column refund_bill.pay_off_datetime
     *
     * @mbggenerated
     */
    private Date payOffDatetime;

    /**
     * This field corresponds to the database column refund_bill.refund_submit_datetime
     *
     * @mbggenerated
     */
    private Date refundSubmitDatetime;

    /**
     * This field corresponds to the database column refund_bill.refund_result_datetime
     *
     * @mbggenerated
     */
    private Date refundResultDatetime;

    /**
     * This field corresponds to the database column refund_bill.asset_bank
     *
     * @mbggenerated
     */
    private String assetBank;

    /**
     * This field corresponds to the database column refund_bill.asset_id
     *
     * @mbggenerated
     */
    private String assetId;

    /**
     * This field corresponds to the database column refund_bill.pay_type
     *
     * @mbggenerated
     */
    private String payType;

    /**
     * This field corresponds to the database column refund_bill.card_no
     *
     * @mbggenerated
     */
    private String cardNo;

    /**
     * This field corresponds to the database column refund_bill.income_serial_no
     *
     * @mbggenerated
     */
    private String incomeSerialNo;

    /**
     * This field corresponds to the database column refund_bill.refund_xamount
     *
     * @mbggenerated
     */
    private Integer refundXamount;

    /**
     * This field corresponds to the database column refund_bill.refund_yamount
     *
     * @mbggenerated
     */
    private Integer refundYamount;

    /**
     * This field corresponds to the database column refund_bill.ext_info
     *
     * @mbggenerated
     */
    private String extInfo;

    /**
     * This field corresponds to the database column refund_bill.edtion
     *
     * @mbggenerated
     */
    private Integer edtion;

    /**
     * This field corresponds to the database column refund_bill.create_at
     *
     * @mbggenerated
     */
    private Date createAt;

    /**
     * This field corresponds to the database column refund_bill.create_by
     *
     * @mbggenerated
     */
    private String createBy;

    /**
     * This field corresponds to the database column refund_bill.update_at
     *
     * @mbggenerated
     */
    private Date updateAt;

    /**
     * This field corresponds to the database column refund_bill.update_by
     *
     * @mbggenerated
     */
    private String updateBy;

    public void extInfoPut(RefundExtInfoCode keyCode, Object value) {
        Assert.notNull(keyCode, "refund 的 key 不能为空");
        if (value == null) {
            return;
        }

        JSONObject extend;
        if (StringUtils.isBlank(extInfo)) {
            extend = new JSONObject();
        } else {
            extend = JSON.parseObject(extInfo);
        }
        if (extend == null) {
            extend = new JSONObject();
        }

        extend.put(keyCode.getKey(), value);
        extInfo = JSON.toJSONString(extend);
    }

    public Optional<String> extInfoGetString(RefundExtInfoCode keyCode) {
        return extInfoGet(keyCode).map(Object::toString);
    }

    private Optional<Object> extInfoGet(RefundExtInfoCode keyCode) {
        if (StringUtils.isBlank(extInfo)) {
            return Optional.empty();
        }
        JSONObject extend = JSON.parseObject(extInfo);
        return Optional.ofNullable(extend.get(keyCode.getKey()));
    }
}
