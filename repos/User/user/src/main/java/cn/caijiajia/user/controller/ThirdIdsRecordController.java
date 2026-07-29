package cn.caijiajia.user.controller;

import cn.caijiajia.user.common.req.ThirdIdsSaveOrUpdateReq;
import cn.caijiajia.user.common.resp.ThirdIdsGetResp;
import cn.caijiajia.user.service.ThirdIdsRecordProxyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
public class ThirdIdsRecordController {

    @Autowired
    private ThirdIdsRecordProxyService thirdIdsRecordProxyService;


    /**
     * 第三方平台用户保存或更新接口
     * @param req
     */
    @Deprecated
    @PostMapping("/saveOrUpdateThirdPartyPlatformUser")
    public void saveOrUpdateThirdPartyPlatformUser(@RequestBody @Valid ThirdIdsSaveOrUpdateReq req){
        thirdIdsRecordProxyService.saveOrUpdateThirdPartyPlatformUser(req);
    }


    /**
     * 根据uid查询绑定的第三方用户
     * 无调用量（不要再使用）
     * @param thirdPartyPlatform thirdPartyPlatform
     * @param uid uid
     */
    @Deprecated
    @GetMapping("/getThirdPartyPlatformUserByUid")
    public List<ThirdIdsGetResp> getThirdPartyPlatformUserByUid(@RequestParam("thirdPartyPlatform") String thirdPartyPlatform, @RequestParam("uid") String uid){
        return thirdIdsRecordProxyService.getThirdPartyPlatformUserByUid(thirdPartyPlatform,uid); // 无调用量。
    }

    /**
     * 根据uid/appId/thirdPartyPlatform查询绑定的第三方用户
     */
    @GetMapping("/getThirdPartyPlatformUserByUidAppId")
    public ThirdIdsGetResp getThirdPartyPlatformUserByUidAppId(@RequestParam("appId")String appId , @RequestParam("thirdPartyPlatform") String thirdPartyPlatform, @RequestParam("uid") String uid){
        return thirdIdsRecordProxyService.getUserThirdInfoByUidAndAppIdAndThirdPartyPlatform(appId,thirdPartyPlatform,uid);
    }


    /**
     * 根据uid查询最新绑定的第三方用户
     * @param thirdPartyPlatform
     * @param uid
     * @return
     */
    @GetMapping("/getLastedThirdPartyPlatformUserByUid")
    @Deprecated
    public ThirdIdsGetResp getLastedThirdPartyPlatformUserByUid(@RequestParam("thirdPartyPlatform") String thirdPartyPlatform, @RequestParam("uid") String uid){
        return thirdIdsRecordProxyService.getLastedThirdPartyPlatformUserByUid(thirdPartyPlatform,uid); // 无调用量
    }

    /**
     * 判断抖音用户是否绑定私信
     */
    @GetMapping("/getDouyinDouyinSiXinBindStatus")
    public boolean getDouyinDouyinSiXinBindStatus(String uid, String appid) {
        return thirdIdsRecordProxyService.getDouyinDouyinSiXinBindStatus(uid, appid);
    }

}
