package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 基本资方信息对象
 *
 * @author limingliang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SimpleBankInfo {

    private String bank;

    private String assetId;

}
