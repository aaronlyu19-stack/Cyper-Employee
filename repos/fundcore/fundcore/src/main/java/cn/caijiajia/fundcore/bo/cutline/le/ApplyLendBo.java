package cn.caijiajia.fundcore.bo.cutline.le;

import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * le扩展字段bo
 * @author chenyeting
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyLendBo {
    private String bizTypeTag;
    private String assetBank;
    private String routeVersion;
    private String leFlowBizSerial;
    private String loanLifeToken;
    private String leFlowIdentifier;
    private String job;
    private String productCd;
    private String lendRecordBizSerial;
    private String remoteAddr;
    private Integer availableLimit;
    private Integer customerLimit;
    private Boolean isFirstLend;
    private String businessType;
    private Map<String,Object> cutLineCreditParam;
}
