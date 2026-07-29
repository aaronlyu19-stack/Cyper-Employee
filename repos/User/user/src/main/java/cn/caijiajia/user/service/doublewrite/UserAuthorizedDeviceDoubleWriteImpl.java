package cn.caijiajia.user.service.doublewrite;

import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.common.msg.DoubleWriteMsg;
import cn.caijiajia.user.producer.UserEventsProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author luzhenyu
 * @date 2020/05/28
 */
@Service
public class UserAuthorizedDeviceDoubleWriteImpl implements IDoubleWrite{
    private static final String SAVE = "saveUserAuthorizedDevices";
    private static final String TABLE_NAME = "user_authorized_device";
    private static final String DELETE = "deleteAuthorizedDevice";

    @Autowired
    private UserEventsProducer userEventProducer;

    @Override
    public void sendDoubleWriteMsg(String methodName, Object[] args) {
        DoubleWriteMsg msg = DoubleWriteMsg.builder()
                .tableName(TABLE_NAME)
                .data(args[0])
                .build();

        if (SAVE.equals(methodName)) {
            msg.setOperate(UserConstants.INSERT);
            userEventProducer.doubleWrite(msg);
        }

        if (DELETE.equals(methodName)) {
            msg.setOperate(UserConstants.DELETE);
            userEventProducer.doubleWrite(msg);
        }
    }

}
