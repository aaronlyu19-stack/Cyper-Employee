package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 贷后减免-协议富文本
 *
 * @author 陈烨婷
 * @date 2023/01/02 2:00 下午
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReductionContractContentResp {

    @ApiModelProperty("协议返回对象")
    private ContractContentResp contractContentResp;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContractContentResp {
        @ApiModelProperty("协商还款协议富文本")
        private List<String> contractContentList;
    }

}
