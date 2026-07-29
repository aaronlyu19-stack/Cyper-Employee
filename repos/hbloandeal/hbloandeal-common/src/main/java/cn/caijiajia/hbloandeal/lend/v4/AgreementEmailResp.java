package cn.caijiajia.hbloandeal.lend.v4;

import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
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
public class AgreementEmailResp {

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("弹框信息")
    private AlertInfo alertInfo;
}
