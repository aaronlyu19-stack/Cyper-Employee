package cn.caijiajia.accountingoperation.common.resp.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:41
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveRepayResp implements Serializable {
    private static final long serialVersionUID = 7447261688672393580L;

    @ApiModelProperty("预约号")
    private String reserveNo;

    private String respCode;
    private String respDesc;

}
