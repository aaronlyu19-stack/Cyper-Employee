package cn.caijiajia.loancore.component.gateway;

import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(value  = "egressgw")
public interface EgressGatewayFeignClient {

    @PostMapping(value = "/{egressAlias}/{path}")
    String post(@PathVariable("egressAlias") String egressAlias, @PathVariable("path") String path,@RequestHeader Map<String,String> headers, @RequestBody Object body);

    @GetMapping(value = "/{egressAlias}/{path}")
    String get(@PathVariable("egressAlias") String egressAlias, @PathVariable("path") String path,@RequestHeader Map<String,String> headers, @RequestBody Object body);

    @PostMapping(value = "/{egressAlias}/{path}")
    Response postDownloadFile(@PathVariable("egressAlias") String egressAlias,@PathVariable("path") String path,@RequestParam(name = "params",required = false) Map<String,String> params,@RequestBody Object body);

    @GetMapping(value = "/{egressAlias}/{path}")
    Response downloadFile(@PathVariable("egressAlias") String egressAlias,@PathVariable("path") String path,@RequestParam(name = "params",required = false) Map<String,String> params);

    @PostMapping(value = "/{egressAlias}/{path}")
    Response doPost(@PathVariable("egressAlias") String egressAlias,@PathVariable("path") String path, @RequestBody Object body);
}
