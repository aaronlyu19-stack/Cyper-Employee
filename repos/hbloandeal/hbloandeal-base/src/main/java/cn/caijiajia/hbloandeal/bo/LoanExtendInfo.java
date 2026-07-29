package cn.caijiajia.hbloandeal.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * @Auther: houjun
 * @Date: 2018/8/1 10:15
 * @Description:
 */
@Setter
@Getter
public class LoanExtendInfo {

    private String description;    //文字描述
    private String insureName;   //保险名字
    private String payStatus;   //支付状态
    private LoanExtendInfo.Detail detail;  //详情信息
    private String desc; // IOS使用

    @Setter
    @Getter
    public static class Detail {
        private String title;
        private String infoList;
    }

    public String getDesc(){
        if(this.desc == null){
            return this.description;
        }
        return this.desc;
    }
}
