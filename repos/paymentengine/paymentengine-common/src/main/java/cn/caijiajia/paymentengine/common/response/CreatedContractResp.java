package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @description: 创建协议返回对象
 * @author: wuqingwu
 * @create: 2023/12/05 11:16
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatedContractResp extends BaseResp {

    @ApiModelProperty("协议信息")
    private List<CreatedContractResp.ContractInfo> contractList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContractInfo {
        @ApiModelProperty("业务流水号")
        private String bizSerial;
        @ApiModelProperty("协议存储路径")
        private String contractPath;
        @ApiModelProperty("模版code")
        private String templateCode;
        @ApiModelProperty("协议状态")
        private String contractStatus;
    }
}
