package cn.caijiajia.user.common.msg;

import lombok.*;

import java.io.Serializable;

/**
 * @author gaolong
 * @date 2020/2/27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CleanUserWechatDataMsg implements Serializable {

    private static final long serialVersionUID = 1L;

    private String status;

    private String operator;

    private DataMap dataMap;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class DataMap implements Serializable {

        private static final long serialVersionUID = 1L;

        private String type;

        private String batchNo;

    }
}
