package cn.caijiajia.hbloandeal.common.resp.mainpage;

import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import lombok.*;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 上午11:27 2018/3/29
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeInfoResp {

    /** 首页BannerKey */
    private String bannerKey;

    /** 首页货架Key */
    private String shelfKey;

    /** 用户审核状态 */
    private UserStatusEnum status;

    /** 首页的类型 */
    private ShortcutEntranceEnum homeType;

    public enum ShortcutEntranceEnum {

        NORMAL_HOME("正常首页"), DL_HOME("导流首页"), NO_CT_HOME("无白条首页"),NOT_REVIEW_HOME("未申完首页");;

        @Getter
        private String desc;

        ShortcutEntranceEnum(String desc) {
            this.desc = desc;
        }
    }
}
