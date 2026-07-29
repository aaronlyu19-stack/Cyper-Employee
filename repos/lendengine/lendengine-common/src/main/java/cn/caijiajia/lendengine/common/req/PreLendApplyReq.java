package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLendApplyReq {

    private String uid;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 期数
     */
    private Integer stage;

    /**
     * 请求流水，保证唯一
     */
    private String bizSerial;

    /**
     * 资方
     */
    private String bank;

    private String assetId;

    private Map<String,Object> extMap;
}
