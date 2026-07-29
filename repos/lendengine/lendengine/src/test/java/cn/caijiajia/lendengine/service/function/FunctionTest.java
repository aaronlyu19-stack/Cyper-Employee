package cn.caijiajia.lendengine.service.function;

import cn.caijiajia.lendengine.base.BaseTest;
import cn.caijiajia.lendengine.controller.FunctionController;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @author handian
 * @Date 2022/3/28 15:22
 * @Description:
 */
public class FunctionTest extends BaseTest {

    @Autowired
    TcInputMySqlSalveService tcInputMySqlService;
    @Autowired
    private FunctionController functionController;

    @Ignore
    @Test
    public void testQueryBanks() {
        functionController.queryBanks();
    }

    @Ignore
    @Test
    public void test() {
        tcInputMySqlService.getTcAssetTotalValue(true);
    }


    @Ignore
    @Test
    public void test2() {
        Map<String, Object> map = tcInputMySqlService.getTcInputUseSqlSalveByAssetId();
        map = tcInputMySqlService.getTcInputUseSqlSalveByAssetId();
        System.out.println(map);

        Map<String, Integer> tcAssetTotalValue = tcInputMySqlService.getTcAssetTotalValue(true);
        tcAssetTotalValue = tcInputMySqlService.getTcAssetTotalValue(false);
        System.out.println(tcAssetTotalValue);

        Map<String, Map<String, String>> tcAssetInfoValue = tcInputMySqlService.getTcAssetInfoValue(true);
        tcAssetInfoValue = tcInputMySqlService.getTcAssetInfoValue(false);
        System.out.println(tcAssetInfoValue);

        Map<String, String> tcInfoNotByBank = tcInputMySqlService.getTcInfoNotByBank(true);
        tcInfoNotByBank = tcInputMySqlService.getTcInfoNotByBank(false);
        System.out.println(tcInfoNotByBank);

    }
}
