package cn.caijiajia.accountingoperation.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class OfflineRepayWorkOrderWithBLOBsDto extends OfflineRepayWorkOrderDto {

    private String certificate;

    private String transferInformation;

    private String rejectReason;

}