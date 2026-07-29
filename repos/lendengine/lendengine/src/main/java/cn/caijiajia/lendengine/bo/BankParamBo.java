package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankParamBo {

    // 资方code
    private String bank;

    // 资产id
    private String assetId;
}