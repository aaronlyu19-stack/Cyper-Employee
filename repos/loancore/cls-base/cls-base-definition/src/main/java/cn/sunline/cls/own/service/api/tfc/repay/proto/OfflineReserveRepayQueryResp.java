package cn.sunline.cls.own.service.api.tfc.repay.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * <pre>
 * 线下预约还款查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
@ApiModel("线下预约还款查询响应")
public class OfflineReserveRepayQueryResp extends RespInfo {

    private static final long serialVersionUID = 5018250565627376122L;
    /**
     * 预约明细
     */
    @ApiModelProperty("预约明细")
    @JsonProperty
    private List<ReserveRepayDetail> details;


    public static class ReserveRepayDetail {

        /**
         * 预约号
         */
        @ApiModelProperty("预约号")
        @JsonProperty
        private String reserveNo;
        /**
         * 预约信息
         */
        @ApiModelProperty("预约号")
        @JsonProperty
        private OfflineRepayReserveInfoItem offlineRepayReserveInfoItem;
        /**
         * 预约分期明细
         */
        @ApiModelProperty("预约号")
        @JsonProperty
        private List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems;

        public String getReserveNo() {
            return reserveNo;
        }

        public void setReserveNo(String reserveNo) {
            this.reserveNo = reserveNo;
        }

        public OfflineRepayReserveInfoItem getOfflineRepayReserveInfoItem() {
            return offlineRepayReserveInfoItem;
        }

        public void setOfflineRepayReserveInfoItem(OfflineRepayReserveInfoItem offlineRepayReserveInfoItem) {
            this.offlineRepayReserveInfoItem = offlineRepayReserveInfoItem;
        }

        public List<OfflineRepayReserveDetailItem> getOfflineRepayReserveDetailItems() {
            return offlineRepayReserveDetailItems;
        }

        public void setOfflineRepayReserveDetailItems(List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems) {
            this.offlineRepayReserveDetailItems = offlineRepayReserveDetailItems;
        }
    }

    public List<ReserveRepayDetail> getDetails() {
        return details;
    }

    public void setDetails(List<ReserveRepayDetail> details) {
        this.details = details;
    }
}
