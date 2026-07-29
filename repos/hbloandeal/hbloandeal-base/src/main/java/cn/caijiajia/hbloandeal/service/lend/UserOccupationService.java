package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.hbloandeal.bo.configs.UserOccupationBo;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.impl.PersonalInformationService;
import cn.caijiajia.personas.common.resp.UserOccupationInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.lend
 * @date:2020/7/20
 **/
@Slf4j
@Service
public class UserOccupationService {

    @Autowired
    private PersonalInformationService personalInformationService;

    @Resource
    private CustomerFeignClient customerFeignClient;

    @Resource
    private CustomerSdkSupportService customerSdk;

    /**
     * 获取用户职业信息
     *
     * @param uid
     * @return
     */
    public String getUserOccupation(String uid) {
        try {
            UserOccupationInfoResp userOccupationInfo = customerSdk.getUserOccupation(uid);
            if (userOccupationInfo != null && StringUtils.isNotEmpty(userOccupationInfo.getOccupationDesc())) {
                return userOccupationInfo.getOccupationCode();
            }
        } catch (Exception e) {
            log.warn("获取用户职业信息失败，uid:{}", uid);
        }

        return null;
    }

    /**
     * 保存职业信息
     *
     * @param uid
     * @param userOccupationBo
     */
    public void saveUserOccupation(String uid, UserOccupationBo userOccupationBo, String loanLifeToken) {
        try {
            personalInformationService.saveUserOccupation(uid, userOccupationBo, loanLifeToken);
        } catch (Exception e) {
            log.warn("保存用户职业信息失败，uid:{}", uid);
        }

    }

    /**
     * 通过新客户中心 - 查询用户职业信息
     * 案例：商业、服务业人员
     *
     * @param uid 用户ID，用于查询用户信息
     * @return 用户的职业代码，如果找不到或解析失败，则返回null
     */
    public String queryOccupation(String uid) {
        try{
            // 调用远程服务，查询用户的主要信息
            ResponseData<CustomerMainDto> responseData = customerFeignClient.queryMainInfo(uid);
            // 检查响应数据是否为空，如果为空或数据为空，则返回null
            if (null == responseData || null == responseData.getData()){
                return null;
            }
            // 返回用户的职业代码
            return responseData.getData().getProfessionCode();
        }catch (Exception e){
            log.warn("获取用户职业信息失败，uid:{}", uid);

        }
        return null;
    }
}
