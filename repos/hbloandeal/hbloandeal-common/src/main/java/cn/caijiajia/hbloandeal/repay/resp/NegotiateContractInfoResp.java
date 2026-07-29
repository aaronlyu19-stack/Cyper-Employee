package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 协商还款协议列表
 *
 * @author 陈烨婷
 * @date 2023/11/28 3:27 下午
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateContractInfoResp {


    @ApiModelProperty("协商还款协议列表")
    private List<Contract> negotiateContractList;


    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Contract {
        @ApiModelProperty("协议名字")
        private String contractName;
        @ApiModelProperty("协议code")
        private String contractCode;
    }
}
