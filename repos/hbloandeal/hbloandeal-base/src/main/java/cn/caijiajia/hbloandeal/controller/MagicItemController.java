package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.resp.UserLendLocationResp;
import cn.caijiajia.hbloandeal.service.lendv2.confirmlend.LendConfirmRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author zhuoLing2298
 * @description MagicInputItemController
 * @date 2021/9/18 4:00 下午
 */
@RestController
@RequestMapping("/magicitem")
@Api("魔方输入项接口")
public class MagicItemController {

    @Autowired
    private LendConfirmRecordService lendConfirmRecordService;


    @ApiOperation("查询用户借款所在地")
    @GetMapping(value = "/lend/location")
    public UserLendLocationResp queryLendLocation(String assetBank, @RequestParam(name = "uid") String uid) {
        if (StringUtils.isBlank(uid)) {
             uid = ParameterThreadLocal.getUid();
        }
        if(StringUtils.isBlank(uid)){
            return null;
        }
        return lendConfirmRecordService.queryLocationInfoBybank(assetBank, uid);
    }

    @ApiOperation("查询用户ip代理")
    @GetMapping(value = "/ip/proxy/code")
    public List<String> getIpv6ProxyCode(@RequestParam(name = "uid") String uid) {
        return lendConfirmRecordService.getIpv6ProxyCode(uid);
    }

    @ApiOperation("查询用户ip代理")
    @GetMapping(value = "/ip/proxy/code/map")
    public Map getIpv6ProxyCodeMap(@RequestParam(name = "uid") String uid) {
        return lendConfirmRecordService.getIpv6ProxyCodeMap(uid);
    }
}
