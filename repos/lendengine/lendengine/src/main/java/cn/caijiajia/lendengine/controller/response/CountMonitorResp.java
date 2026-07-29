package cn.caijiajia.lendengine.controller.response;

import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 统计监控返回
 *
 * @author wuxiaoxing
 * @create 2018-11-06 上午10:54
 */
@Data
public class CountMonitorResp extends LendengineBaseResp {

    private List<TableVo> tableVoList;

    //统计返回
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TableVo {

        //是否展示头部
        private Boolean showHeader;

        //标题
        private String title;

        //列名
        private List<Map<String, String>> fieldName;

        //行
        private List<Map<String, String>> fieldValues;
    }
}
