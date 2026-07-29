package cn.caijiajia.hbloandeal.controller;

/**
 * @ClassName DataDumpController
 * @Author wangzhenbin
 * @Date 2019/8/29 3:01 PM
 * @Version 1.0
 **/

import cn.caijiajia.hbloandeal.service.DataDumpService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@Api(hidden = true)
@RestController
@RequestMapping("/delete")
public class DataDumpController {

    @Autowired
    private DataDumpService dataDumpService;

    @ApiOperation("清除用户数据")
    @RequestMapping(value = "/userData/{uid}", method = RequestMethod.DELETE)
    public String deleteDataByUid(@PathVariable String uid) {
        return dataDumpService.deleteDataByUid(uid);
    }
}
