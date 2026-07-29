package cn.caijiajia.hbloandeal.lend.v4;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 协议对账-提交下载邮箱
 *
 * @author: gyk
 * @date: 2023/05/31
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgreementEmailReq {

    @ApiModelProperty("用户编码")
    private String uid;

    @ApiModelProperty("协议模版")
    private List<String> templateCodes;

    @ApiModelProperty("邮箱地址")
    private String email;

    @ApiModelProperty("流水号")
    private String bizSerial;
}
