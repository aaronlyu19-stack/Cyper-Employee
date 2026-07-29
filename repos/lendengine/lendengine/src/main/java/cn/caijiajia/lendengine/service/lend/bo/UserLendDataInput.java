package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.bo.SplitResultBo;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.util.LEUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 12:37
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLendDataInput {
    /**
     * 用户编号
     */
    private String uid;
    /**
     * 业务类型
     */
    private BizTypeCode bizType;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 借款渠道来源
     */
    private String lendSource;
    /**
     * 是否首借
     */
    private Boolean firstLend;

    /**
     * 大字段内容
     */
    private Map<String, Object> extField;

    /*
     * 拆单对象
     */
    private SplitResultBo splitResultBo;


    private Map<String, Object> routeFacts;          //避免重复获取输入项

    private boolean flowSwitch;

    /**
     * 借款请求的唯一流水号，对应前台loanLifeToken
     */
    private String bizSerial;

    /*************************组装数据*************************************/

    private UserInfo userInfo;

    /**
     * 返回数据,主要是页面显示逻辑
     */
    public void refreshChannel() {
        String channel = LEUtils.nvl(getChannel(), "hb");
        if (channel.contains("hb")) {
            channel = "hb";
        }
        this.channel = channel;

    }


}
