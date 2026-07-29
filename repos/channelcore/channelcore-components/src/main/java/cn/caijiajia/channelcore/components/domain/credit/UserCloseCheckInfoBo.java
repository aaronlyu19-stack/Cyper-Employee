package cn.caijiajia.channelcore.components.domain.credit;


import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <strong>用户注销校验对象</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@ApiModel("用户注销校验对象")
public class UserCloseCheckInfoBo {

    /**
     * 客户姓名
     */
    private Indicator checkResult;


    /**
     * 手机号码
     */
    private String msg;

    /**
     * 注销校验项列表
     */
    private List<CloseCheckItem> closeCheckItems;

    /**
     * 注销校验详情
     */
    private CloseCheckDetail closeCheckDetail;

}


