package cn.caijiajia.lendengine.service.lend.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class DownGradeStFilterReq {

    private String uid;

    @NotNull(message = "stage 不能为空")
    private Integer stage;

    @NotBlank(message = "repayTypeCode 不能为空")
    private String repayTypeCode;

    @NotBlank(message = "productCd 不能为空")
    private String productCd;

    private String annualFeeRate;
}
