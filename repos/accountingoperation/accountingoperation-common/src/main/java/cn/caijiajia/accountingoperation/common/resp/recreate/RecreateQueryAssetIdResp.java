package cn.caijiajia.accountingoperation.common.resp.recreate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/03/13 17:12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecreateQueryAssetIdResp {

    private List<String> assetList;
}
