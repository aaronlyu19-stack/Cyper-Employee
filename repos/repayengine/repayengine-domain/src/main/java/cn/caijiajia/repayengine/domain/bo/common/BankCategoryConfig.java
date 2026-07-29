package cn.caijiajia.repayengine.domain.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankCategoryConfig {

    private List<String> lightAssetBanks;

    private List<String> heavyAssetBanks;
}
