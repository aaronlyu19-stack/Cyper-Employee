package cn.caijiajia.hbloandeal.lend.v4;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 协议对账-消息体
 *
 * @author: gyk
 * @date: 2023/05/31
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgreementEmailConsumerBo {

    @ApiModelProperty("用户编码")
    private String uid;

    @ApiModelProperty("协议模版")
    private List<String> templateCodes;

    @ApiModelProperty("流水号")
    private String bizSerial;

    @ApiModelProperty("批次号")
    private String batchNo;
}
