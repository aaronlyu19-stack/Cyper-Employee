package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockLendHandleReq {
    /**异常借款流水*/
    private String assetBizSerial;

    /**异常借款处理类型*/
    private String handleType;

    /**异常借款处理说明*/
    private String handleMsg;

    /**异常借款处理操作人*/
    private String operator;
}
