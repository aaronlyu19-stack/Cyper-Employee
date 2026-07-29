package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.bizflow.client.job.BizFlowShardingRestoreJob;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.job.HistoryDataCheckJob;
import cn.caijiajia.customercenter.customer.service.CustomerNoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 测试controller
 *
 * @author 黄昊
 * @date 2024/12/19 3:57 PM
 */
@RestController
@RequestMapping("/test")
public class TestCustomerController {

    @Resource
    private CustomerNoService customerNoService;

    @Resource
    private HistoryDataCheckJob historyDataCheckJob;

    @Resource
    private BizFlowShardingRestoreJob bizFlowShardingRestoreJob;

    @GetMapping(value = "/generateCustomerNo")
    public String customerNoCreate(@RequestParam("uid") String uid, @RequestParam("customerType") String customerType) {
        return customerNoService.generateCustomerNo(uid, customerType);
    }
    /**
     * 历史数据修复
     *
     * @param param  修复数据
     * @return  修复结果
     */
    @GetMapping(value = "/historyDataCheck")
    public ResponseData<String> historyDataCheck(@RequestParam String param){
        historyDataCheckJob.execute(param);
        return ResponseUtil.success("success");
    }
    /**
     * bizflow执行
     *
     * @return  bizflow执行
     */
    @GetMapping(value = "/bizFlowRestore")
    public ResponseData<String> bizFlowRestore(){
        bizFlowShardingRestoreJob.execute(null);
        return ResponseUtil.success("success");
    }
}
