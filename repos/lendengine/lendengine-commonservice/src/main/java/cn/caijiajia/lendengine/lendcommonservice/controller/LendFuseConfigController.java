package cn.caijiajia.lendengine.lendcommonservice.controller;

import cn.caijiajia.lendengine.common.bo.LendFuseConfigBo;
import cn.caijiajia.lendengine.common.bo.LendFuseConfigLogBo;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import cn.caijiajia.lendengine.common.resp.LendFuseConfigResp;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendFuseConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.controller<br>
 * Date: 2020-07-17<br>
 * Time: 14:22<br>
 *
 * @author zhangzhiwei
 */
@RestController
@RequestMapping("/fuse")
@Slf4j
public class LendFuseConfigController {

    @Autowired
    private ILendFuseConfigService lendFuseConfigService;

    @RequestMapping(value = "/fuse_configs_get", method = RequestMethod.GET)
    public LendFuseConfigResp queryFuseConfigList(@ModelAttribute LendFuseConfigReq lendFuseConfigReq) {
        PagingResult<LendFuseConfigBo> pagingResult = lendFuseConfigService.queryFuseConfigs(lendFuseConfigReq);
        return LendFuseConfigResp.builder()
                .pagingResult(pagingResult)
                .build();
    }


    @RequestMapping(value = "/fuse_configs_create", method = RequestMethod.POST)
    public int createFuseConfig(@Valid @RequestBody LendFuseConfigReq lendFuseConfigReq) {
        return lendFuseConfigService.createFuseConfig(lendFuseConfigReq);
    }

    @RequestMapping(value = "/fuse_configs_update", method = RequestMethod.POST)
    public int updateFuseConfig(@Valid @RequestBody LendFuseConfigReq lendFuseConfigReq) {
        return lendFuseConfigService.updateFuseConfig(lendFuseConfigReq);
    }

    @RequestMapping(value = "/fuse_configs_log_get", method = RequestMethod.GET)
    public List<LendFuseConfigLogBo> queryHoldConfigLog(@ModelAttribute LendFuseConfigReq lendFuseConfigReq) {
        return lendFuseConfigService.queryFuseConfigLog(lendFuseConfigReq);
    }

    /**
     * 熔断配置删除
     *
     * @param id 主键id
     */
    @RequestMapping(value = "/fuse_configs_delete", method = RequestMethod.GET)
    public void deleteFuseConfig(@RequestParam("id") Integer id) {
        lendFuseConfigService.deleteFuseConfig(id);
    }

}
