package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaoFooMerchPaySubmitInnerReq {

    @JSONField(name = "trans_content")
    private TransContent transContent;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransContent {

        @JSONField(name = "trans_reqDatas")
        private List<TransReqDataList> transReqDataLists;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransReqDataList {

        @JSONField(name = "trans_reqData")
        private List<TransReqData> transReqDatas;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransReqData {

        /**
         * 商户订单号
         * <p>
         * 商户唯一流水号，格式只支持数字和英文，
         * 具体格式建议：商户编号+14位日期+3位随机数
         * 如：100000178201412011230405687
         */
        @JSONField(name = "trans_no")
        private String transNo;
        /**
         * 转账金额，单位：元
         */
        @JSONField(name = "trans_money")
        private String transMoney;

        /**
         * 收款人姓名
         */
        @JSONField(name = "to_acc_name")
        private String toAccName;

        /**
         * 收款人银行帐号，如：6222601234567890
         */
        @JSONField(name = "to_acc_no")
        private String toAccNo;

        /**
         * 收款人银行名称，如：中国工商银行
         */
        @JSONField(name = "to_bank_name")
        private String toBankName;

        /**
         * 收款人开户行省名，如：上海市
         */
        @JSONField(name = "to_pro_name")
        private String toProName;

        /**
         * 收款人开户行市名，如：上海市
         */
        @JSONField(name = "to_city_name")
        private String toCityName;

        /**
         * 收款人开户行机构名，如：世纪大道支行
         */
        @JSONField(name = "to_acc_dept")
        private String toAccDept;

        /**
         * 银行卡身份证件号码，注：目前身份证件只支持身份证，填写身份证号码即可；
         */
        @JSONField(name = "trans_card_id")
        private String transCardId;

        /**
         * 银行卡预留手机号，注：建议商户填写预留手机号码，若无预留手机号可填写本人其它手机号；
         */
        @JSONField(name = "trans_mobile")
        private String transMobile;

    }
}
