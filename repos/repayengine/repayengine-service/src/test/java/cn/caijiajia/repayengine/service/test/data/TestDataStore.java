package cn.caijiajia.repayengine.service.test.data;

import cn.caijiajia.repayengine.service.test.entity.TestStageOrderInfo;
import cn.caijiajia.repayengine.service.test.entity.TestUserInfo;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

import static cn.caijiajia.repayengine.service.test.data.TestUserInfoStore.USER_1;
import static cn.caijiajia.repayengine.service.test.data.TestUserInfoStore.USER_2;
import static cn.caijiajia.repayengine.service.test.data.TestOrderInfoStore.*;
import static cn.caijiajia.repayengine.service.test.data.TestUserInfoStore.*;

/**
 * 测试数据集合，包含用户信息于订单信息列表
 *
 * @author liMingLiang
 * @date 2020/7/10
 */
public class TestDataStore {

    //测试用户信息列表
    public static final List<TestUserInfo> userInfoList = Lists.newArrayList();
    //测试订单信息列表（订单建立与用户的关系）
    public static final List<TestStageOrderInfo> orderInfoList = Lists.newArrayList();

    static {
        userInfoList.add(USER_1);
        userInfoList.add(USER_2);
        userInfoList.add(USER_3);
        userInfoList.add(USER_PSBCXJ);
        userInfoList.add(USER_DADI);
        userInfoList.add(USER_YUECAI);
        userInfoList.add(USER_FUQIHXB);
        userInfoList.add(USER_FOCUS_LOAN_ZHX);
        userInfoList.add(USER_DCP);

        orderInfoList.add(ORDER_1.initUserInfo(USER_1));
        orderInfoList.add(ORDER_2.initUserInfo(USER_2));
        orderInfoList.add(ORDER_3.initUserInfo(USER_3));
        orderInfoList.add(ORDER_PSBCXJ.initUserInfo(USER_PSBCXJ));

        orderInfoList.add(ORDER_DCP_AIBANKDCP.initUserInfo(USER_DCP));
        orderInfoList.add(ORDER_DCP_FOCUS_LOAN.initUserInfo(USER_DCP));
        orderInfoList.add(ORDER_DCP_FOCUS_LOAN_ZHX.initUserInfo(USER_DCP));

        orderInfoList.add(ORDER_DADI.initUserInfo(USER_DADI));
        orderInfoList.add(ORDER_YUECAI.initUserInfo(USER_YUECAI));
        orderInfoList.add(ORDER_FUQIHXB.initUserInfo(USER_FUQIHXB));
        orderInfoList.add(ORDER_FOCUS_LOAN_ZHX.initUserInfo(USER_FOCUS_LOAN_ZHX));
    }
}
