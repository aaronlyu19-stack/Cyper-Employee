package cn.caijiajia.repayengine.service.test.tools;

import cn.caijiajia.repayengine.service.test.constants.CommonConstant;
import cn.caijiajia.repayengine.service.test.utils.CommonUtil;
import cn.caijiajia.repayengine.service.test.utils.ConfplusWriter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liMingLiang
 * @date 2020/7/24
 */
@Slf4j
public class ConfplusTool {


    private ConfplusTool() {
    }
    //cn.caijiajia.confplus.starter.global.AppConfigs

    public static void main(String[] args) {
        writeConfplus2LocalCache();
//        System.out.println(store);
    }

    private static void writeConfplus2LocalCache() {
        String configUrl = CommonUtil.concatUri(CommonConstant.URL_CONFPLUS, "/enabledappconfigs/v2?application=repayengine");
        String ruleUrl = CommonUtil.concatUri(CommonConstant.URL_CONFPLUS, "/enabledapprules/?application=repayengine");
        ConfplusWriter.writeConfplusLocalFromRemote(configUrl, ruleUrl, CommonConstant.confplusLocalSourceFileSystemPathByJava());
    }
}
