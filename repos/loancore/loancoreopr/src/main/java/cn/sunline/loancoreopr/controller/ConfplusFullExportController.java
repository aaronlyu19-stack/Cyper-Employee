package cn.sunline.loancoreopr.controller;

import cn.sunline.loancoreopr.confplus.FullExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zzq
 * @date 2020/5/13
 *
 */
@RestController
@RequestMapping("/confplus")
public class ConfplusFullExportController {

    @Autowired
    FullExportService fullExportService;

    @GetMapping("/start")
    public String start(){
        fullExportService.run();
        return "fullExportService.run() invoke! Please wait...";
    }

}
