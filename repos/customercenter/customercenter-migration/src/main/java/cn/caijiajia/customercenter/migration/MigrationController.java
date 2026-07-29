package cn.caijiajia.customercenter.migration;

import cn.caijiajia.customercenter.migration.consumer.MigrationCustomerConsumer;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.job.HistoryDataSynJob;
import cn.caijiajia.customercenter.migration.job.datasyn.HistoryDataSynService;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 测试controller 用来测试消息，job等相关的方法
 *
 * @author 黄昊
 * @date 2024/5/8 10:02 AM
 */
@RestController
@Api(tags = " 测试controller 用来测试消息，job等相关的方法")
public class MigrationController {
    @Resource
    private HistoryDataSynService historyDataSynService;

    @Resource
    private HistoryDataSynJob historyDataSynJob;

    @Resource
    private MigrationCustomerConsumer migrationCustomerConsumer;


    @GetMapping(value = "/testDataMove")
    public void dataMoveTest(DataType dataType, Integer dataNumber) {
        historyDataSynService.dataSyn(dataType, dataNumber);
    }



    @GetMapping(value = "/testHistoryDataSyn")
    @ApiOperation("测试历史数据同步")
    public void testHistoryDataSyn(@RequestParam String dataType,
                                   @RequestParam(required = false, defaultValue = "100") Integer dataNumber) {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("dataType", dataType);
        jsonObject.put("dataNumber", dataNumber);
        historyDataSynJob.execute(jsonObject.toJSONString());
    }

    @PostMapping(value = "/receivePersonasInfoMsg")
    public void testReceivePersonasInfoMsg(@RequestBody JSONObject msg) {
        migrationCustomerConsumer.receivePersonasInfoMsg(msg);
    }

}

