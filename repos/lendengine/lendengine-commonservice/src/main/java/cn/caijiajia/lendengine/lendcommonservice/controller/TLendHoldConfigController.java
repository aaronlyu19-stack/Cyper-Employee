package cn.caijiajia.lendengine.lendcommonservice.controller;

import cn.caijiajia.lendengine.common.bo.LendHoldConfigBo;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigLogBo;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.req.LendHoldConfigBaseReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigReq;
import cn.caijiajia.lendengine.common.resp.LendHoldConfigResp;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendHoldConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.commandcenter.controller<br>
 * Date: 2020-07-21<br>
 * Time: 14:55<br>
 *
 * @author zhangzhiwei
 */
@RestController
@RequestMapping("/hold")
@Slf4j
public class TLendHoldConfigController {

    @Autowired
    private ILendHoldConfigService tlendHoldConfigService;


    /**
     * 查询hold帐配置列表 ， by assetId查询hold状态的订单金额
     *
     * @param lendHoldConfigBaseReq
     * @return
     */
    @RequestMapping(value = "/hold_configs_get", method = RequestMethod.GET)
    public LendHoldConfigResp queryHoldConfigList(LendHoldConfigBaseReq lendHoldConfigBaseReq) {
        PagingResult<LendHoldConfigBo> pagingResult = tlendHoldConfigService.queryHoldConfigs(lendHoldConfigBaseReq);
        return LendHoldConfigResp.builder()
                .pagingResult(pagingResult)
                .build();
    }

    /**
     * hold帐配置by主键id删除
     *
     * @param id 主键id
     */
    @RequestMapping(value = "/hold_configs_delete", method = RequestMethod.GET)
    public void deleteHoldConfig(@RequestParam("id") Integer id) {
        tlendHoldConfigService.deleteHoldConfig(id);
    }

    /**
     * 查询hold帐配置变更记录
     *
     * @param lendHoldConfigBaseReq
     * @return
     */
    @RequestMapping(value = "/hold_configs_log_get", method = RequestMethod.GET)
    public List<LendHoldConfigLogBo> queryHoldConfigLog(LendHoldConfigBaseReq lendHoldConfigBaseReq) {
        return tlendHoldConfigService.queryHoldConfigLog(lendHoldConfigBaseReq);
    }

    /**
     * 新增配置
     *
     * @param lendHoldConfigReq
     * @return
     */
    @RequestMapping(value = "/hold_configs_create", method = RequestMethod.POST)
    public int createHoldConfig(@Valid @RequestBody LendHoldConfigReq lendHoldConfigReq) {
        return tlendHoldConfigService.createHoldConfig(lendHoldConfigReq);
    }

    /**
     * 更新配置
     *
     * @param lendHoldConfigReq
     * @return
     */
    @RequestMapping(value = "/hold_configs_update", method = RequestMethod.POST)
    public int updateHoldConfig(@Valid @RequestBody LendHoldConfigReq lendHoldConfigReq) {

        return tlendHoldConfigService.updateHoldConfig(lendHoldConfigReq);
    }


}
