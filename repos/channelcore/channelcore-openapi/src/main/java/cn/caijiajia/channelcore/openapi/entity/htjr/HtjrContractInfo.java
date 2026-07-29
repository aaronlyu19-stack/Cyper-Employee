package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import lombok.*;

/**
 * 联系人
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/7/15 10:39
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrContractInfo {

    /**
     * 合同名字
     */
    private String contractName;

    /**
     * 合同ID
     */
    private String contractId;

    /**
     * 转换
     * @param contractDto contractDto
     * @return HtjrContractInfo
     */
    public static HtjrContractInfo convertToContractInfo(SceneAgreeResponse.ContractDto contractDto) {
        return HtjrContractInfo.builder()
                .contractId(contractDto.getCode())
                .contractName(contractDto.getTitle())
                .build();
    }
}
