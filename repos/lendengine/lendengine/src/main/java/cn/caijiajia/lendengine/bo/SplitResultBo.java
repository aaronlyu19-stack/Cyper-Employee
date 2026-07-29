package cn.caijiajia.lendengine.bo;

import cn.caijiajia.lendengine.service.stage.StageOutput;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SplitResultBo {

    private List<AssetBankBo> assetBankBos;     //拆单结果

    private List<AssetBankBo> canSplitBanks;   //可选的资方

    private String pollingBanks;            //轮询过的资方

    private List<AssetBankBo> selectedBanks;   //已经路由过的资方

    private String token;

    private boolean isLightAsset;

    private List<CardDom> debitCards;       //交集的储蓄卡

    private List<CardDom> creditCards;      //交集的信用卡

    private StageOutput stageOutput;

    private boolean bankUnavailable;

    private boolean splitFlag;

    private Map<String, Object> routeFacts;
}
