package cn.caijiajia.lendengine.service.lightasset;

import cn.caijiajia.lendengine.common.req.LightAssetOrderReq;
import cn.caijiajia.lendengine.common.resp.LightAssetOrderResp;

import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.service.lightasset<br>
 * Date: 2020-04-26<br>
 * Time: 11:51<br>
 *
 * @author zhangzhiwei
 */
public interface ILightAssetService {

    List<LightAssetOrderResp> queryLightAssetOrderInfo(LightAssetOrderReq lightAssetOrderReq);

    long queryLightAssetOrderCount(String uid);

    long queryLightAssetOrderCountV2(LightAssetOrderCountInput input);
}
