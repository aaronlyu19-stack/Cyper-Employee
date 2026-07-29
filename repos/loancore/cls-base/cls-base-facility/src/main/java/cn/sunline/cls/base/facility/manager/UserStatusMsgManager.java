package cn.sunline.cls.base.facility.manager;

import cn.sunline.cls.base.facility.message.CutMessageItem;
import cn.sunline.cls.base.facility.query.UserStatusMsgInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsUserStatusMsg;
import cn.sunline.cls.param.enums.UserExceedStatusDeal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2020/12/25 14:31
 */
@Service
public class UserStatusMsgManager {

    @Autowired
    private UserStatusMsgInquirer userStatusMsgInquirer;

    public void batchSaveUserStatusMsg(List<ClsUserStatusMsg> clsUserStatusMsgs){
        userStatusMsgInquirer.batchSave(clsUserStatusMsgs);
    }

    public void saveUserStatusMsg(String messageBody){
        CutMessageItem cutMessageItem = parseCutMessageItemBo(messageBody);
        userStatusMsgInquirer.save(buildClsUserStatusMsgs(cutMessageItem));
    }

    public String addSendTimeInMsg(String messageBody){
        CutMessageItem cutMessageItem = parseCutMessageItemBo(messageBody);
        cutMessageItem.setSendTime(System.currentTimeMillis());
        return JSON.toJSONString(cutMessageItem);
    }

    private ClsUserStatusMsg buildClsUserStatusMsgs(CutMessageItem cutMessageItem){
            ClsUserStatusMsg statusMsg = new ClsUserStatusMsg();
            statusMsg.setUid(cutMessageItem.getUid());
            statusMsg.setAdjustStatus(UserExceedStatusDeal.U.name());
            statusMsg.setBusinessType(cutMessageItem.getBusinessType());
            statusMsg.setExceedStatus(cutMessageItem.getMaxExceedStatus());
            return statusMsg;

    }

    private CutMessageItem parseCutMessageItemBo(String messageBody){
        return JSON.parseObject(messageBody, new TypeReference<CutMessageItem>() {
        }, new Feature[0]);
    }
}
