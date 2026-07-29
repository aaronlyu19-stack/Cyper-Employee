package cn.caijiajia.payment.domain.bo.common.wechat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by huchaofeng on 2017/5/3.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeChatDownloadBillErrorMsgBo {

    private String name;

    private String description;

    private String reason;

    private String solution;

    @Override
    public String toString(){
        return "错误名称：" + name + "；描述:" + description + "；原因：" + reason + "；解决方案：" + solution + "。";
    }

}
