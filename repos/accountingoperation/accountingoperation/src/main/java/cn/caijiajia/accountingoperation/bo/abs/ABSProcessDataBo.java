package cn.caijiajia.accountingoperation.bo.abs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/27 19:35
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ABSProcessDataBo {

    private Long etlId;

    private String dealDate;

    private String bathNo;

    private String bizType;

    private String bizContext;

    private String busiSerial;
}
