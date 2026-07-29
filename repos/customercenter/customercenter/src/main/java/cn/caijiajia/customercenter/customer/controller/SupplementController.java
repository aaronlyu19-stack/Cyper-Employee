package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.annotations.ChannelNotConvert;
import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.req.CustomerSupplementQueryReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.service.ICustomerSupplementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * 补件信息处理控制层
 *
 * @author 付晓飞
 * @date 2024/6/28 上午11:45
 */
@Api(tags = "补件信息处理")
@RestController
public class SupplementController {

    @Resource
    private ICustomerSupplementService customerSupplementService;

    /**
     * 提交补件信息
     * @param supplementReq        补件信息请求
     * @return  结果
     */
    @ApiOperation("提交补件信息")
    @PostMapping(value = "/customer/supplement")
    public ResponseData<Boolean> submitSupplementData(@RequestBody @Valid @ChannelNotConvert CustomerSupplementDto supplementReq){
        customerSupplementService.saveSupplementData(supplementReq);
        return ResponseUtil.success();
    }

    /**
     * 更新补件信息
     * @param supplementReq     补件信息请求
     * @return  修改结果
     */
    @ApiOperation("更新补件信息")
    @PutMapping(value = "/customer/supplement")
    public ResponseData<Boolean> updateSupplementData(@RequestBody @Valid @ChannelNotConvert CustomerSupplementDto supplementReq){
        customerSupplementService.updateSupplementData(supplementReq);
        return ResponseUtil.success();
    }

    /**
     * 查询补件信息
     * @param uid       用户ID
     * @param type      补件类型
     * @return      补件信息列表
     */
    @ApiOperation("查询补件信息")
    @GetMapping(value = "/customer/supplement")
    public ResponseData<List<CustomerSupplementDto>> querySupplementInfo(@RequestParam("uid") String uid,
                                                       @RequestParam(value = "type",required = false) String type,
                                                      @RequestParam(value = "scene",required = false) String scene,
                                                      @RequestParam(value = "secScene",required = false) String secScene){
        return ResponseUtil.success(customerSupplementService.querySupplementInfo(uid, type, scene, secScene), CustomerSupplementDto.class);
    }

    /**
     * 查询补件信息V2
     * @param req       补件信息查询请求
     * @return  补件信息列表
     */
    @ApiOperation("查询补件信息V2")
    @PostMapping(value = "/customer/supplement/v2")
    public ResponseData<List<CustomerSupplementDto>> querySupplementInfoV2(@RequestBody @Valid CustomerSupplementQueryReq req){
        return ResponseUtil.success(customerSupplementService.querySupplementInfo(req), CustomerSupplementDto.class);
    }
}
