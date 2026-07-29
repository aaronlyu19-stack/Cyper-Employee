package cn.caijiajia.user.service.doublewrite;

import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.common.msg.DoubleWriteMsg;
import cn.caijiajia.user.domain.App;
import cn.caijiajia.user.mapper.AppMapper;
import cn.caijiajia.user.producer.UserEventsProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author luzhenyu
 * @date 2020/05/28
 */
@Slf4j
@Service
public class AppDoubleWriteImpl implements IDoubleWrite{

    private static final String ADD_APP = "addApp";
    private static final String UPDATE_APP = "updateApp";
    private static final String TABLE_NAME = "app";

    @Autowired
    private UserEventsProducer userEventProducer;

    @Autowired
    private AppMapper appMapper;

    @Override
    public void sendDoubleWriteMsg(String methodName, Object[] args) {
        DoubleWriteMsg msg = DoubleWriteMsg.builder()
                .tableName(TABLE_NAME)
                .data(args[0])
                .build();

        if (ADD_APP.equals(methodName)) {
            msg.setOperate(UserConstants.INSERT);
            userEventProducer.doubleWrite(msg);
        }

        if (UPDATE_APP.equals(methodName)) {
            Object arg = args[0];
            if (arg instanceof App) {
                App app = (App) arg;
                App appByCjjIdAndAppName = appMapper.getAppByCjjIdAndAppName(app.getCjjId(), app.getAppName());
                msg.setData(appByCjjIdAndAppName);
                msg.setOperate(UserConstants.UPDATE);
                userEventProducer.doubleWrite(msg);
            }
        }
    }
}
