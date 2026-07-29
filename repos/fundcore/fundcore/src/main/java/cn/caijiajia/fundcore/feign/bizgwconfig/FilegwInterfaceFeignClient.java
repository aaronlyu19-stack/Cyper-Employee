package cn.caijiajia.fundcore.feign.bizgwconfig;

import cn.caijiajia.bizgwconfig.common.resp.BizgwFileResourceResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "bizgwconfig", path = "/bizgwconfig")
public interface FilegwInterfaceFeignClient {

    @ApiOperation("查询文件网关文件资源配置详情")
    @GetMapping("/file-resources/{fileResourceId}")
    BizgwFileResourceResp getOne(@PathVariable("fileResourceId") String fileResourceId,
                                 @RequestParam(value = "draftId", required = false) Long draftId,
                                 @RequestParam(value = "isDraft", required = false, defaultValue = "false") Boolean isDraft);


}
