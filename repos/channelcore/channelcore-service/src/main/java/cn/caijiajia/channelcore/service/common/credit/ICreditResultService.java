package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.Credit;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;

/**
 * @author xun.wang
 * @description ICreditResultService
 * @date 2020/7/21 10:04 上午
 */
public interface ICreditResultService extends Credit {
    /**
     * 修改授信结果
     * @param id
     * @param auditResult
     * @param uid
     * @param channel
     */
   void updateCreditStatus(long id,String auditResult,String uid,String channel);


    /**
     * 保存api授信
     * @param uid
     * @return
     */
    UserApply insertApplyCredit(String cuid, String uid, String lawid, String channel, String serial,String firstBusType);

    /**
     * <strong> 审核结果消息处理 </strong>
     * @param mqReq MQ消息体
     * @param persistenceUa 表记录数据
     * @return 用户API账户Bo
     */
    UserApiAccountOutBo auditResultMqProcess ( CreditAssetResultRabbitMqRequest mqReq , UserApply persistenceUa );


    void updateOuterRiskCode(String uid,Long id);

    /**
     * 查询特征平台输入项
     * @param uid 用户uid
     * @param channel 进件渠道
     * @param featureKey 特征标签名
     * @return 特征平台输入项
     */
    String getValueByFeatureKey(String uid,String channel,String featureKey);
}
