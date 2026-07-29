package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@Data
public class BaoFooMerchPayResultInnerResp {

    @JSONField(name = "trans_content")
    private TransContent transContent;

    @Data
    public static class TransContent {

        @JSONField(name = "trans_head")
        private Head head;

        @JSONField(name = "trans_reqDatas")
        private List<TransReqDataList> transReqDataLists;

    }

    @Data
    public static class TransReqDataList {

        @JSONField(name = "trans_reqData")
        private List<TransReqData> transReqDatas;
    }

    @Data
    public static class Head {

        /**
         * 响应码元素返回交易处理状态码
         */
        @JSONField(name = "return_code")
        private String returnCode;

        /**
         * 响应信息元素交易处理状态中文信息
         */
        @JSONField(name = "return_msg")
        private String returnMsg;
    }

    @Data
    public static class TransReqData {

        /**
         * 宝付订单号
         */
        @JSONField(name = "trans_orderid")
        private String transOrderId;

        /**
         * 宝付批次号
         */
        @JSONField(name = "trans_batchid")
        private String transBatchId;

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
         * 收款人银行帐号
         */
        @JSONField(name = "to_acc_no")
        private String toAccNo;

        /**
         * 收款人开户行机构名，返回格式：省|市|支行
         */
        @JSONField(name = "to_acc_dept")
        private String toAccDept;

        /**
         * 交易手续费
         */
        @JSONField(name = "trans_fee")
        private String transFee;

        /**
         * 订单交易处理状态
         * <p>
         * 0：转账中；
         * 1：转账成功；
         * -1：转账失败；
         * 2：转账退款；
         */
        @JSONField(name = "state")
        private String state;

        /**
         * 摘要
         */
        @JSONField(name = "trans_summary")
        private String transSummary;

        /**
         * 备注（错误信息）
         */
        @JSONField(name = "trans_remark")
        private String transRemark;

        /**
         * 交易申请时间，格式：YYYY-MM-DD HH:mm:ss
         */
        @JSONField(name = "trans_starttime")
        private String transStartTime;

        /**
         * 交易完成时间，格式：YYYY-MM-DD HH:mm:ss
         */
        @JSONField(name = "trans_endtime")
        private String transEndTime;

        /**
         * 收款方宝付会员号（宝付账户交易返回）
         */
        @JSONField(name = "to_member_id")
        private String toMemberId;

        /**
         * 用途
         */
        @JSONField(name = "trans_reserved")
        private String transReserved;

    }
}
