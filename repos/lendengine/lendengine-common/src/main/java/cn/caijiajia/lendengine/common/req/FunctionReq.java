package cn.caijiajia.lendengine.common.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FunctionReq {

    /**
     * 用户编号
     */
    private String uid;
    /**
     * 业务类型
     * 参见BizTypeCode
     */
    private String bizType;

    private String assetBank;

    private String assetProductId;

    private String accountType;

    private Integer stage;
}
