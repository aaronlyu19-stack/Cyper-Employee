package cn.caijiajia.fundcore.bo.common;


import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractDownloadInfoBos {

    /**
     * 合同信息列表
     */
    private ContractInfoBo order;

    private String type;

    @Data
    public static class ContractInfoBo {
        /**
         * 流水号
         */
        private String bizSerial;
        /**
         * 用户uid
         */
        private String uid;

        /**
         * 借据号
         */
        private String loanReceiptNo;

        /**
         * assetid
         */
        private String assetId;

        /**
         * 时间
         */
        private String time;

        /**
         * 订单号
         */
        private String stageOrderNo;

        /**
         * 授信号
         */
        private String applyNo;

        public ContractInfoBo(StageOrder order) {
            this.bizSerial = order.getBizSerial();
            this.uid = order.getUid();
            this.loanReceiptNo = order.getLoanReceiptNo();
            this.assetId = order.getAssetId();
            this.stageOrderNo = order.getStageOrderNo();
            this.time = DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD);
            this.applyNo = order.getTransSerial();
        }

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }
    }
}
