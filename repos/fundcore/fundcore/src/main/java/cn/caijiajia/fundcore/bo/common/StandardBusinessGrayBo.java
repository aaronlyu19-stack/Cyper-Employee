package cn.caijiajia.fundcore.bo.common;

import io.vavr.collection.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by huangshimin on 2024/2/29.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StandardBusinessGrayBo {

    /**
     * "BANK/ASSETIS":[uid]
     *
     */
    private Map<String, List<String>> bankUidGrayConf;

    /**
     * 灰度bank或assetId
     */
    private List<String> bankAssetIdList;

    /**
     * 灰度uid
     */
    private List<String> uidList;

    /**
     * 灰度业务流key
     */
    private List<String> bizKeyList;

    /**
     * 灰度bizSerial
     */
    private List<String> bizSerialList;
}
