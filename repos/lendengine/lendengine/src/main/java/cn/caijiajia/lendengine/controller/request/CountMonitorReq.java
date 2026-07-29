package cn.caijiajia.lendengine.controller.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wuxiaoxing
 * @description
 * @create 2018-11-12 下午5:35
 */
@Data
public class CountMonitorReq {
    private List<ReqVo> ReqVoList;

    //统计返回
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReqVo {

        /**
         * 是否展示头部
         */
        private Boolean showHeader;

        /**
         * 标题
         */
        private String title;

        /**
         * 查询sql
         * 查询接口 拼接为字符串 以 , 隔开
         */
        private List<String> sql;

        /**
         * 列名 必传
         * 拼接字符串 以 , 隔开
         * 为空是 以空格代替
         */
        private String columnName;

        /**
         * 行名 非必传
         * 数量需与行数相同
         */
        private String rowName;

    }
}
