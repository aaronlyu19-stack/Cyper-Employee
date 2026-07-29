package cn.caijiajia.customercenter.base.req.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 协议信息保存req
 *
 * @author 黄昊
 * @date 2024/5/31 10:10 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContractSaveReq {

    @ApiModelProperty("用户id")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("卡id")
    @NotBlank(message = "卡id不能为空")
    private String cardId;

    @ApiModelProperty("签署的协议列表")
    private List<ContractInfo> contractInfoList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContractInfo {

        @ApiModelProperty("协议号")
        private String contractSerial;

        @ApiModelProperty("协议模板")
        private String contractName;

        @ApiModelProperty("协议模板版本号")
        private String contractVersion;
    }


}
