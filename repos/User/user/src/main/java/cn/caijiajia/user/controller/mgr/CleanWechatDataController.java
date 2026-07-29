package cn.caijiajia.user.controller.mgr;

import cn.caijiajia.user.common.req.CleanWechatDetailReq;
import cn.caijiajia.user.common.req.CleanWechatLogReq;
import cn.caijiajia.user.common.req.CleanWechatOperateReq;
import cn.caijiajia.user.common.resp.CleanWechatDetailPageResp;
import cn.caijiajia.user.common.resp.CleanWechatLogPageResp;
import cn.caijiajia.user.service.CleanWechatDataService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 清除微信数据
 *
 * @author gaolong
 * @date 2020/2/26
 */
@RestController
@RequestMapping("/clean/wechat")
public class CleanWechatDataController {

    @Resource
    private CleanWechatDataService cleanWechatDataService;

    /**
     * 上传文件
     *
     * @param multipartFile
     * @return
     */
    @PostMapping("/uploadFile")
    public String uploadAndSaveFile(@RequestParam("file") MultipartFile multipartFile) {
        return cleanWechatDataService.uploadFileToS3ByType(multipartFile);
    }

    /**
     * 操作记录
     *
     * @param cleanWechatOperateReq
     * @return
     */
    @GetMapping("/logs")
    public CleanWechatLogPageResp getUserWechatDataLogs(CleanWechatOperateReq cleanWechatOperateReq) {
        return cleanWechatDataService.getUserWechatDataLogs(cleanWechatOperateReq);
    }

    /**
     * 添加数据
     *
     * @param cleanWechatLogReq
     */
    @PutMapping("/add")
    public void addUserWechatDataLog(@Valid @RequestBody CleanWechatLogReq cleanWechatLogReq) {
        cleanWechatDataService.addUserWechatDataLog(cleanWechatLogReq);
    }

    /**
     * 明细列表
     *
     * @param cleanWechatDataReq
     * @return
     */
    @GetMapping("/details")
    public CleanWechatDetailPageResp getUserWechatDataDetails(CleanWechatDetailReq cleanWechatDataReq) {
        return cleanWechatDataService.getUserWechatDataDetails(cleanWechatDataReq);
    }

}
