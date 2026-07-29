package cn.caijiajia.customercenter.operation.controller;


import cn.caijiajia.customercenter.base.po.SystemConfig;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.operation.service.InvalidBlackNameService;
import cn.caijiajia.customercenter.operation.service.SystemConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 功能描述：支撑性功能接口
 *
 * @author 刘豪
 * @date 2024/5/2 14:46
 */
@Api(tags = "【运营系统】O端支撑性功能接口,如：全局枚举")
@RestController
@RequestMapping("/operation/system")
public class SystemSupportController {

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private InvalidBlackNameService invalidBlackNameService;


    /**
     * 获取与客户相关的业务枚举，枚举包括：职业枚举、收入等
     * 本接口用于查询系统中的枚举配置信息，不接受任何请求参数。
     *
     * @return ResponseData<Map < String, List < SystemConfig>>> 枚举列表
     */
    @GetMapping("/enums")
    @ApiOperation("获取业务枚举")
    public ResponseData<Map<String, List<SystemConfig>>> querySystemEnums() {
        // 调用systemConfigService获取系统枚举配置，并封装成响应数据对象返回
        return ResponseUtil.success(systemConfigService.getSystemEnum());
    }

    /**
     * 检查提供的名字是否在黑名单中。
     * 如果名字为空或长度小于1，或者存在于黑名单中，则认为是不合法的。
     *
     * @param name 需要检查的名字
     * @return boolean 返回true表示名字合法，不在黑名单中；返回false表示名字不合法，存在于黑名单中。
     */
    @GetMapping("/isValidName")
    @ApiOperation("名字是否击中黑名单")
    public ResponseData<Boolean> isValidName(@RequestParam String name) {
       return ResponseUtil.success(invalidBlackNameService.isValidName(name));
    }

}
