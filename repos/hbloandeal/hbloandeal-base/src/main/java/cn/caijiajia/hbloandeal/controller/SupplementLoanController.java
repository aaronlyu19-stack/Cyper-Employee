package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @ClassName SupplementLoanController
 * @Author wangzhenbin
 * @Date 2020-04-24 18:25
 * @Version 1.0
 **/
@RestController
@RequestMapping("/supplement")
public class SupplementLoanController {

    @Autowired
    private SupplementLoanService supplementLoanService;

    @PostMapping(value = "/saveCompleteInfo")
    @ApiOperation("保存补件完成日志信息")
    public void saveSupplementCompleteInfo(@RequestBody Map<String, String> params) {
        supplementLoanService.recieveSupplementLoanInfo(params);
    }
}
