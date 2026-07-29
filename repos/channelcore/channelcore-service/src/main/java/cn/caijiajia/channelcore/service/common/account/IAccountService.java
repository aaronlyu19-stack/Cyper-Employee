package cn.caijiajia.channelcore.service.common.account;

import java.util.List;

import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;

public interface IAccountService {
    List<AccountsResp> getAccounts(String uid, List<String> businessTypes);

    /**
     * <strong> 账户额度获取 </strong>
     * @param uid
     * @param channel
     * @return
     */
    AccountsResp getAccount(String uid, String channel);
    
    /**
     * <strong> 账户额度获取 </strong>
     * @param uid 用户ID
     * @param channel 渠道
     * @param productCd 产品Code
     * @param businessType "API_ASSET"
     * @return
     */
    AccountsResp findAccountByProductCdAndChannel(String uid, String channel , String productCd , String businessType);
    
    /**
     * <strong> 交易业务路由 </strong>
     * </br>
     * * 输入用户不存在 返回null
     * </br>
     * * 输入用户轻重授信都拒绝 返回null
     * </br>
     * * 输入用户存在授信通过 返回账户类型（最大的授信额度）
     * @param routeUser 路由用户 
     * @return null 或 用户交易类型（API_ASSET（API资产渠道 - 重）、API_LIGHT（API资产渠道 - 轻）） 
     */
    UserTradBusineTypeOutBo routeTradBusType(UserTradBusineTypeInBo routeUser);
    
    /**
     * <strong> 账户额度获取 </strong>
     * </br>
     * * acl为最大授信账户额度
     * </br>
     * @param uid 还呗用户ID （必填）
     * @param channel API渠道  （必填）
     * @param businessType 账户交易类型 （选填,为空会查询 API_ASSET、API_LIGHT）
     * @param lightAssetChannel 轻资产资方渠道【例如：YQGFUND[洋钱罐]】（选填,资产账户会有多个资方）
     * @return 返回,用户轻资产渠道账户列表(按照授信额度倒排序)
     */
    UserApiAccountOutBo getAccount(String uid, String channel , String businessType , List<String> lightAssetChannel);
}
