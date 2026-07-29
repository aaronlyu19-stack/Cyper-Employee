package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.AssetBank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeCardResp {

    private List<AssetBank> assetBanks;
}
