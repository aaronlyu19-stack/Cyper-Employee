package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 放款流程中的配置
 *
 * @Author wangjingyuan
 * @Date 2019-07-17 15:12
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncFlowConfig {

    /**
     * 资方信息
     */
    private String bank;

    /**
     * 放款流同步传输配置
     */
    private SyncTransferConfig config;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SyncTransferConfig {

        /**
         * 同步传输类型
         */
        private List<FileGenTypeEnum> transferType;

    }

}
