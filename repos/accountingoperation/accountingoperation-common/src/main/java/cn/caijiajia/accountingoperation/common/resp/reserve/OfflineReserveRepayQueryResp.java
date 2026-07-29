package cn.caijiajia.accountingoperation.common.resp.reserve;

import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveRepayQueryResp implements Serializable {

    private static final long serialVersionUID = 3086642689575679084L;

    @ApiModelProperty("预约明细")
    private List<ReserveRepayDetail> details;

    private String respCode;
    private String respDesc;

    @Data
    public static class ReserveRepayDetail {
        @ApiModelProperty("预约号")
        private String reserveNo;
        @ApiModelProperty("预约号")
        private OfflineRepayReserveInfoItem offlineRepayReserveInfoItem;
        @ApiModelProperty("预约号")
        private List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems;
    }

}



