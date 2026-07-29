package cn.caijiajia.user.controller;

import cn.caijiajia.user.service.ScriptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * ScriptController
 *
 * @author huangchengkang
 * @date 2022/5/24 12:14
 */
@RestController
public class ScriptController {

    @Autowired
    private ScriptService scriptService;

    /**
     * 注销用户（脚本执行）
     * @return
     */
    @GetMapping(value = "/closeUser")
    public int closeUser(@RequestParam(value = "mobiles", required = false) String mobiles,
                         @RequestParam(value = "uids", required = false) String uids) {
         int cnt1 = scriptService.closeUserByMobile(mobiles);
         int cnt2 = scriptService.closeUserByUid(uids);
         return cnt1 + cnt2;
    }
}
