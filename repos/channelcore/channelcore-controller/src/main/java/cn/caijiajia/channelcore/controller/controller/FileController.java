package cn.caijiajia.channelcore.controller.controller;


import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.service.file.FileConverter;
import cn.caijiajia.channelcore.components.service.file.FileIntegrationService;
import cn.caijiajia.channelcore.req.*;
import cn.caijiajia.channelcore.resp.ChannelResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


/**
 * @Author: Xia Yu
 * @Description: 文件
 * @Date:Create: in 2024/8/12 15:19
 */
@Api(value = "文件")
@RestController
public class FileController {

    @Autowired
    private ChannelApiTemplateService channelApiTemplateService;

    @Autowired
    private FileIntegrationService fileIntegrationService;

    @Autowired
    private FileConverter fileConverter;


    /**
     * 文件同步
     */

    @ApiOperation(value = "文件同步")
    @RequestMapping(value = "/sync/file", method = RequestMethod.POST)
    public ChannelResp syncFile(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest, FileSyncReq.class,
                (bizRequest) -> fileConverter.convertReq(bizRequest),
                (bizBo) -> fileIntegrationService.syncFile(bizBo),
                (bizBo) -> fileConverter.convertRes(bizBo));
    }


    // /**
    //  * 文件同步
    //  */
    //
    // @ApiOperation(value = "文件同步")
    // @RequestMapping(value = "/sync/file", method = RequestMethod.POST)
    // public BaseResp syncFile(@RequestBody @Valid FileSyncReq channelRequest) {
    //     return null;
    // }


}
