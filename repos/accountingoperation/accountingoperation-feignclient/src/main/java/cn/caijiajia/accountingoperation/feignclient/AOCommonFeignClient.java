package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateQueryAssetIdResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface AOCommonFeignClient {

    @ApiOperation("下载模板")
    @RequestMapping(value = "/common/downloadTemplate", method = RequestMethod.GET)
    void downloadTemplate(HttpServletResponse response, @RequestParam("templateType") String templateType);

    @ApiOperation("查询资金包")
    @RequestMapping(value = "/common/queryAssetIdList", method = RequestMethod.GET)
    RecreateQueryAssetIdResp queryAssetIdList();

}
