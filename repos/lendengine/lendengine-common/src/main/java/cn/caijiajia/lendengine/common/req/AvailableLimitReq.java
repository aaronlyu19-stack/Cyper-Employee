package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailableLimitReq {

    private String uid;
    private String bizType;
    private String assetBank;
    private String assetProductId;
    private String accountType;
    private String lendSource;
}
