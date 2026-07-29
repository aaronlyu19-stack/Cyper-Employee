package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.po.CustomerHash;
import cn.caijiajia.customercenter.customer.service.ICustomerHashService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 哈希撞库接口
 *
 * @author 黄士民
 * @date 2024/5/11 10:17
 */
@RestController
@Api(tags = "操作客户hash接口")
public class CustomerHashController {

    @Resource
    private ICustomerHashService customerHashService;


    @GetMapping(value = "/customer/hashes")
    @ApiOperation("根据hash类型 + md5查询匹配的所有数据返回")
    public ResponseData<List<CustomerHashDto>> getUserHashByMd5(@RequestParam @NotNull String md5,
                                                                @RequestParam @NotNull String type) {
        List<CustomerHash> customerHashByMd5 = customerHashService.getCustomerHashByMd5(md5, type);
        return ResponseUtil.success(customerHashByMd5, CustomerHashDto.class);
    }
}
