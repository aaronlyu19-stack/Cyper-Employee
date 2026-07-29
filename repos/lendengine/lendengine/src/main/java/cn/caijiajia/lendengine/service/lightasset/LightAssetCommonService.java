package cn.caijiajia.lendengine.service.lightasset;

import cn.caijiajia.lendengine.constant.BizTypeCode;

import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.service.lightasset<br>
 * Date: 2020-07-15<br>
 * Time: 15:28<br>
 *
 * @author zhangzhiwei
 */
public interface LightAssetCommonService {

    /**
     * 计算轻资产账户类型
     *
     * @param uid
     * @param assetId
     * @return
     */
    String calcLightAssetActualAccTypeV2(String uid, String assetId);

    /**
     * 获取用户可用assetId列表
     *
     * @param uid     uid
     * @param bizType bizType
     */
    List<String> getUserAvailableAssetIdListV2(String uid, BizTypeCode bizType);

}
