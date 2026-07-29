package cn.caijiajia.user.common.resp;


import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * PushMessageManageConfigResp
 *
 * @author huangchengkang
 * @date 2023/8/4 12:51
 */
@Data
public class PushMessageManageConfigResp {
    private String title;
    private String topTip;
    private String closeTip;
    private List<Item> items = new ArrayList<>();

    @Data
    public static class Item{
        private String title;
        private String desc;
        private String code;
        private Boolean open;
    }
}
