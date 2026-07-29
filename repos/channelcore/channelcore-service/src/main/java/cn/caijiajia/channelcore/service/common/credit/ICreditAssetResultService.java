package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLight;
import cn.caijiajia.channelcore.service.Credit;
import java.util.List;
/**
 * @author xyq
 * @description ICreditAssetResultService
 * @date 20220609
 */
public interface ICreditAssetResultService extends Credit {
    /**
     * 修改授信资方审核结果
     * @param id
     * @param auditResult
     * @param uid
     * @param channel
     */
   void updateCreditAssetStatus(long id, String auditResult, String uid, String channel);

   /**
    * <strong>批量插入轻资产审核结果</strong>
    * @param assetInfos 轻资产列表
    */
    void insertCreditAssetResult(List<UserApplyLight> assetInfos);
}
