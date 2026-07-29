package cn.caijiajia.user.consumer;

import cn.caijiajia.user.service.UserDeleteService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author wangjingbo
 * @date 2021/10/13
 */
@Component
@Slf4j
public class DeleteUserConsumer {

    @Autowired
    private UserDeleteService userDeleteService;

    /**
     * 接收 删除用户敏感信息消息
     * @param message
     */
    public void receiveDeleteUserMsg(@Payload Object message) {
        log.info("接收到receiveDeleteUserMsg消息：{}", message);
        if (message == null) {
            log.error("receiveDeleteUserMsg is null");
            return;
        }
        try {
            Map<String, Object> result = (Map<String, Object>) message;
            String uid = (String)result.get("uid");
            // 操作人
            String operatorUid = (String)result.get("operatorUid");
            log.info("操作员：{},将用户删除：{}" ,operatorUid, uid);
            if (uid == null) {
                log.error("接收消息内容错误:uid为空");
                return;
            }
            // 删除
            userDeleteService.deleteUser(uid, operatorUid);
        } catch (Exception e) {
            log.error("receive delete user result message Thread error." + JSONObject.toJSONString(message), e);
            throw e;
        }
    }
}
